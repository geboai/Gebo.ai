/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.agent.standardtools;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import reactor.core.publisher.Flux;

/**
 * The web addresses a text cites, checked against the addresses known for a request
 * (the ones its tools returned, the user's request and the chat): an address no one
 * gave is made up, and is removed so it never reaches the user as a link. The check
 * is done by code, whatever the model.
 * <p>
 * Addresses are compared normalized: scheme and host in lower case, without the
 * fragment, the query and a trailing slash, decoded.
 * <p>
 * A tool may return an address with placeholders, as a guide writes the page of a
 * system whose host it does not know ({@code https://<your-glpi>/front/central.php}):
 * the address that fills them is known too, when what stands for a placeholder of the
 * host was given (see {@link #isKnown(String, Collection, Predicate)}). Its path is
 * still the one the tool returned.
 * <p>
 * The name a guide gives as an example ({@code https://your-company.atlassian.net}) is
 * often written another way by the model ({@code your-site}): it is no one's address,
 * and it is known when the rest is an address a tool returned with an example name in
 * the same place, the site alone always (see
 * {@link #isKnownExample(String, Collection, Collection)}).
 */
public final class CitedAddresses {
	/**
	 * A web address in a text. It ends at a space, at the ASCII delimiters and at the
	 * CJK and full-width punctuation (U+3000-U+303F, U+FF01-U+FF0F, U+FF1A-U+FF20,
	 * U+FF3B-U+FF40, U+FF5B-U+FF65): some models close a citation with one of them right
	 * after the address.
	 */
	static final Pattern ADDRESS = Pattern.compile(
			"https?://[^\\s<>\"'`()\\[\\]{}|\\\\^\\u3000-\\u303F\\uFF01-\\uFF0F\\uFF1A-\\uFF20\\uFF3B-\\uFF40\\uFF5B-\\uFF65]+",
			Pattern.CASE_INSENSITIVE);
	/** A placeholder in an address: a name between angle brackets, not the line break of a table cell. */
	private static final String PLACEHOLDER = "<(?!br\\s*/?>)[^<>\\n]{1,60}>";
	private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile(PLACEHOLDER, Pattern.CASE_INSENSITIVE);
	/** A web address written with placeholders, or without. */
	static final Pattern ADDRESS_WITH_PLACEHOLDERS = Pattern.compile(
			"https?://(?:[^\\s<>\"'`()\\[\\]{}|\\\\^\\u3000-\\u303F\\uFF01-\\uFF0F\\uFF1A-\\uFF20\\uFF3B-\\uFF40\\uFF5B-\\uFF65]|"
					+ PLACEHOLDER + ")+",
			Pattern.CASE_INSENSITIVE);
	/** A markdown link to a web address: its text and its address. */
	static final Pattern MARKDOWN_LINK = Pattern.compile("\\[([^\\]\\n]{0,500})\\]\\(\\s*(https?://[^\\s)]+)\\s*\\)",
			Pattern.CASE_INSENSITIVE);
	/** An address between angle brackets (an autolink). */
	static final Pattern AUTOLINK = Pattern.compile("<(https?://[^\\s<>]+)>", Pattern.CASE_INSENSITIVE);
	/** A part of a host that says it is an example, to be replaced by the reader: {@code your-company}. */
	private static final Pattern EXAMPLE_NAME = Pattern
			.compile("your-[a-z0-9-]*[a-z0-9]|your(?:company|domain|site|org|organization|tenant)");
	/** The names reserved for the examples (RFC 2606): {@code example.com}, {@code wiki.example}. */
	private static final Pattern RESERVED_EXAMPLE = Pattern
			.compile("(?:^|(?<=\\.))example(?=(?:\\.(?:com|net|org))?(?::\\d+)?$)");
	/** What stands for any example name when two addresses are compared: never in a host. */
	private static final String ANY_EXAMPLE = "<>";
	/** Punctuation that ends a sentence, not the address it follows. */
	private static final String TRAILING_PUNCTUATION = ".,;:!?*_'\"";
	/** Longest markdown link text held back while the answer streams. */
	static final int MAX_HELD_LINK_CHARACTERS = 600;
	private static final String HTTP_PREFIX = "http";

	private CitedAddresses() {
	}

	/** The addresses a text cites, normalized, added to {@code into}. */
	public static Set<String> addressesIn(String text, Set<String> into) {
		if (text == null || text.isEmpty()) {
			return into;
		}
		final Matcher matcher = ADDRESS.matcher(text);
		while (matcher.find()) {
			final String address = trimmed(matcher.group());
			if (!address.isEmpty()) {
				into.add(normalized(address));
			}
		}
		return into;
	}

	/** The addresses of a text, normalized. */
	public static Set<String> addressesIn(String text) {
		return addressesIn(text, new LinkedHashSet<>());
	}

