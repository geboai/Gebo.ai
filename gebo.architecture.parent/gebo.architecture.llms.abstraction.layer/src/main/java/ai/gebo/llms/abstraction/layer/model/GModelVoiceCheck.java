/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.model;

import java.util.Date;

import lombok.Data;

/**
 * What a model did when Gebo.ai tried its voice: a chat or a transcription model given a
 * short recording, a text to speech model asked to read a sentence. Kept with the
 * model's configuration, for the model and the address it was tried with.
 */
@Data
public class GModelVoiceCheck {
	public enum Outcome {
		/** It heard the word of the recording, or it spoke. */
		PASSED,
		/** It did not hear the word, refused the recording or did not speak. */
		FAILED,
		/** The provider did not answer in time or was busy: nothing is known. */
		NOT_CHECKED,
		/** The connection to the provider carries no recording to this model. */
		NOT_CARRIED
	}

	private Outcome outcome = null;
	private Date checkedAt = null;
	/** The model tried. */
	private String modelCode = null;
	/** The address it was tried at, null for the provider's own. */
	private String baseUrl = null;
	/** What the model answered to the recording, when it answered. */
	private String answer = null;
	/** What went wrong, in the provider's own words. */
	private String reason = null;
}
