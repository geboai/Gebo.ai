/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.hub.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ai.gebo.llms.jinfer.model.JinferModelKind;
import lombok.Data;

/**
 * The state of one background download on this node: the model and its companions, when it
 * started and ended, the bytes the hub announced for its files (null when it states none) and the
 * error that ended it. jinfer writes a download as a sparse staged file, so the bytes already
 * received cannot be read from the disk: the state, the expected size and the elapsed time are
 * what is known while it runs.
 */
@Data
public class JinferDownloadStatus {
	public static enum State {
		RUNNING, COMPLETED, FAILED
	}

	/** the kind whose folder of the models area the files are downloaded into */
	private JinferModelKind kind = null;
	/**
	 * The kind whose folder holds the files once downloaded: the kind asked for, unless the header
	 * of the model proves it is another kind, and the files were moved to the folder of that one.
	 */
	private volatile JinferModelKind storedKind = null;
	private String ref = null;
	private Map<String, String> companions = new HashMap<>();
	private volatile State state = null;
	private Date startedAt = null;
	private volatile Date endedAt = null;
	private volatile Long expectedBytes = null;
	private List<String> files = new ArrayList<>();
	private volatile String error = null;
	/** the node that runs the download, as its host name */
	private String node = null;
}
