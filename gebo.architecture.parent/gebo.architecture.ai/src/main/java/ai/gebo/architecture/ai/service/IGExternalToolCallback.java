package ai.gebo.architecture.ai.service;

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
}
