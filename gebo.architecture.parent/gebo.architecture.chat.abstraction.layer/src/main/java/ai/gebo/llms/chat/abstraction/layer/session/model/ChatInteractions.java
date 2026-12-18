package ai.gebo.llms.chat.abstraction.layer.session.model;

import java.util.Date;

import ai.gebo.architecture.ai.model.ITokensCountable;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboChatRequest;
import ai.gebo.llms.chat.abstraction.layer.llmexchange.model.GeboTemplatedChatResponse;
import lombok.Data;

/**
 * class to represent individual interactions within a chat session. Captures
 * both the request and response aspects of a chat interaction.
 */
@Data
public class ChatInteractions implements ITokensCountable {
	private GeboChatRequest request = null; // Stores the chat request
	private Integer requestNTokens = null; // Number of tokens in the request
	private GeboTemplatedChatResponse response = null; // Stores the chat response
	private Integer responseNTokens = null; // Number of tokens in the response
	/** When the request was asked; null in the interactions saved before it was kept. */
	private Date requestDateTime = null;
	/** When the answer was saved; null in the interactions saved before it was kept. */
	private Date responseDateTime = null;

	

	@Override
	public int getTokensSize() {

		return (requestNTokens != null ? requestNTokens.intValue() : 0)
				+ (responseNTokens != null ? responseNTokens.intValue() : 0);
	}

}