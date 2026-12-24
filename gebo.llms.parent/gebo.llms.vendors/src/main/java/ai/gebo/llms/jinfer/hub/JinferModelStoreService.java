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
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.qxotic.jinfer.hub.HuggingFaceSource;
import com.qxotic.jinfer.hub.ModelRef;
import com.qxotic.jinfer.hub.ModelScopeSource;
import com.qxotic.jinfer.hub.ModelSource;
import com.qxotic.jinfer.hub.ModelStore;
import com.qxotic.jinfer.hub.RemoteFile;

import ai.gebo.architecture.environment.EnvironmentHolder;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.jinfer.config.JinferProperties;
import ai.gebo.llms.jinfer.hub.model.JinferRemoteFile;
import ai.gebo.llms.jinfer.hub.model.JinferRemoteModelInfo;
import ai.gebo.llms.jinfer.hub.model.JinferRuntimeInfo;
import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * The models area of this node and the hubs behind it, through jinfer-hub's {@link ModelStore}: a
 * model reference in, a local file out.
 * <p>
 * The models area is always {@code GEBO_WORK_DIRECTORY/jinfer/models}, an area the architecture
 * keeps persistent, with one folder per kind of model ({@code chat-models}, {@code embedding-models}
 * ...: {@link JinferModelKind#folderName()}). Each kind has its own store over its folder, and a
 * model is looked up, downloaded, listed and removed in the folder of its kind only. jinfer also
 * reads the shared Hugging Face cache of the machine: a file found only there is never served, and
 * downloading it puts a copy in the folder of its kind.
 * <p>
 * Looking a file up never touches the network; listing a repository and describing a reference
 * ask the hub; downloads are run by {@link JinferDownloadService}.
 */
@Service
public class JinferModelStoreService {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferModelStoreService.class);
	/** the models area, under GEBO_WORK_DIRECTORY */
	public static final String MODELS_AREA = "jinfer/models";

	private final JinferProperties properties;
	private final Path modelsArea;
	private final Map<JinferModelKind, ModelStore> stores = new EnumMap<>(JinferModelKind.class);

	@Autowired
	public JinferModelStoreService(JinferProperties properties) {
		this(properties, defaultModelsArea());
	}

	/** A store service over another models area (the tests' own). */
	JinferModelStoreService(JinferProperties properties, Path modelsArea) {
		this.properties = properties;
		this.modelsArea = modelsArea.toAbsolutePath().normalize();
	}

	/** {@code GEBO_WORK_DIRECTORY/jinfer/models}; the current folder stands in for an unset work directory. */
	static Path defaultModelsArea() {
		final String work = EnvironmentHolder.GEBO_WORK_DIRECTORY_ENVIRONMENT_VALUE;
		if (work == null || work.isBlank()) {
			LOGGER.warn(EnvironmentHolder.GEBO_WORK_DIRECTORY
					+ " is not set: the jinfer models area is under the current folder");
		}
		return Paths.get(work != null && !work.isBlank() ? work.trim() : ".", MODELS_AREA).toAbsolutePath()
				.normalize();
	}

	/** The models area: one folder per kind under it. */
	public Path modelsArea() {
		return modelsArea;
	}

	/** The folder of a kind's model files. */
	public Path root(JinferModelKind kind) {
		return modelsArea.resolve(requireKind(kind).folderName());
	}

	/** The store of a kind, built once: its root and its sources are fixed for the life of the node. */
	public synchronized ModelStore store(JinferModelKind kind) {
		return stores.computeIfAbsent(requireKind(kind), this::build);
	}

	/**
	 * The store of a kind asking the hubs with a Hugging Face token: a store of its own over the
	 * same folder, whose Hugging Face source sends the token. Without a token, the kind's store.
	 */
	ModelStore store(JinferModelKind kind, String token) {
		if (token == null || token.isBlank() || properties.isOffline()) {
			return store(kind);
		}
		return ModelStore.of(root(kind), new JinferHuggingFaceSource(token), new ModelScopeSource());
	}

	private ModelStore build(JinferModelKind kind) {
		// jinfer draws terminal progress bars while downloading: in a server they would only fill
		// the console log, so they are off unless somebody asked for them
		if (System.getProperty("jinfer.progress") == null && System.getenv("JINFER_PROGRESS") == null) {
			System.setProperty("jinfer.progress", "false");
		}
		final Path root = root(kind);
		final ModelStore built = properties.isOffline() ? ModelStore.of(root)
				: ModelStore.of(root, new HuggingFaceSource(), new ModelScopeSource());
		LOGGER.info("jinfer " + kind + " models folder: " + built.root() + (properties.isOffline() ? " (offline)" : ""));
		return built;
	}

	private static JinferModelKind requireKind(JinferModelKind kind) {
		if (kind == null) {
			throw new IllegalArgumentException("The kind of the jinfer model is required");
		}
		return kind;
	}

	public boolean isOffline() {
		return properties.isOffline();
	}

	/** Whether {@code model} is a model reference rather than a local path. */
	public static boolean isRef(String model) {
		return model != null && ModelStore.isRef(model);
	}

	/** Whether a file is in the folder of a kind. */
	boolean isInside(JinferModelKind kind, Path file) {
		return file.toAbsolutePath().normalize().startsWith(root(kind));
	}

	/**
	 * The file a reference or path names in the folder of a kind, or empty; never touches the
	 * network. A file jinfer finds elsewhere (the shared Hugging Face cache) is not served.
	 */
	public Optional<Path> findCached(JinferModelKind kind, String pathOrRef) {
		if (pathOrRef == null || pathOrRef.isBlank()) {
			return Optional.empty();
		}
		final Optional<Path> found;
		try {
			found = store(kind).find(pathOrRef.trim());
		} catch (RuntimeException e) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Cannot look up the jinfer " + kind + " model '" + pathOrRef + "': " + e.getMessage());
			}
			return Optional.empty();
		}
		if (found.isPresent() && !isInside(kind, found.get())) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("jinfer " + kind + " model '" + pathOrRef + "' is only at " + found.get()
						+ ", outside the models folder " + root(kind) + ": not served");
			}
			return Optional.empty();
		}
		return found;
	}

	/** Whether the model and every companion are in the folder of a kind. */
	public boolean isCached(JinferModelKind kind, String ref, Map<String, String> companions) {
		return missing(kind, ref, companions).isEmpty();
	}

	/** The references among the model and its companions that are not in the folder of a kind. */
	public List<String> missing(JinferModelKind kind, String ref, Map<String, String> companions) {
		final List<String> missing = new ArrayList<>();
		if (findCached(kind, ref).isEmpty()) {
			missing.add(ref);
		}
		if (companions != null) {
			for (String companion : companions.values()) {
				if (companion != null && !companion.isBlank() && findCached(kind, companion).isEmpty()) {
					missing.add(companion);
				}
			}
		}
		return missing;
	}

	/**
	 * The local file of a model a configuration names, refused with a message telling how to get
	 * it when it is not in the folder of its kind: a model starts only from files already downloaded.
	 */
	public Path requireCached(JinferModelKind kind, String what, String pathOrRef) throws LLMConfigException {
		if (pathOrRef == null || pathOrRef.isBlank()) {
			throw new LLMConfigException("The jinfer " + what + " names no model");
		}
		final Optional<Path> found = findCached(kind, pathOrRef);
		if (found.isEmpty()) {
			throw new LLMConfigException("The jinfer " + what + " '" + pathOrRef + "' is not in the "
					+ requireKind(kind).folderName() + " folder (" + root(kind) + ") of this node: download it first");
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + what + " '" + pathOrRef + "' served from " + found.get());
		}
		return found.get();
	}

	/** The local files of the companions, keyed by capability, each refused when not downloaded. */
	public Map<String, Path> requireCachedCompanions(JinferModelKind kind, Map<String, String> companions)
			throws LLMConfigException {
		final Map<String, Path> paths = new LinkedHashMap<>();
		if (companions != null) {
			for (Map.Entry<String, String> companion : companions.entrySet()) {
				if (companion.getValue() == null || companion.getValue().isBlank()) {
					continue;
				}
				paths.put(companion.getKey(),
						requireCached(kind, companion.getKey() + " companion", companion.getValue()));
			}
		}
		return paths;
	}

	/**
	 * Every model file in the folder of a kind: jinfer's GGUF files (those of the shared Hugging Face
	 * cache left out) and the {@code .bin} companions.
	 */
	public List<ModelStore.Cached> cached(JinferModelKind kind) {
		final List<ModelStore.Cached> cached = new ArrayList<>();
		for (ModelStore.Cached file : store(kind).cached()) {
			if (findCached(kind, file.ref()).isPresent()) {
				cached.add(file);
			}
		}
		cached.addAll(cachedCompanionFiles(kind));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " models folder holds " + cached.size() + " file(s)");
		}
		return cached;
	}

	/**
	 * The {@code .bin} companions (a speech lexicon, a voice) downloaded in the folder of a kind:
	 * jinfer lists only its GGUF files, so without these a companion could neither be chosen nor
	 * removed. A file is listed by its reference only when that reference finds this very file again.
	 */
	List<ModelStore.Cached> cachedCompanionFiles(JinferModelKind kind) {
		final Path root = root(kind);
		final List<ModelStore.Cached> found = new ArrayList<>();
		if (!Files.isDirectory(root)) {
			return found;
		}
		try (Stream<Path> files = Files.walk(root)) {
			files.filter(Files::isRegularFile)
					.filter(f -> f.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".bin"))
					.forEach(f -> {
						final StringBuilder ref = new StringBuilder();
						for (Path segment : root.relativize(f)) {
							if (!ref.isEmpty()) {
								ref.append('/');
							}
							ref.append(segment);
						}
						final Optional<Path> again = findCached(kind, ref.toString());
						if (again.isPresent() && again.get().toAbsolutePath().normalize()
								.equals(f.toAbsolutePath().normalize())) {
							long size = 0;
							try {
								size = Files.size(f);
							} catch (IOException e) {
								LOGGER.warn("Cannot read the size of " + f + ": " + e.getMessage());
							}
							found.add(new ModelStore.Cached(ref.toString(), size));
						} else if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("The file " + f + " of the jinfer models area has no reference of its own");
						}
					});
		} catch (IOException | UncheckedIOException e) {
			LOGGER.warn("Cannot list the companion files of the jinfer models folder " + root + ": " + e.getMessage());
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " models folder holds " + found.size()
					+ " companion file(s) besides the GGUF ones");
		}
		return found;
	}

	/**
	 * Downloads into the folder of a kind the files not already there, and returns the local file of
	 * each. A file jinfer would otherwise serve from the shared Hugging Face cache is downloaded
	 * again into the folder, so that every model file lives in the models area.
	 */
	public List<Path> download(JinferModelKind kind, List<String> files) {
		return download(kind, files, null);
	}

	/** As {@link #download(JinferModelKind, List)}, asking Hugging Face with a token when one is given. */
	public List<Path> download(JinferModelKind kind, List<String> files, String token) {
		final List<String> missing = files.stream().filter(f -> findCached(kind, f).isEmpty()).toList();
		if (!missing.isEmpty()) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Downloading " + missing + " into " + root(kind)
						+ (token != null ? " with a Hugging Face token" : ""));
			}
			store(kind, token).pullAll(missing, true);
		}
		final List<Path> paths = new ArrayList<>();
		for (String file : files) {
			paths.add(findCached(kind, file).orElseThrow(() -> new IllegalStateException(
					"'" + file + "' was downloaded but is not in the models folder " + root(kind))));
		}
		return paths;
	}

	/**
	 * The GGUF files (and the {@code .bin} companions, such as a speech lexicon) of the top folder
	 * of a repository, as the hub lists them, each with the reference that names it exactly and
	 * whether it is already in the folder of the kind.
	 */
	public List<JinferRemoteFile> repositoryFiles(JinferModelKind kind, String repositoryRef) throws IOException {
		return repositoryFiles(kind, repositoryRef, null);
	}

	/** As {@link #repositoryFiles(JinferModelKind, String)}, asking Hugging Face with a token when one is given. */
	public List<JinferRemoteFile> repositoryFiles(JinferModelKind kind, String repositoryRef, String token)
			throws IOException {
		if (properties.isOffline()) {
			throw new IOException("This node runs jinfer offline: the hubs are not asked");
		}
		ModelStore.requireRef(repositoryRef);
		final ModelRef ref = ModelRef.parse(repositoryRef.trim());
		final ModelSource source = sourceFor(ref, token);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Listing the jinfer repository " + ref + " through " + source + " for " + kind);
		}
		final List<JinferRemoteFile> files = new ArrayList<>();
		for (RemoteFile file : source.list(ref, "")) {
			final String lower = file.path().toLowerCase(Locale.ROOT);
			if (!lower.endsWith(".gguf") && !lower.endsWith(".bin")) {
				continue;
			}
			final String fileRef = fileRef(ref, file.path());
			files.add(new JinferRemoteFile(file.path(), file.sizeBytes(), fileRef,
					findCached(kind, fileRef).isPresent()));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The jinfer repository " + ref + " lists " + files.size() + " model files");
		}
		return files;
	}

	/**
	 * The paths of every file of the repository of a reference, its sub-folders included when the
	 * hub can list them at once (Hugging Face); another hub gives its top folder only.
	 */
	public List<RemoteFile> repositoryTree(String reference, String token) throws IOException {
		if (properties.isOffline()) {
			throw new IOException("This node runs jinfer offline: the hubs are not asked");
		}
		ModelStore.requireRef(reference);
		final ModelRef ref = ModelRef.parse(reference.trim());
		final List<RemoteFile> files;
		if (JinferHuggingFaceSource.HOST.equals(ref.host())) {
			files = new JinferHuggingFaceSource(token).listTree(ref);
		} else {
			files = sourceFor(ref, token).list(ref, "");
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("The repository of " + reference + " holds " + files.size() + " file(s)");
		}
		return files;
	}

	/** The local folder of the repository of a downloaded file (host/owner/repository under the kind's folder), or null. */
	public Path repositoryFolder(JinferModelKind kind, Path file) {
		final Path root = root(kind).toAbsolutePath().normalize();
		final Path normalized = file.toAbsolutePath().normalize();
		if (!normalized.startsWith(root)) {
			return null;
		}
		final Path relative = root.relativize(normalized);
		return relative.getNameCount() > 3 ? root.resolve(relative.subpath(0, 3)) : null;
	}

	/**
	 * The reference naming exactly a file of a repository folder ({@link #repositoryFolder}):
	 * owner/repository/path, the host first when it is not Hugging Face.
	 */
	public String localRef(JinferModelKind kind, Path file) {
		final Path relative = root(kind).toAbsolutePath().normalize().relativize(file.toAbsolutePath().normalize());
		final StringBuilder out = new StringBuilder();
		for (int i = 0; i < relative.getNameCount(); i++) {
			final String segment = relative.getName(i).toString();
			if (i == 0 && JinferHuggingFaceSource.HOST.equals(segment)) {
				continue;
			}
			if (!out.isEmpty()) {
				out.append('/');
			}
			out.append(segment);
		}
		return out.toString();
	}

	/**
	 * The repository file a reference selects and its size, asked to the hub without downloading;
	 * a reference already in the folder of the kind is answered from there.
	 */
	public JinferRemoteModelInfo describe(JinferModelKind kind, String reference) throws IOException {
		return describe(kind, reference, null);
	}

	/** As {@link #describe(JinferModelKind, String)}, asking Hugging Face with a token when one is given. */
	public JinferRemoteModelInfo describe(JinferModelKind kind, String reference, String token) throws IOException {
		final String trimmed = reference != null ? reference.trim() : null;
		final Optional<Path> cached = findCached(kind, trimmed);
		if (cached.isPresent()) {
			long size = -1;
			try {
				size = Files.size(cached.get());
			} catch (IOException e) {
				LOGGER.warn("Cannot read the size of " + cached.get() + ": " + e.getMessage());
			}
			return new JinferRemoteModelInfo(trimmed, cached.get().getFileName().toString(), size >= 0 ? size : null,
					true);
		}
		if (!isRef(trimmed)) {
			throw new IOException("'" + reference + "' is neither a model reference nor a file on this node");
		}
		if (properties.isOffline()) {
			throw new IOException("This node runs jinfer offline and '" + reference + "' is not in its models area");
		}
		final String file;
		try {
			file = store(kind, token).select(trimmed);
		} catch (RuntimeException e) {
			throw new IOException(e.getMessage(), e);
		}
		final ModelRef ref = ModelRef.parse(trimmed);
		final int slash = file.lastIndexOf('/');
		final String dir = slash > 0 ? file.substring(0, slash) : "";
		Long size = null;
		for (RemoteFile remote : sourceFor(ref, token).list(ref, dir)) {
			if (remote.path().equals(file)) {
				size = remote.sizeBytes() > 0 ? remote.sizeBytes() : null;
				break;
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer reference " + trimmed + " selects " + file + " (" + size + " bytes)");
		}
		return new JinferRemoteModelInfo(trimmed, file, size, false);
	}

	/**
	 * Moves files from the folder of a kind to the folder of another, each to the same place under
	 * it, with the quant selections of their repository naming them: a file whose header proves it
	 * is a model of another kind goes where that kind is looked for. Returns the files moved, at
	 * their new place; a file not in the first folder is left alone.
	 */
	public List<Path> relocate(JinferModelKind from, JinferModelKind to, List<String> files) throws IOException {
		final Path source = root(from);
		final Path target = root(to);
		final List<Path> moved = new ArrayList<>();
		for (String file : files) {
			final Optional<Path> found = findCached(from, file);
			if (found.isEmpty()) {
				continue;
			}
			final Path path = found.get().toAbsolutePath().normalize();
			final Path destination = target.resolve(source.relativize(path));
			Files.createDirectories(destination.getParent());
			if (Files.exists(destination)) {
				// the other kind's folder has it already: this copy is a duplicate
				Files.delete(path);
			} else {
				Files.move(path, destination);
			}
			moveQuantSelections(path, destination);
			LOGGER.info("jinfer file " + path.getFileName() + " moved from the " + from.folderName() + " folder to the "
					+ to.folderName() + " folder");
			moved.add(destination);
			pruneEmptyFolders(path.getParent(), source);
		}
		return moved;
	}

	/** Deletes the folders a move left empty, up to the folder of the kind, which stays. */
	private static void pruneEmptyFolders(Path folder, Path root) throws IOException {
		final Path top = root.toAbsolutePath().normalize();
		for (Path current = folder; current != null && current.startsWith(top) && !current.equals(top); current = current
				.getParent()) {
			final Path quants = current.resolve("quants");
			if (Files.isDirectory(quants)) {
				try (Stream<Path> left = Files.list(quants)) {
					if (left.findAny().isEmpty()) {
						Files.delete(quants);
					}
				}
			}
			try (Stream<Path> left = Files.list(current)) {
				if (left.findAny().isPresent()) {
					return;
				}
			}
			Files.delete(current);
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Empty jinfer folder " + current + " deleted");
			}
		}
	}

	/**
	 * jinfer remembers which file a quant selector ({@code owner/repo:Q8_0}) picked in a
	 * {@code quants} folder next to the files of the repository: the selections naming a moved
	 * file move with it.
	 */
	private static void moveQuantSelections(Path from, Path to) throws IOException {
		final Path quants = from.getParent().resolve("quants");
		if (!Files.isDirectory(quants)) {
			return;
		}
		final String name = from.getFileName().toString();
		try (Stream<Path> selections = Files.list(quants)) {
			for (Path selection : selections.filter(Files::isRegularFile).toList()) {
				final String picked = Files.readString(selection).trim();
				if (picked.equals(name) || picked.endsWith("/" + name)) {
					final Path destination = to.getParent().resolve("quants").resolve(selection.getFileName());
					Files.createDirectories(destination.getParent());
					Files.move(selection, destination, StandardCopyOption.REPLACE_EXISTING);
					if (LOGGER.isDebugEnabled()) {
						LOGGER.debug("Quant selection " + selection.getFileName() + " of " + name + " moved to " + destination);
					}
				}
			}
		}
	}

	/** Removes a model file from the folder of a kind; false when it was not there. */
	public boolean remove(JinferModelKind kind, String ref) {
		if (findCached(kind, ref).isEmpty()) {
			LOGGER.info("jinfer " + kind + " model '" + ref + "' was not in the models folder " + root(kind));
			return false;
		}
		final boolean removed = store(kind).remove(ref);
		LOGGER.info("jinfer " + kind + " model '" + ref + "' " + (removed ? "removed from" : "was not in")
				+ " the models folder " + root(kind));
		return removed;
	}

	/** What this node offers to run jinfer models. */
	public JinferRuntimeInfo runtimeInfo() {
		final JinferRuntimeInfo info = new JinferRuntimeInfo();
		info.setJavaVersion(System.getProperty("java.version"));
		info.setJavaVersionSupported(Runtime.version().feature() >= 25);
		info.setVectorModulePresent(ModuleLayer.boot().findModule("jdk.incubator.vector").isPresent());
		info.setReady(info.isJavaVersionSupported() && info.isVectorModulePresent());
		info.setOffline(properties.isOffline());
		info.setAvailableProcessors(Runtime.getRuntime().availableProcessors());
		info.setMaxHeapBytes(Runtime.getRuntime().maxMemory());
		info.setNode(nodeName());
		info.setModelsDirectory(modelsArea.toString());
		return info;
	}

	/** This node's host name, to tell the nodes apart where each keeps its own models. */
	public static String nodeName() {
		try {
			return InetAddress.getLocalHost().getHostName();
		} catch (IOException e) {
			return "unknown";
		}
	}

	private ModelSource sourceFor(ModelRef ref, String token) throws IOException {
		final ModelSource huggingFace = token != null && !token.isBlank() ? new JinferHuggingFaceSource(token)
				: new HuggingFaceSource();
		for (ModelSource source : List.of(huggingFace, new ModelScopeSource())) {
			if (source.supports(ref)) {
				return source;
			}
		}
		throw new IOException("No hub serves the host " + ref.host());
	}

	/** The reference naming exactly {@code path} in the repository of {@code ref}. */
	static String fileRef(ModelRef ref, String path) {
		final StringBuilder out = new StringBuilder();
		if (!"hf.co".equals(ref.host())) {
			out.append(ref.host()).append('/');
		}
		out.append(ref.owner()).append('/').append(ref.repo());
		if (ref.revision() != null && !ref.revision().isBlank()) {
			out.append('@').append(ref.revision());
		}
		out.append('/').append(path);
		return out.toString();
	}
}