	/** The given addresses, normalized, added to {@code into}. */
	public static Set<String> addresses(Collection<String> addresses, Set<String> into) {
		if (addresses != null) {
			for (String address : addresses) {
				if (address != null && !address.isBlank()) {
					into.add(normalized(trimmed(address.trim())));
				}
			}
		}
		return into;
	}

	/** Whether an address is among the known ones (normalized, see {@link #normalized}). */
	public static boolean isKnown(String address, Set<String> known) {
		return address != null && known != null && known.contains(normalized(trimmed(address.trim())));
	}

	/**
	 * An address a text writes with placeholders, as the addresses that fill them are
	 * recognized: {@code pattern} matches a normalized address, a group for each
	 * placeholder, {@code ofTheHost} telling the ones that stand in the host.
	 */
	public record PlaceholderAddress(String written, Pattern pattern, List<Boolean> ofTheHost) {
	}

	/**
	 * The addresses a text writes with placeholders, by how they are written
	 * (normalized), added to {@code into}. A placeholder of the host stands for a
	 * host, or a part of it, with its port; one of the path for a piece of it between
	 * two slashes, and one that lists what it stands for
	 * ({@code <documents|meetings|news>}) for one of those words.
	 */
	public static Map<String, PlaceholderAddress> placeholderAddressesIn(String text,
			Map<String, PlaceholderAddress> into) {
		if (text == null || text.indexOf('<') < 0) {
			return into;
		}
		final Matcher found = ADDRESS_WITH_PLACEHOLDERS.matcher(text);
		while (found.find()) {
			if (found.group().indexOf('<') < 0) {
				continue;
			}
			final String written = normalized(trimmed(found.group()));
			if (into.containsKey(written)) {
				continue;
			}
			final int schemeEnd = written.indexOf("://");
			final int hostEnd = written.indexOf('/', schemeEnd + 3);
			final StringBuilder pattern = new StringBuilder();
			final List<Boolean> ofTheHost = new ArrayList<>();
			final Matcher placeholder = PLACEHOLDER_PATTERN.matcher(written);
			int last = 0;
			while (placeholder.find()) {
				final boolean host = hostEnd < 0 || placeholder.start() < hostEnd;
				pattern.append(Pattern.quote(written.substring(last, placeholder.start())))
						.append(host ? "([^/@\\s]+)"
								: pieceOfThePath(written.substring(placeholder.start() + 1, placeholder.end() - 1)));
				ofTheHost.add(host);
				last = placeholder.end();
			}
			if (ofTheHost.isEmpty()) {
				// its placeholders were in the query or in the fragment, which are not compared
				continue;
			}
			pattern.append(Pattern.quote(written.substring(last)));
			into.put(written, new PlaceholderAddress(written, Pattern.compile(pattern.toString()), ofTheHost));
		}
		return into;
	}

	/**
	 * What a placeholder of the path matches: one of the words it lists, when it lists
	 * them between bars (a table of a guide writes the bar after a backslash), else a
	 * piece of the path.
	 */
	private static String pieceOfThePath(String name) {
		final String[] listed = name.split("\\\\?\\|", -1);
		if (listed.length < 2) {
			return "([^/\\s]+)";
		}
		final List<String> words = new ArrayList<>();
		for (String one : listed) {
			final String word = one.strip();
			if (word.isEmpty() || word.indexOf('/') >= 0) {
				return "([^/\\s]+)";
			}
			words.add(Pattern.quote(word));
		}
		return "(" + String.join("|", words) + ")";
	}

