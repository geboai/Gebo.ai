/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.architecture.ai.model;

import org.springframework.ai.tool.ToolCallback;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;

import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;

/**
 * Represents a reference to a tool, including its name, description, and a user UI function description.
 * 
 * Gebo.ai comment agent
 */
public class ToolReference {
    
    // Name of the tool
    private String name = null, 
    // Description of the tool
    description = null, 
    // User interface function description of the tool
    userUIfunctionDescription = null,
    // Input schema of the tool
    inputSchema = null;

    // Whether the tool's result ends the model call it is part of: what runs the
    // tool reads it, nothing outside the application does
    @JsonIgnore
    private boolean returnDirect = false;

    // Whether a person allows each call, as who registered the tool said
    private ToolCallConfirmation confirmation = ToolCallConfirmation.NOT_NEEDED;

    // Whether the tool is left out of the tools an agent in automounting mode
    // mounts: such an agent then reaches it only by naming its source
    private boolean automountingSkipped = false;

    /**
     * Default constructor for ToolReference.
     */
    public ToolReference() {

    }

    /**
     * Constructs a ToolReference object using a ToolCallback.
     * 
     * @param wraps A ToolCallback object that provides tool definition details.
     */
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public ToolReference(ToolCallback wraps) {
        // Initialize name and description using the tool definition provided by the ToolCallback
        this.name = wraps.getToolDefinition().name();
        this.description = wraps.getToolDefinition().description();
        this.inputSchema = wraps.getToolDefinition().inputSchema();
        this.returnDirect = wraps.getToolMetadata() != null && wraps.getToolMetadata().returnDirect();
        this.confirmation = IGConfirmableToolCallback.confirmationOf(wraps);
    }

    /**
     * Returns whether a person allows each call of the tool, as who registered it
     * said, and what happens meanwhile: who chooses the tool is told.
     * 
     * @return the confirmation, never null.
     */
    public ToolCallConfirmation getConfirmation() {
        return confirmation;
    }

    /**
     * Sets whether a person allows each call of the tool.
     * 
     * @param confirmation The confirmation to set; null for none needed.
     */
    public void setConfirmation(ToolCallConfirmation confirmation) {
        this.confirmation = confirmation != null ? confirmation : ToolCallConfirmation.NOT_NEEDED;
    }

    /**
     * Returns whether the tool is left out of automatic mounting: an agent in
     * automounting mode ({@code GAgentConfig.subscribeAllTools}), which mounts every
     * registered tool, does not mount it. Such an agent reaches it only by naming its
     * source ({@code GAgentConfig.additionalToolSources}); an agent selecting its
     * tools by name mounts it as any other. Declared by the tool source in
     * {@link ai.gebo.architecture.ai.service.IGToolCallbackSource#getFullToolReferences()}.
     * 
     * @return true when automounting agents do not mount the tool; false by default.
     */
    public boolean isAutomountingSkipped() {
        return automountingSkipped;
    }

    /**
     * Sets whether the tool is left out of automatic mounting.
     * 
     * @param automountingSkipped true when automounting agents must not mount the tool.
     */
    public void setAutomountingSkipped(boolean automountingSkipped) {
        this.automountingSkipped = automountingSkipped;
    }

    /**
     * Returns the name of the tool.
     * 
     * @return the name of the tool.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the tool.
     * 
     * @param name The name to set for the tool.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the description of the tool.
     * 
     * @return the description of the tool.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description of the tool.
     * 
     * @param description The description to set for the tool.
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Returns the user interface function description of the tool.
     * 
     * @return the user UI function description of the tool.
     */
    public String getUserUIfunctionDescription() {
        return userUIfunctionDescription;
    }

    /**
     * Sets the user interface function description of the tool.
     * 
     * @param userUIfunctionDescription The UI function description to set for the tool.
     */
    public void setUserUIfunctionDescription(String userUIfunctionDescription) {
        this.userUIfunctionDescription = userUIfunctionDescription;
    }

    /**
     * Returns the input schema of the tool.
     * 
     * @return the input schema of the tool.
     */
    public String getInputSchema() {
        return inputSchema;
    }

    /**
     * Sets the input schema of the tool.
     * 
     * @param inputSchema The input schema to set for the tool.
     */
    public void setInputSchema(String inputSchema) {
        this.inputSchema = inputSchema;
    }

    /**
     * Returns whether the tool's result ends the model call it is part of.
     *
     * @return true when the model is not called again after the tool.
     */
    @JsonIgnore
    public boolean isReturnDirect() {
        return returnDirect;
    }

    /**
     * Sets whether the tool's result ends the model call it is part of.
     *
     * @param returnDirect true when the model is not called again after the tool.
     */
    @JsonIgnore
    public void setReturnDirect(boolean returnDirect) {
        this.returnDirect = returnDirect;
    }

}