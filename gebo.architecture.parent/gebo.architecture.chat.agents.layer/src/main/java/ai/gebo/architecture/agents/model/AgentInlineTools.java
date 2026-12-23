/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.agents.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.ToolCallback;

import ai.gebo.architecture.agents.model.AgentMountedTools.MountedTool;
import ai.gebo.architecture.ai.model.ToolDataFlowTarget;
import ai.gebo.architecture.ai.model.ToolsCategory;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;

/**
 * The tools an agent is given by the code that declares it: written where the agent
 * configuration is built ({@link GAgentConfig#setInlineTools(AgentInlineTools)}) and
 * mounted on that agent alone.
 *
 * <p>
 * They are tools as any other when they are called: they run as the user of the
 * request, their calls are recorded, their results take their part of the room of the
 * model call, they can be listed among the tools a person confirms
 * ({@link GAgentConfig#getToolsNeedingConfirmation()}) and they can say by themselves
 * what a tool says ({@code IGExternalToolCallback}, {@code IGConfirmableToolCallback}).
 * What sets them apart is where they are known: no tool source registers them, so the
 * catalogue of the tools does not list them and no tool chooser offers them, and no
 * other agent can mount them by name.
 * </p>
 *
 * <p>
 * The structure is volatile: it lives in the memory of the application that declares
 * the agent, it is never stored and never exchanged as JSON. A stored agent
 * configuration therefore has none, and so has the copy an administrator makes of a
 * declared agent. It cannot be changed once built, the same instance being shared by
 * every copy the configuration service gives of the declared agent.
 * </p>
 */
public final class AgentInlineTools {
	private static final Logger LOGGER = LoggerFactory.getLogger(AgentInlineTools.class);

	/** The id told as the source of these tools where an agent's mounted tools are reported. */
	public static final String SOURCE_ID = "agent-inline-tools";

	/** What that source is, for whoever reads the report. */
	public static final String SOURCE_DESCRIPTION = "Declared in the code that declares the agent";

	/** The category these tools are reported under: not one of the catalogue's. */
	public static final ToolsCategory CATEGORY = new ToolsCategory("AGENT_INLINE_TOOLS", "Tools declared in code",
			false);

	/**
	 * One tool declared in code.
	 *
	 * @param callback        the tool
	 * @param dataFlowTargets where it sends what the model gives it, or reads what it
	 *                        returns from, for the compliance data-flow register; empty
	 *                        for a tool reaching nothing outside the call
	 */
	public record InlineTool(ToolCallback callback, List<ToolDataFlowTarget> dataFlowTargets) {
		public String name() {
			return callback.getToolDefinition().name();
		}

		public String description() {
			return callback.getToolDefinition().description();
		}
	}

	/** By tool name, in the order they were declared. */
	private final Map<String, InlineTool> tools;

	private AgentInlineTools(Map<String, InlineTool> tools) {
		this.tools = Collections.unmodifiableMap(tools);
	}

	/** The given tools, none of them reaching anything the data-flow register reports. */
	public static AgentInlineTools of(ToolCallback... callbacks) {
		final Builder builder = builder();
		for (ToolCallback callback : callbacks != null ? callbacks : new ToolCallback[0]) {
			builder.add(callback);
		}
		return builder.build();
	}

	/** The given tools, none of them reaching anything the data-flow register reports. */
	public static AgentInlineTools of(Collection<? extends ToolCallback> callbacks) {
		final Builder builder = builder();
		for (ToolCallback callback : callbacks != null ? callbacks : List.<ToolCallback>of()) {
			builder.add(callback);
		}
		return builder.build();
	}

	public static Builder builder() {
		return new Builder();
	}

	/** Collects the tools of one agent; a name is declared once. */
	public static final class Builder {
		private final Map<String, InlineTool> tools = new LinkedHashMap<>();

		private Builder() {
		}

