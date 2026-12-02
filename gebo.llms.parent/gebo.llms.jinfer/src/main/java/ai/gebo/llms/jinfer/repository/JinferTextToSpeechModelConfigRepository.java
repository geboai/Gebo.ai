/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.jinfer.repository;

import ai.gebo.architecture.persistence.IGBaseMongoDBRepository;
import ai.gebo.llms.jinfer.model.GJinferTextToSpeechModelConfig;

/** The persisted configurations of the TextToSpeech models Gebo.ai runs itself through jinfer. */
public interface JinferTextToSpeechModelConfigRepository extends IGBaseMongoDBRepository<GJinferTextToSpeechModelConfig> {
	@Override
	default Class<GJinferTextToSpeechModelConfig> getManagedType() {
		return GJinferTextToSpeechModelConfig.class;
	}
}
