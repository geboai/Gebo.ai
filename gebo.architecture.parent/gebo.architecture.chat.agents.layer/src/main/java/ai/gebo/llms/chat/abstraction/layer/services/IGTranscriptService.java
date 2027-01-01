/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.chat.abstraction.layer.services;

import java.io.IOException;
import java.io.InputStream;

import ai.gebo.llms.abstraction.layer.services.LLMConfigException;

/**
 * Gebo.ai comment agent
 * 
 * Interface defining the contract for a transcript service. The service
 * transcribes audio to text using the model listening to the spoken questions
 * ({@link VoiceModels}): the default transcript model, or a chat model that
 * passed its hearing test.
 */
public interface IGTranscriptService {

	/**
	 * Checks whether a model listens to the recordings.
	 * 
	 * @return true if one does, false otherwise.
	 */
	public boolean isEnabled();

	/**
	 * Transcribes the audio from the given input stream to text using the model
	 * listening to the recordings.
	 *
	 * @param is the input stream containing the audio to transcribe, in the format
	 *           the capabilities of a chat ask for; WAV is taken by every model
	 * @return a String containing the transcribed text
	 * @throws LLMConfigException if there is an issue with the model configuration
	 * @throws IOException         if there is an issue reading the input stream
	 */
	public String transcript(InputStream is) throws LLMConfigException, IOException;
}
