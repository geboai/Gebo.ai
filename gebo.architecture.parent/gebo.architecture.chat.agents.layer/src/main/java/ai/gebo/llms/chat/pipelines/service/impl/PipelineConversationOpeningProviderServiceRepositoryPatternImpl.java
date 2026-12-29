/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.llms.chat.pipelines.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.patterns.GAbstractImplementationsRepositoryPattern;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderService;
import ai.gebo.llms.chat.pipelines.service.IPipelineConversationOpeningProviderServiceRepositoryPattern;

@Component
@Scope("singleton")
public class PipelineConversationOpeningProviderServiceRepositoryPatternImpl
		extends GAbstractImplementationsRepositoryPattern<IPipelineConversationOpeningProviderService>
		implements IPipelineConversationOpeningProviderServiceRepositoryPattern {

	public PipelineConversationOpeningProviderServiceRepositoryPatternImpl(
			@Autowired(required = false) List<IPipelineConversationOpeningProviderService> implementations) {
		super(implementations);
	}

	@Override
	public String getCodeValue(IPipelineConversationOpeningProviderService x) {
		return x.getPipelineId();
	}
}
