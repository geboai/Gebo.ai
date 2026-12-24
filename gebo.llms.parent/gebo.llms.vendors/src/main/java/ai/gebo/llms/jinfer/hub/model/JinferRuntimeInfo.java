/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import lombok.Data;

/**
 * Whether this node can run jinfer models, for the editors to tell before an admin downloads
 * gigabytes: the Java version, whether the incubating Vector API module was added to the JVM
 * ({@code --add-modules=jdk.incubator.vector}), the models area (one folder per kind under it), whether the node runs
 * offline, and the processors available.
 */
@Data
public class JinferRuntimeInfo {
	private String javaVersion = null;
	private boolean javaVersionSupported = false;
	private boolean vectorModulePresent = false;
	private boolean ready = false;
	/** the models area of this node: GEBO_WORK_DIRECTORY/jinfer/models */
	private String modelsDirectory = null;
	private boolean offline = false;
	private int availableProcessors = 0;
	private long maxHeapBytes = 0;
	private String node = null;
}
