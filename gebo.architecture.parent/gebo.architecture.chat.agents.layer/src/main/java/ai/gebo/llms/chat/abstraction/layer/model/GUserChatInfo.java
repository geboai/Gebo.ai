package ai.gebo.llms.chat.abstraction.layer.model;

import java.util.Date;

/**
 * Interface for representing user chat information. 
 * Provides getter methods to access chat-related data.
 */
public interface GUserChatInfo {

	/**
	 * Gets the code of the chat.
	 *
	 * @return a String representing the chat code.
	 */
	String getCode();

	/**
	 * Gets the username associated with the chat.
	 *
	 * @return a String representing the username.
	 */
	String getUsername();

	/**
	 * Gets the description of the chat.
	 *
	 * @return a String providing the chat description.
	 */
	String getDescription();

	/**
	 * Gets the creation date and time of the chat.
	 *
	 * @return a Date object representing when the chat was created.
	 */
	Date getChatCreationDateTime();

	/**
	 * Gets the external context code this chat is bound to (e.g. the office
	 * document the chat assists), or {@code null} when the chat is not bound to
	 * any external context.
	 *
	 * @return a String representing the external context code, or {@code null}.
	 */
	public String getContextCode();

	/**
	 * Gets the profile code of the chat.
	 *
	 * @return a String representing the profile code.
	 */
	public String getChatProfileCode();

	/**
	 * Checks if the chat has a RAG (red-amber-green) status.
	 *
	 * @return a Boolean indicating if the chat has RAG status.
	 */
	public Boolean getRagChat();

	/**
	 * Gets the chat model code.
	 *
	 * @return a String representing the model code of the chat.
	 */
	public String getChatModelCode();

	/**
	 * Gets the chat pipeline code this session runs through, or {@code null} for the
	 * default pipeline. For example {@code "open-chat"} for a session that must reopen
	 * through the open-chat pipeline (no internal-KB RAG, external search + files).
	 *
	 * @return a String representing the pipeline code, or {@code null}.
	 */
	public String getPipelineCode();

	/** When the chat was created. */
	public Date getDateCreated();

	/** The last time the chat was used (null in the chats saved before it was kept). */
	public Date getLastInteractionDateTime();
}