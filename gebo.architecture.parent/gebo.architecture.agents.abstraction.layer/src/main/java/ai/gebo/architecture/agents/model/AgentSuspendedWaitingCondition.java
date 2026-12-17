package ai.gebo.architecture.agents.model;

import java.util.UUID;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * What an agent waits for when it asks to suspend the run: the value it needs
 * ({@code T}), stated for whoever resolves it and explained as the model put
 * it, and what the model chose when it decided to suspend ({@code O}), the
 * options it put to whoever resolves the condition. A mandatory condition holds
 * the conversation until it is resolved: nothing else happens there, and it is
 * shown again whenever the conversation is opened; one that is not leaves the
 * conversation free to go on, the run being dropped when it does. The condition
 * is matched to the one saved in the block of the suspended run by its id, so a
 * resolved one built from a loaded block carries the saved id.
 *
 * @param <T> the type of the value waited for
 * @param <O> the type of the options the model chose for the suspension
 */
@Data
@NoArgsConstructor
public class AgentSuspendedWaitingCondition<T, O> {
	private String suspendedConditionId = UUID.randomUUID().toString();
	private Class<T> type;
	private String waitingConditionStatement;
	private String waitedConditionInstanceLLMExplanation;
	private T instanceValue = null;
	/**
	 * Whether the conversation waits for this before anything else can happen in
	 * it, or may go on without it. Required: an agent that asks says which.
	 */
	private boolean mandatory = true;
	/** The type of what the model chose for the suspension; null when it chose nothing. */
	private Class<O> optionsType = null;
	/** What the model chose when it decided to suspend: the options it put to whoever resolves the condition. */
	private O llmChosenOptions = null;
	/**
	 * What the agent wrote to itself when it stopped: given back to it with the
	 * resolved condition, never shown to whoever resolves it. Null when it wrote nothing.
	 */
	private String notesForLater = null;
	/**
	 * Who or what solved it, when the respawn was told: null when it was not, or
	 * while it waits. The agent is told it, unless it is the conversation's own user.
	 */
	private ConditionSource solvedBy = null;
	/**
	 * The type of the condition: the id of the translator that shows it to the
	 * client and reads the answers to it. Kept when the run is suspended, so that an
	 * answer is read by the translator the question was shown with; null until then,
	 * and in the blocks kept before it was, which find their translator by kind.
	 */
	private String conditionType = null;
	/**
	 * When the condition stops waiting, and whether the run goes on then: set by the
	 * code of the tool that asked, never by the model; null leaves it to the agent's
	 * configuration and the platform's default (see
	 * {@code IWaitingConditionExpiryPolicy}).
	 */
	private ConditionExpiry expiry = null;
	/**
	 * Why it was resolved with no value, once it was: null while it waits, and for a
	 * value that came.
	 */
	private UnansweredBecause unansweredBecause = null;
	/**
	 * How it ended, as the agents are told it: what the translator of its type makes
	 * of the value when it is resolved, kept so that every later turn reads the same;
	 * null for the platform's own words.
	 */
	private String resolutionText = null;
	/**
	 * Whether this is a human in the loop request handled as a process: shown to its
	 * owner outside the conversation, in the agents processes area, where it may be
	 * answered when the conversation is not open; false for a clarification the
	 * conversation alone answers. Set by the code of the tool that asked, never by
	 * the model: the platform's clarification tools leave it false.
	 */
	private boolean humanInTheLoopProcessTreatment = false;
	/**
	 * Who or what the condition is waited from (see {@link ConditionTarget}): set
	 * by the tool or the system that makes it, for an advanced process, never by
	 * the model; null, as the standard tools leave it, for the usual answerers.
	 */
	private ConditionTarget target = null;

	/** A condition on a value, with nothing chosen by the model. */
	public AgentSuspendedWaitingCondition(Class<T> type, String waitingConditionStatement,
			String waitedConditionInstanceLLMExplanation, T instanceValue, boolean mandatory) {
		this(type, waitingConditionStatement, waitedConditionInstanceLLMExplanation, instanceValue, mandatory, null,
				null);
	}

	/** A condition on a value, with what the model chose for the suspension. */
	public AgentSuspendedWaitingCondition(Class<T> type, String waitingConditionStatement,
			String waitedConditionInstanceLLMExplanation, T instanceValue, boolean mandatory, Class<O> optionsType,
			O llmChosenOptions) {
		this.type = type;
		this.waitingConditionStatement = waitingConditionStatement;
		this.waitedConditionInstanceLLMExplanation = waitedConditionInstanceLLMExplanation;
		this.instanceValue = instanceValue;
		this.mandatory = mandatory;
		this.optionsType = optionsType;
		this.llmChosenOptions = llmChosenOptions;
	}
}
