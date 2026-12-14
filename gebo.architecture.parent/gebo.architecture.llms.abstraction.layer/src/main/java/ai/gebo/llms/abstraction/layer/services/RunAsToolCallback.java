package ai.gebo.llms.abstraction.layer.services;

import java.util.List;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.execution.ToolExecutionException;
import org.springframework.ai.tool.metadata.ToolMetadata;

import ai.gebo.architecture.ai.model.ITokensCountable;
import ai.gebo.architecture.ai.model.ToolCallAttribute;
import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.architecture.ai.service.ToolsTokenBudget;
import ai.gebo.security.services.ReactiveIdentityUtil;

/**
 * A tool run as the identity of the model call. What it says of the confirmation of its
 * calls is what the tool it runs says.
 */
public class RunAsToolCallback implements IGConfirmableToolCallback {
	private static final Logger LOGGER = LoggerFactory.getLogger(RunAsToolCallback.class);
	/** Between a tool's result and the text closing it. */
	static final String TOOLS_RESULTS_CLOSING_SEPARATOR = "\n\n---\n";

	private final ToolCallback delegate;
	private final ReactiveIdentityUtil runAs;
	private final ToolCallsListener toolCallListener;
	/**
	 * The text closing every result of this tool, rendered from the prompt of the model
	 * call (see {@code GPromptTemplateConfig#getToolsResultsPromptTemplate()}); null
	 * when the prompt has none.
	 */
	private final String toolsResultsClosing;

	public RunAsToolCallback(ToolCallback delegate, ReactiveIdentityUtil runAs, ToolCallsListener toolCallListener) {
		this(delegate, runAs, toolCallListener, null);
	}

	public RunAsToolCallback(ToolCallback delegate, ReactiveIdentityUtil runAs, ToolCallsListener toolCallListener,
			String toolsResultsClosing) {
		this.delegate = delegate;
		this.runAs = runAs;
		this.toolCallListener = toolCallListener;
		this.toolsResultsClosing = toolsResultsClosing != null && !toolsResultsClosing.isBlank()
				? toolsResultsClosing.strip()
				: null;
	}

	@Override
	public ToolDefinition getToolDefinition() {
		return delegate.getToolDefinition();
	}

	@Override
	public ToolMetadata getToolMetadata() {
		return delegate.getToolMetadata();
	}

	@Override
	public String call(String toolInput) {
		return runAs.doRunAsWithReturn(() -> {
			String result = called(() -> delegate.call(toolInput));
			if (toolCallListener != null) {
				String name = delegate.getToolDefinition().name();
				String description = delegate.getToolDefinition().description();
				toolCallListener.addCall(name, description, toolInput, result);
			}
			return closed(result, null);
		});
	}

	@Override
	public ToolCallConfirmation getConfirmation() {
		return IGConfirmableToolCallback.confirmationOf(delegate);
	}

	/** Whether the tool calls an outside system and needs nothing of the run (see {@link IGExternalToolCallback}). */
	public boolean isExternalTool() {
		return IGExternalToolCallback.isExternalTool(delegate);
	}

	/**
	 * Tells the tool, when it calls an outside system, that a call was not made (see
	 * {@link IGExternalToolCallback#refused(String, ToolContext, String)}), as the user
	 * of the run: who the security log names.
	 */
	public void refused(String toolInput, ToolContext toolContext, String reason) {
		if (delegate instanceof IGExternalToolCallback external) {
			runAs.doRunAsWithReturn(() -> {
				external.refused(toolInput, toolContext, reason);
				return null;
			});
		}
	}

	@Override
	public List<ToolCallAttribute> attributesOf(String toolInput) {
		return delegate instanceof IGConfirmableToolCallback confirmable ? confirmable.attributesOf(toolInput) : null;
	}

	@Override
	public String callConfirmed(String toolInput, ToolContext toolContext) {
		return delegate instanceof IGConfirmableToolCallback confirmable
				? call(toolInput, toolContext, () -> confirmable.callConfirmed(toolInput, toolContext))
				: call(toolInput, toolContext);
	}

