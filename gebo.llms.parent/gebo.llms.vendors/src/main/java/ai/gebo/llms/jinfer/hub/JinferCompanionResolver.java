/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.chat.Models;

import ai.gebo.llms.jinfer.hub.model.JinferModelCompanion;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * Finds the companion files of a model without anybody naming them. jinfer declares, for every
 * architecture it runs, the companions its port loads and the word their file names carry
 * ({@link Models#companionFiles(Path)}: "media" in an {@code mmproj} file, "speculation" in an
 * {@code mtp} one, "lexicon", "voice"); the files are those of the model's own repository whose
 * name, or folder, carries that word.
 * <p>
 * Of several files serving one capability, the one of the model's quantization is taken, else the
 * first of F16, BF16, Q8_0 and F32, else the first by name: they are variants of the same file.
 * A voice is the exception: the voices of a speech model are alternatives, every one is downloaded
 * and the configuration chooses one (the first by name when it does not).
 * <p>
 * The companions are downloaded with their model ({@link #remoteCompanions}) and found again next
 * to it in the models folder when the model starts ({@link #localCompanions}). A companion the
 * configuration names itself (the catalog's) always wins.
 */
@Service
public class JinferCompanionResolver {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferCompanionResolver.class);
	/** The capability whose files are alternatives the configuration chooses among. */
	public static final String VOICE = "voice";
	/** A quantization in a file name: the one a companion of the same quantization shares. */
	private static final Pattern QUANT = Pattern
			.compile("(?i)(?<![a-z0-9])(i?q\\d(?:_[a-z0-9]+)*|bf16|f16|f32)(?![a-z0-9])");
	/** The precisions preferred, in order, when no companion shares the model's quantization. */
	private static final List<String> PREFERRED = List.of("f16", "bf16", "q8_0", "f32");

	private final JinferModelStoreService store;
	private final Function<Path, Map<String, String>> declarations;
	/** jinfer's declaration of a local file, kept while the file is unchanged: reading a header is not free. */
	private final Map<Path, Declared> declared = new ConcurrentHashMap<>();

	private record Declared(FileTime modified, Map<String, String> companions) {
	}

	/** A file of a repository, by its path in it, with its size when known. */
	public record RepositoryFile(String path, long sizeBytes) {
	}

	@Autowired
	public JinferCompanionResolver(JinferModelStoreService store) {
		this(store, JinferCompanionResolver::readDeclaration);
	}

	/** A resolver reading the declarations with {@code declarations} (the tests' own). */
	JinferCompanionResolver(JinferModelStoreService store, Function<Path, Map<String, String>> declarations) {
		this.store = store;
		this.declarations = declarations;
	}

	private static Map<String, String> readDeclaration(Path model) {
		try {
			return Models.companionFiles(model);
		} catch (IOException | RuntimeException e) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer declares no companion for " + model.getFileName() + ": " + e.getMessage());
			}
			return Map.of();
		}
	}

	/**
	 * The companions jinfer loads with a local model file, by capability, each with the word its
	 * file names carry; empty for a file that is not a model jinfer runs (a companion itself).
	 */
	public Map<String, String> declaredCompanions(Path model) {
		FileTime modified;
		try {
			modified = Files.getLastModifiedTime(model);
		} catch (IOException e) {
			modified = null;
		}
		final Path key = model.toAbsolutePath().normalize();
		final Declared known = declared.get(key);
		if (known != null && modified != null && modified.equals(known.modified())) {
			return known.companions();
		}
		final Map<String, String> companions = Map.copyOf(declarations.apply(model));
		if (modified != null) {
			declared.put(key, new Declared(modified, companions));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer declares for " + model.getFileName() + " the companions " + companions);
		}
		return companions;
	}

	/**
	 * The files of a repository serving a capability whose files carry {@code word}, the preferred
	 * first: the model's own file is never its companion, and only GGUF and {@code .bin} files count.
	 */
	static List<String> candidates(String word, String modelPath, Collection<String> repositoryPaths) {
		final String lowerWord = word.toLowerCase(Locale.ROOT);
		final String quant = quantOf(modelPath);
		final List<String> found = new ArrayList<>();
		for (String path : repositoryPaths) {
			if (path == null || path.equals(modelPath)) {
				continue;
			}
			final String lower = path.toLowerCase(Locale.ROOT);
			if (!lower.endsWith(".gguf") && !lower.endsWith(".bin")) {
				continue;
			}
			if (lower.contains(lowerWord)) {
				found.add(path);
			}
		}
		found.sort(Comparator.comparingInt((String path) -> rank(path, quant))
				.thenComparing(path -> path.toLowerCase(Locale.ROOT)));
		return found;
	}

	/** The quantization a file name carries (q8_0, f16...), lower case, or null. */
	static String quantOf(String path) {
		if (path == null) {
			return null;
		}
		final String name = path.substring(path.lastIndexOf('/') + 1);
		String last = null;
		final Matcher matcher = QUANT.matcher(name);
		while (matcher.find()) {
			last = matcher.group(1).toLowerCase(Locale.ROOT);
		}
		return last;
	}

	private static int rank(String path, String modelQuant) {
		final String quant = quantOf(path);
		if (quant == null) {
			return PREFERRED.size() + 1;
		}
		if (quant.equals(modelQuant)) {
			return 0;
		}
		final int preferred = PREFERRED.indexOf(quant);
		return preferred >= 0 ? preferred + 1 : PREFERRED.size() + 1;
	}

	/**
	 * The companion files of a just downloaded model still to fetch from its repository, those of
	 * the capabilities the configuration names itself left out: the preferred file of each
	 * capability, every voice. Nothing for a model given as a local path, or of no repository.
	 */
	public List<RepositoryFile> remoteCompanions(JinferModelKind kind, String modelRef, Path model,
			Set<String> named, String token) throws IOException {
		final Map<String, String> declared = declaredCompanions(model);
		final List<RepositoryFile> wanted = new ArrayList<>();
		if (declared.isEmpty() || !JinferModelStoreService.isRef(modelRef)) {
			return wanted;
		}
		final Path folder = store.repositoryFolder(kind, model);
		if (folder == null) {
			return wanted;
		}
		final String modelPath = slashed(folder.relativize(model.toAbsolutePath().normalize()));
		final Map<String, Long> sizes = new LinkedHashMap<>();
		for (RepositoryFile file : repositoryFiles(modelRef, token)) {
			sizes.put(file.path(), file.sizeBytes());
		}
		for (Map.Entry<String, String> companion : declared.entrySet()) {
			if (named != null && named.contains(companion.getKey())) {
				continue;
			}
			final List<String> candidates = candidates(companion.getValue(), modelPath, sizes.keySet());
			if (candidates.isEmpty()) {
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("The repository of " + modelRef + " has no " + companion.getKey() + " companion (no "
							+ companion.getValue() + " file)");
				}
				continue;
			}
			final List<String> taken = VOICE.equals(companion.getKey()) ? candidates : candidates.subList(0, 1);
			for (String path : taken) {
				wanted.add(new RepositoryFile(path, sizes.getOrDefault(path, -1L)));
			}
			LOGGER.info("jinfer model " + modelRef + " loads its " + companion.getKey() + " companion from "
					+ (taken.size() == 1 ? taken.get(0) : taken.size() + " files (" + taken.get(0) + "...)"));
		}
		return wanted;
	}

	/** The files of the repository of a reference, by the hub. */
	List<RepositoryFile> repositoryFiles(String modelRef, String token) throws IOException {
		return store.repositoryTree(modelRef, token).stream().map(f -> new RepositoryFile(f.path(), f.sizeBytes()))
				.toList();
	}

	/** The reference of a file of the repository of a downloaded model, to download it into the same folder. */
	public String refOf(JinferModelKind kind, Path model, String path) {
		final Path folder = store.repositoryFolder(kind, model);
		return store.localRef(kind, folder.resolve(path));
	}

	/**
	 * The companion files of a local model found next to it in its repository folder, by capability,
	 * for the capabilities the configuration does not name: the preferred file of each, the voice
	 * first by name.
	 */
	public Map<String, Path> localCompanions(JinferModelKind kind, Path model, Set<String> named) {
		final Map<String, Path> found = new LinkedHashMap<>();
		for (JinferModelCompanion companion : describe(kind, model, Map.of())) {
			if (named != null && named.contains(companion.getCapability()) || companion.getRef() == null) {
				continue;
			}
			store.findCached(kind, companion.getRef()).ifPresent(path -> found.put(companion.getCapability(), path));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer model " + model.getFileName() + " loads with the companions found next to it: " + found);
		}
		return found;
	}

	/**
	 * Every companion jinfer declares for a local model, with the files of its repository folder
	 * that can serve it; a companion the configuration names ({@code named}) is the one used.
	 */
	public List<JinferModelCompanion> describe(JinferModelKind kind, Path model, Map<String, String> named) {
		final List<JinferModelCompanion> described = new ArrayList<>();
		final Map<String, String> declared = declaredCompanions(model);
		final Path folder = store.repositoryFolder(kind, model);
		final List<String> local = folder != null ? localFiles(folder) : List.of();
		final String modelPath = folder != null ? slashed(folder.relativize(model.toAbsolutePath().normalize())) : null;
		for (Map.Entry<String, String> companion : declared.entrySet()) {
			final List<String> candidates = candidates(companion.getValue(), modelPath, local).stream()
					.map(path -> store.localRef(kind, folder.resolve(path))).toList();
			final String name = named != null ? named.get(companion.getKey()) : null;
			final boolean isNamed = name != null && !name.isBlank();
			final String ref = isNamed ? name : candidates.isEmpty() ? null : candidates.get(0);
			described.add(new JinferModelCompanion(companion.getKey(), ref, new ArrayList<>(candidates),
					VOICE.equals(companion.getKey()), ref != null && store.findCached(kind, ref).isPresent(), isNamed));
		}
		if (named != null) {
			named.forEach((capability, ref) -> {
				if (ref != null && !ref.isBlank() && !declared.containsKey(capability)) {
					described.add(new JinferModelCompanion(capability, ref, new ArrayList<>(List.of(ref)), false,
							store.findCached(kind, ref).isPresent(), true));
				}
			});
		}
		return described;
	}

	/**
	 * Whether a local GGUF file is a companion of another model of its repository folder rather than
	 * a model to choose (the voices of a speech model): its name carries a word another file of the
	 * folder declares.
	 */
	public boolean isCompanionFile(JinferModelKind kind, Path file) {
		final Path folder = store.repositoryFolder(kind, file);
		if (folder == null) {
			return false;
		}
		final String path = slashed(folder.relativize(file.toAbsolutePath().normalize()));
		for (String other : localFiles(folder)) {
			if (other.equals(path) || !other.toLowerCase(Locale.ROOT).endsWith(".gguf")) {
				continue;
			}
			for (String word : declaredCompanions(folder.resolve(other)).values()) {
				if (candidates(word, other, List.of(path)).contains(path)) {
					return true;
				}
			}
		}
		return false;
	}

	/** The GGUF and .bin files of a local repository folder, by their path in it. */
	private static List<String> localFiles(Path folder) {
		if (!Files.isDirectory(folder)) {
			return List.of();
		}
		try (Stream<Path> files = Files.walk(folder, 4)) {
			return files.filter(Files::isRegularFile).filter(f -> {
				final String name = f.getFileName().toString().toLowerCase(Locale.ROOT);
				return name.endsWith(".gguf") || name.endsWith(".bin");
			}).map(f -> slashed(folder.relativize(f))).sorted().toList();
		} catch (IOException | UncheckedIOException e) {
			LOGGER.warn("Cannot list the jinfer repository folder " + folder + ": " + e.getMessage());
			return List.of();
		}
	}

	private static String slashed(Path relative) {
		final StringBuilder out = new StringBuilder();
		for (Path segment : relative) {
			if (!out.isEmpty()) {
				out.append('/');
			}
			out.append(segment);
		}
		return out.toString();
	}

	/** The companion file the configuration's model loads for a capability, when one is found. */
	public Optional<Path> localCompanion(JinferModelKind kind, Path model, String capability) {
		return Optional.ofNullable(localCompanions(kind, model, Set.of()).get(capability));
	}
}
