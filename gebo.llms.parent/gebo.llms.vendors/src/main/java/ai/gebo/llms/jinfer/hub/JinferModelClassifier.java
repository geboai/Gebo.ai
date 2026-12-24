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
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.TreeSet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.qxotic.format.gguf.GGUF;
import com.qxotic.jinfer.chat.ModelProvider;

import ai.gebo.llms.jinfer.model.JinferModelKind;

/**
 * Tells the kind of model a GGUF file is from its header alone, the way jinfer itself tells it when
 * loading: the {@code general.architecture} picks jinfer's port (the {@link ModelProvider} the
 * classpath registers for it), the kinds that port can load are those it implements, and the
 * header keys jinfer reads decide between them: {@code <arch>.decision.type} marks a decision model
 * (jinfer refuses any other as one), the port's {@link ModelProvider#retrieval(GGUF) retrieval}
 * face an embedding or a reranking model, and a language model whose header carries no pooling is
 * a chat model.
 * <p>
 * A kind is told only when the header proves it: a file of an architecture no port loads (a
 * companion such as a multimodal projector), or one whose header leaves several kinds open, has no
 * evident kind, and is never moved on a guess.
 */
@Service
public class JinferModelClassifier {
	private static final Logger LOGGER = LoggerFactory.getLogger(JinferModelClassifier.class);

	/** What the header of a file says: the kinds its port can load, and the one it is when the header proves it. */
	public record Classification(String architecture, Set<JinferModelKind> possible, JinferModelKind evident,
			String reason) {
		public Optional<JinferModelKind> evidentKind() {
			return Optional.ofNullable(evident);
		}
	}

	private final List<ModelProvider> providers;

	public JinferModelClassifier() {
		this(discover());
	}

	/** A classifier over these ports (the tests' own). */
	JinferModelClassifier(List<ModelProvider> providers) {
		this.providers = providers;
	}

	private static List<ModelProvider> discover() {
		final List<ModelProvider> found = new ArrayList<>();
		try {
			ServiceLoader.load(ModelProvider.class, JinferModelClassifier.class.getClassLoader()).forEach(found::add);
		} catch (RuntimeException | ServiceConfigurationError e) {
			LOGGER.error("Cannot discover the jinfer model ports: no downloaded model will be classified", e);
		}
		if (found.isEmpty()) {
			LOGGER.warn("No jinfer model port registered: no downloaded model will be classified");
		} else if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer model ports: " + found.stream().map(p -> p.getClass().getSimpleName() + p.architectures()).toList());
		}
		return found;
	}

	/** Reads the header of a local GGUF file (not its weights) and classifies it. */
	public Classification classify(Path file) throws IOException {
		final GGUF gguf = GGUF.read(file);
		final Classification classification = classify(gguf);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer file " + file.getFileName() + ": " + classification);
		}
		return classification;
	}

	/** Classifies a parsed GGUF header. */
	public Classification classify(GGUF gguf) {
		final String architecture = gguf.getStringOrDefault("general.architecture", null);
		if (architecture == null || architecture.isBlank()) {
			return new Classification(null, Set.of(), null, "the header names no architecture");
		}
		final Optional<ModelProvider> port = providers.stream()
				.filter(p -> p.architectures().contains(architecture))
				.max(Comparator.comparingInt(ModelProvider::priority));
		if (port.isEmpty()) {
			return new Classification(architecture, Set.of(), null,
					"no jinfer port loads the architecture " + architecture + " (a companion file, or an unsupported model)");
		}
		final ModelProvider provider = port.get();
		final Set<JinferModelKind> possible = kindsOf(provider);
		final boolean decisionKey = !gguf.getStringOrDefault(architecture + ".decision.type", "").isEmpty();
		if (possible.contains(JinferModelKind.DECISION)) {
			if (decisionKey) {
				return new Classification(architecture, possible, JinferModelKind.DECISION,
						"the header carries " + architecture + ".decision.type");
			}
			// jinfer refuses a decision load of a checkpoint without the key
			possible.remove(JinferModelKind.DECISION);
		}
		Optional<ModelProvider.Retrieval> retrieval = Optional.empty();
		try {
			retrieval = provider.retrieval(gguf);
		} catch (RuntimeException e) {
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("The " + architecture + " port cannot tell the retrieval face: " + e.getMessage());
			}
		}
		if (retrieval.isPresent()) {
			final JinferModelKind kind = retrieval.get() == ModelProvider.Retrieval.EMBEDDING ? JinferModelKind.EMBEDDING
					: JinferModelKind.RANKER;
			if (possible.contains(kind)) {
				return new Classification(architecture, possible, kind, "the " + architecture + " port reads it as "
						+ retrieval.get().name().toLowerCase(Locale.ROOT));
			}
		}
		final boolean pooled = gguf.containsKey(architecture + ".pooling_type")
				|| gguf.containsKey(architecture + ".embedding_length_out");
		if (retrieval.isEmpty() && !pooled && possible.contains(JinferModelKind.CHAT)) {
			return new Classification(architecture, possible, JinferModelKind.CHAT,
					"a language model whose header has no pooling: a chat model");
		}
		if (possible.size() == 1) {
			final JinferModelKind only = possible.iterator().next();
			return new Classification(architecture, possible, only,
					"the " + architecture + " port loads only " + only + " models");
		}
		return new Classification(architecture, possible, null,
				"the header leaves " + possible + " open");
	}

	/**
	 * The GGUF architectures ({@code general.architecture}) jinfer loads as a kind: those of every
	 * port implementing that kind's load, in their alphabetical order.
	 */
	public Set<String> architecturesOf(JinferModelKind kind) {
		final Set<String> architectures = new TreeSet<>();
		for (ModelProvider provider : providers) {
			if (kindsOf(provider).contains(kind)) {
				architectures.addAll(provider.architectures());
			}
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("jinfer " + kind + " architectures: " + architectures);
		}
		return architectures;
	}

	/** The kinds a port loads: the load methods it implements rather than inherits. */
	static Set<JinferModelKind> kindsOf(ModelProvider provider) {
		final Set<JinferModelKind> kinds = EnumSet.noneOf(JinferModelKind.class);
		for (Method method : provider.getClass().getMethods()) {
			if (method.getDeclaringClass() == ModelProvider.class || method.getDeclaringClass() == Object.class) {
				continue;
			}
			switch (method.getName()) {
			case "loadLanguage" -> kinds.add(JinferModelKind.CHAT);
			case "loadEmbedder" -> kinds.add(JinferModelKind.EMBEDDING);
			case "loadReranker" -> kinds.add(JinferModelKind.RANKER);
			case "loadDecisionModel" -> kinds.add(JinferModelKind.DECISION);
			case "loadSpeech" -> kinds.add(JinferModelKind.TEXT_TO_SPEECH);
			case "loadTranscription" -> kinds.add(JinferModelKind.TRANSCRIPT);
			default -> {
			}
			}
		}
		return kinds;
	}
}
