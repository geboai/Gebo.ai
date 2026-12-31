package ai.gebo.llms.chat.abstraction.layer.session.model;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.architecture.ai.model.ITokensCountable;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.DeliverableIntent;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GResponseDocumentRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CSSSimplefiedInteraction implements ITokensCountable, Cloneable {
	private String user = null;
	private Integer userTokenSize = null;
	private String assistant = null;
	private Integer assistantTokenSize = null;
	private String pipelineRoutingDecision = null;
	private Integer interactionIndex = null;
	private String requestId = null;
	private DeliverableIntent userIntent = null;
	/**
	 * The documents the answer rested on (without the fragments they were found by),
	 * null for the interactions saved before they were kept.
	 */
	private List<GResponseDocumentRef> documentsRef = null;
	/**
	 * The names of the documents the tools only listed for the answer (not read) that it
	 * names, null when none.
	 */
	private List<String> listedDocumentNames = null;
	// the files the tools of the request wrote: the agents of the next requests are told of them
	private List<ai.gebo.architecture.ai.files.GConversationFile> writtenFiles = null;
	/**
	 * The end of the answer the platform wrote and not the model: what a tool put to
	 * the user (a form, a question) when the work stopped to wait for them, null when
	 * the answer has none.
	 */
	private String putToTheUser = null;

	/**
	 * Keeps apart what a tool put to the user, when the answer ends with it.
	 *
	 * @param rendered what the work waits for as rendered in the answer, empty for none
	 */
	public void keepPutToTheUser(String rendered) {
		this.putToTheUser = rendered != null && !rendered.isBlank() && assistant != null
				&& assistant.endsWith(rendered) ? rendered : null;
	}

	/** The part of the answer the model wrote, null when it wrote none. */
	public String writtenByTheModel() {
		if (putToTheUser == null || assistant == null || !assistant.endsWith(putToTheUser)) {
			return assistant;
		}
		final String written = assistant.substring(0, assistant.length() - putToTheUser.length()).strip();
		return written.isEmpty() ? null : written;
	}

	/** The documents an answer rested on, as kept with the chat's history. */
	public static List<GResponseDocumentRef> keptDocuments(List<GResponseDocumentRef> answerDocuments) {
		if (answerDocuments == null || answerDocuments.isEmpty()) {
			return null;
		}
		final List<GResponseDocumentRef> kept = new ArrayList<>();
		for (GResponseDocumentRef ref : answerDocuments) {
			if (ref != null) {
				kept.add(ref.withoutReferences());
			}
		}
		return kept;
	}

	/**
	 * The names of the documents the answer rested on, read then, in their order and
	 * once each: what the model is told of them with the chat's earlier answers.
	 */
	public List<String> documentNames() {
		final List<String> names = new ArrayList<>();
		if (documentsRef == null) {
			return names;
		}
		for (GResponseDocumentRef ref : documentsRef) {
			final String name = ref.getName() != null ? ref.getName()
					: ref.getNestedSearchResult() != null && ref.getNestedSearchResult().getResultReference() != null
							? ref.getNestedSearchResult().getResultReference().getUri()
							: null;
			if (name != null && !names.contains(name)) {
				names.add(name);
			}
		}
		return names;
	}

	/**
	 * The size of what the model is told of the documents of this answer: the names of
	 * the ones it rested on and of the ones the tools only listed.
	 */
	public int documentsTokensSize() {
		final List<String> names = new ArrayList<>(documentNames());
		if (listedDocumentNames != null) {
			names.addAll(listedDocumentNames);
		}
		return names.isEmpty() ? 0 : ITokensCountable.tokensEstimator.estimate(String.join("; ", names));
	}

	/**
	 * Where a note naming the documents an answer rested on starts: the history gave the
	 * model such notes after the earlier answers, and models copied them into their own.
	 */
	public static final String DOCUMENTS_NOTE_START = "[Documents this answer rested on";
	/** A note: its line, up to its closing bracket or the line end. */
	private static final java.util.regex.Pattern DOCUMENTS_NOTE = java.util.regex.Pattern
			.compile("[ \\t]*(\\r?\\n)*[ \\t]*" + java.util.regex.Pattern.quote(DOCUMENTS_NOTE_START)
					+ "[^\\]\\r\\n]*\\]?");

	/**
	 * The text without the notes naming the documents an answer rested on: an answer
	 * holding one copied it, and neither the user nor the model is shown it again.
	 */
	public static String withoutDocumentsNotes(String text) {
		if (text == null || !text.contains(DOCUMENTS_NOTE_START)) {
			return text;
		}
		return DOCUMENTS_NOTE.matcher(text).replaceAll("");
	}

	@Override
	public int getTokensSize() {

		return (userTokenSize != null ? userTokenSize : 0) + (assistantTokenSize != null ? assistantTokenSize : 0);
	}

	public Object clone() {
		try {
			return super.clone();
		} catch (CloneNotSupportedException e) {
			throw new RuntimeException("Exception cloning", e);
		}
	}
}
