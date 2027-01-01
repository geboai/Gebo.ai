/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.llms.abstraction.layer.services;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

import ai.gebo.llms.abstraction.layer.model.GBaseTranscriptModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck.Outcome;
import ai.gebo.llms.abstraction.layer.model.GTranscriptModelType;

/**
 * Gebo.ai comment agent
 * 
 * Interface representing a configurable transcript model.
 * This interface extends the IGConfigurableModel with specific configuration
 * for transcript models.
 *
 * @param <ModelConfig> The type of the configuration class extending 
 *                      GBaseTranscriptModelConfig used for model configuration.
 */
public interface IGConfigurableTranscriptModel<ModelConfig extends GBaseTranscriptModelConfig>
        extends IGConfigurableModel<ModelConfig, GTranscriptModelType> {
    
    /**
     * Processes an audio resource to generate a transcription.
     *
     * @param audioResource The InputStream of the audio resource to be transcribed.
     * @return The transcription result as a String.
     * @throws LLMConfigException If an error occurs due to misconfiguration.
     * @throws IOException 
     */
    public String call(InputStream audioResource) throws LLMConfigException, IOException;

    /**
     * The format this model needs its recordings in, {@code audio/wav} (one channel,
     * 16 kHz, 16 bit), for who records to convert them; null when it takes them as
     * browsers make them.
     */
    public default String getRecordingMimeType() {
        return null;
    }

    /** Has the model write down a short recording, in the format it gets from the browsers. */
    @Override
    public default GModelVoiceCheck checkVoice() {
        final String word = GModelVoiceTests.anyWord();
        try {
            final String text = call(new ByteArrayInputStream(
                    GModelVoiceTests.recording(word, GModelVoiceTests.WAV.equals(getRecordingMimeType()))));
            return GModelVoiceTests.result(getConfig(),
                    GModelVoiceTests.heard(text, word) ? Outcome.PASSED : Outcome.FAILED, text, null);
        } catch (LLMConfigException | IOException | RuntimeException e) {
            return GModelVoiceTests.result(getConfig(),
                    GModelVoiceTests.unanswered(e) ? Outcome.NOT_CHECKED : Outcome.FAILED, null,
                    GAbstractConfigurableChatModel.innermostMessage(e));
        }
    }

    /**
     * A model whose provider refuses the recording is not set; one that misheard it, or
     * whose provider did not get to answer, is, with what happened in its configuration.
     */
    @Override
    public default void testCall() throws LLMConfigException {
        final GModelVoiceCheck check = checkVoice();
        getConfig().setVoiceCheck(check);
        if (check.getOutcome() == Outcome.FAILED && check.getReason() != null) {
            throw new LLMConfigException("The transcription model " + safeGetModelCode() + " (" + getCode()
                    + ") refused a test recording: " + check.getReason());
        }
    }
}