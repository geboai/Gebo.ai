/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Data;

/**
 * Settings of the models Gebo.ai runs itself through jinfer ({@code ai.gebo.jinfer}).
 *
 * <p>{@code parallelism} is how many requests one model serves at the same time on this node, 5
 * when not set. A jinfer chat, embedding, ranking or decision pipeline runs one request at a time,
 * so those models build up to {@code parallelism} pipelines over the same loaded weights - a new
 * one only when every one already built is busy - and further requests wait for a free one. Each
 * pipeline has its own context: a chat pipeline holds a KV cache sized by the configuration's
 * context capacity. Speech and transcription models serve concurrent requests in one instance and
 * take up to {@code parallelism} of them at once. One request already uses every core through
 * jinfer's worker pool: more pipelines let several users interleave, not compute faster.
 *
 * <p>The downloaded model files are always kept in {@code GEBO_WORK_DIRECTORY/jinfer/models}, an
 * area the architecture keeps persistent, one folder per kind of model ({@code chat-models},
 * {@code embedding-models}, {@code ranker-models}, {@code decision-models},
 * {@code text-to-speech-models}, {@code transcript-models}): the folder is not a setting.
 *
 * <p>{@code offline} serves only the files already in the models area and never downloads.
 */
@Configuration
@ConfigurationProperties(prefix = "ai.gebo.jinfer")
@Data
public class JinferProperties {
	private boolean offline = false;
	private int parallelism = 5;
}
