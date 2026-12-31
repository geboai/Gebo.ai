package ai.gebo.atlassian.confluence.handler.impl;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import ai.gebo.atlassian.confluence.handler.ConfluenceVersion;
import ai.gebo.atlassian.confluence.search.api.ConfluenceContentAttributeFilter;
import ai.gebo.atlassian.confluence.search.api.ConfluenceContentSearchFilter;
import ai.gebo.atlassian.confluence.search.api.ConfluencePeopleFilter;

class ConfluenceCqlTranslator {
	/** What is searched when the filter does not tell: what a result can be made of */
	private static final List<String> SEARCHED_TYPES = List.of("page", "blogpost", "attachment");

	/**
	 * The CQL of a filter: each restriction (space, type, page tree, people, dates)
	 * narrows the result, what is looked for (ids, title, text, comments, labels) are
	 * alternatives of one another. The comments are contents of their own: the type
	 * looked for is the one of the others.
	 */
	static String createCqlString(ConfluenceContentSearchFilter query, ConfluenceVersion version) {
		if (query == null)
			return "";

		List<String> clauses = new ArrayList<>();
		List<String> restrictingClauses = new ArrayList<String>();
		List<String> commentClauses = new ArrayList<String>();
		List<String> types = List.of();
		ConfluenceContentAttributeFilter a = query.getContentAttributesFilter();
		if (a != null) {
			// space
			addInClauseQuoted(restrictingClauses, "space", normalize(a.getSpaceKeys()));

			// type (page, blogpost, attachment, comment, etc.)
			types = normalize(a.getContentTypes());

			// id (numeric)
			addInClauseNumbers(clauses, "id", normalizeLongs(a.getContentIds()));
			
			// ancestor (numeric)
			addInClauseNumbers(restrictingClauses, "ancestor", normalizeLongs(a.getAncestorIds()));

			// title/text terms (text fields => use ~)
			addTextTermsClause(clauses, "title", normalize(a.getTitleTerms()), a.getTitleTermsMatchMode());
			addTextTermsClause(clauses, "text", normalize(a.getTextTerms()), a.getTextTermsMatchMode());
			addTextTermsClause(commentClauses, "text", normalize(a.getCommentTerms()), a.getCommentTermsMatchMode());

			// labels
			addLabelsClause(clauses, normalize(a.getLabels()), a.getLabelsMatchMode());

			// dates
			addDatesClause(restrictingClauses, "created", a.getCreatedFrom(), a.getCreatedTo());
			addDatesClause(restrictingClauses, "lastmodified", a.getUpdatedFrom(), a.getUpdatedTo());
		}

		ConfluencePeopleFilter p = query.getPeopleFilter();
		if (p != null) {
			addUserAnyAllClause(restrictingClauses, version, "creator", normalize(p.getCreatorsList())); // creator = ...
			addUserAnyAllClause(restrictingClauses, version, "contributor", normalize(p.getContributorsList())); // contributor = ...
			addUserAnyAllClause(restrictingClauses, version, "mention", normalize(p.getMentionsList())); // mention = ...
			addUserAnyAllClause(restrictingClauses, version, "owner", normalize(p.getOwnersList())); // owner = ... (supports currentUser())
		}

		if (clauses.isEmpty() && commentClauses.isEmpty() && restrictingClauses.isEmpty() && types.isEmpty())
			return "";

		List<String> contentClauses = new ArrayList<String>();
		addInClauseBareOrQuoted(contentClauses, "type", types.isEmpty() ? SEARCHED_TYPES : types);
		if (!clauses.isEmpty()) {
			contentClauses.add("(" + String.join(" OR ", clauses) + ")");
		}
		if (commentClauses.isEmpty()) {
			restrictingClauses.addAll(contentClauses);
		} else {
			String comments = "(type = comment AND " + commentClauses.get(0) + ")";
			restrictingClauses.add(clauses.isEmpty() ? comments
					: "((" + String.join(" AND ", contentClauses) + ") OR " + comments + ")");
		}

		// Confluence CQL supports ORDER BY (SQL-like).
		// :contentReference[oaicite:3]{index=3}
		return String.join(" AND ", restrictingClauses) + " ORDER BY lastmodified DESC";
	}

	/* ---------------- helpers ---------------- */

	private static void addInClauseQuoted(List<String> clauses, String field, List<String> values) {
		if (values.isEmpty())
			return;
		String joined = values.stream().map(ConfluenceCqlTranslator::cqlQuote).collect(Collectors.joining(","));
		clauses.add(field + " in (" + joined + ")");
	}

	/**
	 * For some fields like type/label, Confluence examples often show unquoted
	 * tokens. This helper emits bare tokens when safe, otherwise quotes.
	 */
	private static void addInClauseBareOrQuoted(List<String> clauses, String field, List<String> values) {
		if (values.isEmpty())
			return;
		String joined = values.stream().map(ConfluenceCqlTranslator::bareOrQuote).collect(Collectors.joining(","));
		clauses.add(field + " in (" + joined + ")");
	}