		/**
		 * Adds a tool.
		 *
		 * @param callback the tool, whatever builds it
		 * @param reaching where it sends or reads data, for the data-flow register
		 * @throws IllegalArgumentException when the tool has no name or the name is
		 *                                  declared already
		 */
		public Builder add(ToolCallback callback, ToolDataFlowTarget... reaching) {
			if (callback == null || callback.getToolDefinition() == null
					|| callback.getToolDefinition().name() == null
					|| callback.getToolDefinition().name().isBlank()) {
				throw new IllegalArgumentException("A tool declared in code needs a definition with a name");
			}
			final String name = callback.getToolDefinition().name();
			if (tools.containsKey(name)) {
				throw new IllegalArgumentException("The tool '" + name + "' is declared twice for the same agent");
			}
			final List<ToolDataFlowTarget> targets = new ArrayList<>();
			for (ToolDataFlowTarget target : reaching != null ? reaching : new ToolDataFlowTarget[0]) {
				if (target != null) {
					targets.add(target);
				}
			}
			tools.put(name, new InlineTool(callback, List.copyOf(targets)));
			if (LOGGER.isDebugEnabled()) {
				LOGGER.debug("Tool declared in code: " + name + " reaching " + targets.size()
						+ " data-flow target(s)");
			}
			if (LOGGER.isTraceEnabled()) {
				LOGGER.trace("Tool declared in code: " + name + " description: "
						+ callback.getToolDefinition().description() + " input schema: "
						+ callback.getToolDefinition().inputSchema());
			}
			return this;
		}

		/**
		 * Adds a tool made of a function, as {@link ToolCallbackDeclarationUtil} declares
		 * the ones of the tool sources.
		 *
		 * @param function      what the tool does
		 * @param name          the name the model calls it by
		 * @param description   what the model reads to decide when to call it
		 * @param parameterType the type the model fills in
		 * @param resultType    the type of what it returns
		 * @param reaching      where it sends or reads data, for the data-flow register
		 */
		public <P, R> Builder add(BiFunction<P, ToolContext, R> function, String name, String description,
				Class<P> parameterType, Class<R> resultType, ToolDataFlowTarget... reaching) {
			return add(ToolCallbackDeclarationUtil.declare(function, name, description, parameterType, resultType),
					reaching);
		}

		public AgentInlineTools build() {
			return new AgentInlineTools(new LinkedHashMap<>(tools));
		}
	}

	public boolean isEmpty() {
		return tools.isEmpty();
	}

	/** The tools, in the order they were declared. */
	public List<InlineTool> getTools() {
		return List.copyOf(tools.values());
	}

	/** The tools as the models mount them, in the order they were declared. */
	public List<ToolCallback> getToolCallbacks() {
		return tools.values().stream().map(InlineTool::callback).toList();
	}

	public List<String> getToolNames() {
		return List.copyOf(tools.keySet());
	}

	/** The tool of the name; null when it is not declared here. */
	public ToolCallback find(String name) {
		final InlineTool tool = name != null ? tools.get(name) : null;
		return tool != null ? tool.callback() : null;
	}

	/** Where the tool of the name sends or reads data; empty when it says nothing or is not declared here. */
	public List<ToolDataFlowTarget> dataFlowTargetsOf(String name) {
		final InlineTool tool = name != null ? tools.get(name) : null;
		return tool != null ? tool.dataFlowTargets() : List.of();
	}

	/** Whether the configuration declares tools in code. */
	public static boolean declaredBy(GAgentConfig config) {
		return config != null && config.getInlineTools() != null && !config.getInlineTools().isEmpty();
	}

	/** Whether a tool reported among the ones an agent mounts is one declared in code. */
	public static boolean isInline(MountedTool tool) {
		return tool != null && CATEGORY.getCode().equals(tool.getCategoryCode());
	}

	/** The names only: what the tools do is theirs to tell. */
	@Override
	public String toString() {
		return "AgentInlineTools" + tools.keySet();
	}
}
