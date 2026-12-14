package ai.gebo.architecture.ai.service;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

/**
 * A tool that calls an outside system - a remote MCP server, a web service - and needs
 * nothing of the run it is called in: a call of it can be made later, when the run is
 * over, as an action request is.
 */
public interface IGExternalToolCallback extends ToolCallback {
	/** How a result says that the call did not succeed: the model reads it, and goes on. */
	String FAILURE = "ERROR: ";

	public static boolean isExternalTool(ToolCallback tool) {
		return tool instanceof IGExternalToolCallback;
	}

	/** Whether the result of a tool that calls outside says that the call did not succeed. */
	static boolean isFailure(String result) {
		return result != null && result.startsWith(FAILURE);
	}

	/** Why a call was not made: the person asked to allow it refused it. */
	String REFUSED_BY_A_PERSON = "refused by a person";
	/** Why a call was not made: it needs a person's consent where nobody can be asked. */
	String NOBODY_ASKED = "nobody could be asked to allow it";
	/** Why a call was not made: it needed a person's consent nobody gave in time. */
	String NOT_ANSWERED = "not answered by the person asked to allow it";

	/**
	 * Told that a call of this tool was not made: it needs a person's consent, and a
	 * person refused it or nobody could be asked. A tool that writes its calls in the
	 * security log writes this one too; by default nothing happens.
	 *
	 * @param toolInput   the arguments of the call that was not made
	 * @param toolContext the context of the call, may be null
	 * @param reason      why it was not made
	 */
	default void refused(String toolInput, ToolContext toolContext, String reason) {
	}
}