	private static void addInClauseNumbers(List<String> clauses, String field, List<Long> values) {
		if (values.isEmpty())
			return;
		String joined = values.stream().map(String::valueOf).collect(Collectors.joining(","));
		clauses.add(field + " in (" + joined + ")");
	}

	private static void addTextTermsClause(List<String> clauses, String field, List<String> terms,
			ConfluenceContentAttributeFilter.TextMatchMode mode) {
		if (terms.isEmpty())
			return;

		String joinOp = (mode == ConfluenceContentAttributeFilter.TextMatchMode.ALL) ? " AND " : " OR ";

		// text fields: use ~ (CONTAINS). :contentReference[oaicite:4]{index=4}
		String inner = terms.stream().map(t -> field + " ~ " + cqlQuote(t)).collect(Collectors.joining(joinOp));

		clauses.add(terms.size() > 1 ? "(" + inner + ")" : inner);
	}

	private static void addLabelsClause(List<String> clauses, List<String> labels,
			ConfluenceContentAttributeFilter.TextMatchMode mode) {
		if (labels.isEmpty())
			return;

		if (mode != ConfluenceContentAttributeFilter.TextMatchMode.ALL) {
			// ANY: label in (...)
			String joined = labels.stream().map(ConfluenceCqlTranslator::bareOrQuote).collect(Collectors.joining(","));
			clauses.add("label in (" + joined + ")");
			return;
		}

		// ALL: (label = a AND label = b)
		String inner = labels.stream().map(l -> "label = " + bareOrQuote(l)).collect(Collectors.joining(" AND "));

		clauses.add(labels.size() > 1 ? "(" + inner + ")" : inner);
	}

	/**
	 * People fields: treat tokens as either a function (e.g., currentUser()) or a
	 * quoted string. On Cloud the field itself is the account id, and the name of the
	 * person is its fullname: what was given can be either.
	 */
	private static void addUserAnyAllClause(List<String> clauses, ConfluenceVersion version, String field,
			List<String> users) {
		if (users.isEmpty())
			return;

		// default: ANY (OR). If you need ALL semantics, add an explicit match mode like
		// Jira.
		List<String> alternatives = new ArrayList<String>();
		for (String user : users) {
			alternatives.add(field + " = " + userOperand(user));
			if (version == ConfluenceVersion.CLOUD && !isFunction(user)) {
				alternatives.add(field + ".fullname ~ " + userOperand(user));
			}
		}
		String inner = String.join(" OR ", alternatives);

		clauses.add(alternatives.size() > 1 ? "(" + inner + ")" : inner);
	}

	private static List<String> normalize(List<String> list) {
		if (list == null)
			return List.of();
		return list.stream().filter(Objects::nonNull).map(String::trim).filter(s -> !s.isEmpty()).distinct()
				.collect(Collectors.toList());
	}

	private static List<Long> normalizeLongs(List<Long> list) {
		if (list == null)
			return List.of();
		return list.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
	}

	private static String cqlQuote(String raw) {
		String s = raw.trim();
		if (s.length() >= 2 && ((s.startsWith("\"") && s.endsWith("\"")) || (s.startsWith("'") && s.endsWith("'")))) {
			s = s.substring(1, s.length() - 1);
		}
		s = s.replace("\\", "\\\\").replace("\"", "\\\"");
		return "\"" + s + "\"";
	}

	private static String bareOrQuote(String token) {
		String t = token.trim();
		// Safe bare token: letters/numbers/_/-
		if (t.matches("^[A-Za-z0-9_-]+$"))
			return t;
		return cqlQuote(t);
	}

	private static String userOperand(String token) {
		String t = token.trim();
		if (t.isEmpty())
			return "\"\"";

		// already quoted
		if ((t.startsWith("\"") && t.endsWith("\"")) || (t.startsWith("'") && t.endsWith("'"))) {
			return t.startsWith("'") ? cqlQuote(t) : t;
		}

		// function-like (currentUser())
		if (isFunction(t))
			return t;

		return cqlQuote(t);
	}

	private static boolean isFunction(String token) {
		return token.endsWith(")") && token.contains("(");
	}

	/** The last day is included, whatever its hour. */
	private static void addDatesClause(List<String> clauses, String field, String from, String to) {
		LocalDate first = toDate(from);
		LocalDate last = toDate(to);
		if (first != null)
			clauses.add(field + " >= \"" + first + "\"");
		if (last != null)
			clauses.add(field + " < \"" + last.plusDays(1) + "\"");
	}

	/** What is not a yyyy-MM-dd day is not a filter. */
	private static LocalDate toDate(String value) {
		try {
			return value == null ? null : LocalDate.parse(value.trim());
		} catch (DateTimeParseException e) {
			return null;
		}
	}

}