	@Override
	public String call(String toolInput, ToolContext toolContext) {
		return call(toolInput, toolContext, () -> delegate.call(toolInput, toolContext));
	}

	private String call(String toolInput, ToolContext toolContext, Supplier<String> call) {
		return runAs.doRunAsWithReturn(() -> {
			String result = called(call);
			// the result piles up in the model call: it takes the room left to the tools,
			// cut to it when larger (see ToolsTokenBudget)
			final ToolsTokenBudget budget = ToolsTokenBudget.from(toolContext);
			if (budget != null) {
				result = budget.admit(delegate.getToolDefinition().name(), toolInput, result);
			}
			// the listener records the tool's own result, without the prompt's closing
			if (toolCallListener != null) {
				String name = delegate.getToolDefinition().name();
				String description = delegate.getToolDefinition().description();
				toolCallListener.addCall(name, description, toolInput, result);
			}
			return closed(result, budget);
		});
	}

	/**
	 * The tool's result, or its failure as an error of the tool. Spring AI's tool calling
	 * hands only a {@link ToolExecutionException} back to the model as the call's result,
	 * and the callbacks raise one for what fails inside the tool. What fails around it -
	 * above all its arguments not read into the tool's parameters: a value that is not
	 * one of an enum's, a field of the wrong type - came out as any other exception and
	 * ended the model call, with it the agent's turn. As an error of the tool the model
	 * reads what went wrong, the field and the values it takes, and calls it again.
	 * <p>
	 * A {@link LinkageError} - a native library or a class the tool needs missing, a
	 * class it uses failing to initialize - says this tool cannot run here, not that the
	 * JVM is in trouble, yet Reactor takes it as fatal and ends the whole run without an
	 * answer: it is an error of the tool as well, so the agent answers with the others.
	 * Out of memory, a stack overflow and the other {@link VirtualMachineError}s go on.
	 */
	private String called(Supplier<String> call) {
		try {
			return call.get();
		} catch (ToolExecutionException ofTheTool) {
			throw ofTheTool;
		} catch (RuntimeException aroundTheTool) {
			throw asToolError(aroundTheTool);
		} catch (LinkageError cannotRunHere) {
			throw asToolError(cannotRunHere);
		}
	}

	private ToolExecutionException asToolError(Throwable failure) {
		final String name = delegate.getToolDefinition().name();
		Throwable root = failure;
		while (root.getCause() != null && root.getCause() != root) {
			root = root.getCause();
		}
		final String reason = root.getMessage() != null && !root.getMessage().isBlank() ? root.getMessage()
				: root.getClass().getSimpleName();
		if (failure instanceof LinkageError) {
			LOGGER.error("Tool:" + name + " cannot run in this environment, the error goes back to the model: "
					+ reason, failure);
		} else {
			LOGGER.warn("Tool:" + name + " could not be called, the error goes back to the model: " + reason, failure);
		}
		return new ToolExecutionException(delegate.getToolDefinition(),
				new IllegalArgumentException("The call of the tool " + name + " failed: " + reason, failure));
	}

	/**
	 * The result followed by the prompt's closing, when it has one: in the model call
	 * the tools' results come after the user message, the closing is the last text the
	 * model reads of them. It is never cut (it is short and it is what must hold) and
	 * it is taken out of the room left to the tools.
	 */
	private String closed(String result, ToolsTokenBudget budget) {
		if (toolsResultsClosing == null) {
			return result;
		}
		if (budget != null) {
			budget.consume(ITokensCountable.stringsTokensSize(toolsResultsClosing));
		}
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Tool:" + delegate.getToolDefinition().name() + " result closed with the prompt's tools results"
					+ " text (" + toolsResultsClosing.length() + " character(s))");
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<TOOLS_RESULTS_CLOSING tool=" + delegate.getToolDefinition().name() + ">");
			LOGGER.trace(toolsResultsClosing);
			LOGGER.trace("</TOOLS_RESULTS_CLOSING>");
		}
		return (result != null ? result : "") + TOOLS_RESULTS_CLOSING_SEPARATOR + toolsResultsClosing;
	}
}