	/**
	 * Whether an address fills the placeholders of one of the given addresses, what
	 * stands for each placeholder of the host being {@code given} (by the user, or the
	 * host of a known address), or its whole host being so. What fills a placeholder of
	 * the path is not checked: the rest of the path is the one written.
	 */
	public static boolean isKnown(String address, Collection<PlaceholderAddress> written, Predicate<String> given) {
		if (address == null || written == null || written.isEmpty()) {
			return false;
		}
		final String value = normalized(trimmed(address.trim()));
		for (PlaceholderAddress candidate : written) {
			final Matcher matcher = candidate.pattern().matcher(value);
			if (!matcher.matches()) {
				continue;
			}
			boolean hostGiven = true;
			for (int i = 0; i < candidate.ofTheHost().size(); i++) {
				if (candidate.ofTheHost().get(i) && !given.test(matcher.group(i + 1))) {
					hostGiven = false;
				}
			}
			if (hostGiven || given.test(hostOf(value))) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Whether an address is an example, its host written with an example name
	 * ({@code your-site}). The site alone, without a path, always is: it stands for the
	 * reader's own, whose real address they know. A page of it is when a tool returned it:
	 * one of the known ones written with an example name in the same place, or one written
	 * with placeholders, what stands for each placeholder of the host being an example.
	 * The path is still the one returned, and so is the rest of the host.
	 */
	public static boolean isKnownExample(String address, Collection<String> known,
			Collection<PlaceholderAddress> written) {
		if (address == null) {
			return false;
		}
		final String value = normalized(trimmed(address.trim()));
		if (!isExample(hostOf(value))) {
			return false;
		}
		if (value.indexOf('/', value.indexOf("://") + 3) < 0) {
			return true;
		}
		final String compared = withAnyExample(value);
		if (known != null) {
			for (String one : known) {
				if (isExample(hostOf(one)) && compared.equals(withAnyExample(one))) {
					return true;
				}
			}
		}
		return isKnown(value, written, CitedAddresses::isExample);
	}

	/** Whether a host, or a part of one, is written with an example name. */
	static boolean isExample(String host) {
		return !host.equals(withAnyExampleHost(host));
	}

	private static String withAnyExample(String normalized) {
		final String host = hostOf(normalized);
		final int hostStart = normalized.indexOf("://") + 3;
		return host.isEmpty() ? normalized
				: normalized.substring(0, hostStart) + withAnyExampleHost(host)
						+ normalized.substring(hostStart + host.length());
	}

	private static String withAnyExampleHost(String host) {
		final String[] names = RESERVED_EXAMPLE.matcher(host).replaceFirst(ANY_EXAMPLE).split("\\.", -1);
		for (int i = 0; i < names.length; i++) {
			if (EXAMPLE_NAME.matcher(names[i]).matches()) {
				names[i] = ANY_EXAMPLE;
			}
		}
		return String.join(".", names);
	}

	/** The host of a normalized address, with its port. */
	public static String hostOf(String normalized) {
		final int schemeEnd = normalized.indexOf("://");
		if (schemeEnd < 0) {
			return "";
		}
		final int hostEnd = normalized.indexOf('/', schemeEnd + 3);
		return hostEnd < 0 ? normalized.substring(schemeEnd + 3) : normalized.substring(schemeEnd + 3, hostEnd);
	}

	/**
	 * Whether a text writes a name (a host, or a part of one) as a whole: not inside a
	 * longer name, whatever the case.
	 */
	public static boolean writes(String text, String name) {
		if (text == null || name == null || name.isBlank()) {
			return false;
		}
		final String in = text.toLowerCase(Locale.ROOT);
		final String wanted = name.toLowerCase(Locale.ROOT);
		for (int at = in.indexOf(wanted); at >= 0; at = in.indexOf(wanted, at + 1)) {
			final int end = at + wanted.length();
			final boolean begins = at == 0 || !inAName(in.charAt(at - 1));
			final boolean ends = end >= in.length() || !inAName(in.charAt(end)) || (in.charAt(end) == '.'
					&& (end + 1 >= in.length() || !Character.isLetterOrDigit(in.charAt(end + 1))));
			if (begins && ends) {
				return true;
			}
		}
		return false;
	}

	private static boolean inAName(char character) {
		return Character.isLetterOrDigit(character) || character == '-' || character == '.';
	}

	/**
	 * An address as compared: scheme and host in lower case, decoded, without fragment,
	 * query and trailing slash.
	 */
	public static String normalized(String address) {
		String value = address.trim();
		final int fragment = value.indexOf('#');
		if (fragment >= 0) {
			value = value.substring(0, fragment);
		}
		final int query = value.indexOf('?');
		if (query >= 0) {
			value = value.substring(0, query);
		}
		try {
			value = URLDecoder.decode(value, StandardCharsets.UTF_8);
		} catch (IllegalArgumentException e) {
			// not an encoded address: compared as it is
		}
		final int schemeEnd = value.indexOf("://");
		if (schemeEnd > 0) {
			final int hostEnd = value.indexOf('/', schemeEnd + 3);
			final String origin = (hostEnd < 0 ? value : value.substring(0, hostEnd)).toLowerCase(Locale.ROOT);
			value = origin + (hostEnd < 0 ? "" : value.substring(hostEnd));
		}
		while (value.endsWith("/")) {
			value = value.substring(0, value.length() - 1);
		}
		return value;
	}

	/** The address without the punctuation of the sentence it ends. */
	static String trimmed(String address) {
		int end = address.length();
		while (end > 0 && TRAILING_PUNCTUATION.indexOf(address.charAt(end - 1)) >= 0) {
			end--;
		}
		return address.substring(0, end);
	}

	/**
	 * The text without the addresses {@code known} rejects: a markdown link keeps its
	 * text, an address alone is removed; each address removed is told to
	 * {@code removed}.
	 */
	public static String withoutUnknown(String text, Predicate<String> known, Consumer<String> removed) {
		if (text == null || text.isEmpty() || !text.toLowerCase(Locale.ROOT).contains(HTTP_PREFIX)) {
			return text;
		}
		// links first: their text stays
		final StringBuilder links = new StringBuilder();
		Matcher matcher = MARKDOWN_LINK.matcher(text);
		int last = 0;
		while (matcher.find()) {
			links.append(text, last, matcher.start());
			final String address = trimmed(matcher.group(2));
			if (known.test(address)) {
				links.append(matcher.group());
			} else {
				removed.accept(address);
				links.append(matcher.group(1));
			}
			last = matcher.end();
		}
		links.append(text.substring(last));
		// then the autolinks and the addresses alone
		final String withoutAutolinks = replaceUnknown(links.toString(), AUTOLINK, 1, known, removed);
		return replaceUnknown(withoutAutolinks, ADDRESS, 0, known, removed);
	}

	private static String replaceUnknown(String text, Pattern pattern, int group, Predicate<String> known,
			Consumer<String> removed) {
		final StringBuilder out = new StringBuilder();
		final Matcher matcher = pattern.matcher(text);
		int last = 0;
		while (matcher.find()) {
			final String found = matcher.group(group);
			final String address = trimmed(found);
			out.append(text, last, matcher.start());
			if (known.test(address)) {
				out.append(matcher.group());
			} else {
				removed.accept(address);
				// the sentence's punctuation stays
				if (group == 0) {
					out.append(found.substring(address.length()));
				}
			}
			last = matcher.end();
		}
		out.append(text.substring(last));
		return out.toString();
	}

	/**
	 * A tool result without its list of documents not read (see
	 * {@code documentsNotRead}): their addresses are not known as cited.
	 */
	public static String withoutDocumentsNotRead(String toolResult) {
		if (toolResult == null || !toolResult.contains("documentsNotRead")) {
			return toolResult;
		}
		return toolResult.replaceAll("(?s)\"documentsNotRead\"\\s*:\\s*\\[.*?\\]", "\"documentsNotRead\":[]");
	}

	/**
	 * The streamed text without the addresses {@code known} rejects (see
	 * {@link #withoutUnknown}): the text is let through as it comes, an address being
	 * held back until it ends, a markdown link until it closes.
	 */
	public static Flux<String> guarded(Flux<String> text, Predicate<String> known, Consumer<String> removed) {
		return Flux.defer(() -> {
			final StringBuilder pending = new StringBuilder();
			return text.concatMap(chunk -> {
				pending.append(chunk);
				final int safe = safeEnd(pending);
				if (safe <= 0) {
					return Flux.<String>empty();
				}
				final String out = withoutUnknown(pending.substring(0, safe), known, removed);
				pending.delete(0, safe);
				return out.isEmpty() ? Flux.<String>empty() : Flux.just(out);
			}).concatWith(Flux.defer(() -> {
				final String out = withoutUnknown(pending.toString(), known, removed);
				pending.setLength(0);
				return out.isEmpty() ? Flux.<String>empty() : Flux.just(out);
			}));
		});
	}

	/**
	 * How much of the streamed text can be let through: up to an address not ended yet,
	 * or a markdown link not closed yet (within {@link #MAX_HELD_LINK_CHARACTERS}).
	 */
	static int safeEnd(CharSequence text) {
		final int length = text.length();
		int safe = length;
		// the start of an address cut at the end of the text
		final String lower = text.toString().toLowerCase(Locale.ROOT);
		for (int start = Math.max(0, length - "https://".length()); start < length; start++) {
			final String tail = lower.substring(start);
			if ("https://".startsWith(tail) || "http://".startsWith(tail)) {
				safe = Math.min(safe, start);
				break;
			}
		}
		// an address not ended yet
		final int address = lower.lastIndexOf(HTTP_PREFIX);
		if (address >= 0 && !hasDelimiterAfter(lower, address)) {
			final int start = address > 0 && lower.charAt(address - 1) == '<' ? address - 1 : address;
			safe = Math.min(safe, start);
		}
		// a markdown link not closed yet
		final int open = lower.lastIndexOf('[');
		if (open >= 0 && length - open <= MAX_HELD_LINK_CHARACTERS && lower.indexOf('\n', open) < 0
				&& linkOpen(lower, open)) {
			safe = Math.min(safe, open);
		}
		return safe;
	}

	private static boolean hasDelimiterAfter(String text, int from) {
		for (int i = from; i < text.length(); i++) {
			final char c = text.charAt(i);
			if (Character.isWhitespace(c) || "<>\"'`()[]{}|\\^".indexOf(c) >= 0) {
				return true;
			}
		}
		return false;
	}

	/** Whether the text from the given '[' may still become a markdown link. */
	private static boolean linkOpen(String text, int open) {
		final int close = text.indexOf(']', open);
		if (close < 0 || close == text.length() - 1) {
			return true;
		}
		if (text.charAt(close + 1) != '(') {
			return false;
		}
		return text.indexOf(')', close + 1) < 0;
	}
}
