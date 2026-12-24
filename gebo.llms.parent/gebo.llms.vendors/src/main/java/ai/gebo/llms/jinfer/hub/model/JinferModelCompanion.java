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
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A companion file a downloaded model loads with, as jinfer declares it for the model's
 * architecture: its capability ("media", "speculation", "lexicon", "voice"), the file used, the
 * files of the model's repository folder that can serve it (several for a capability the
 * configuration chooses, such as a voice), whether the file is in the models folder, and whether
 * the configuration names it itself (the catalog's or a chosen voice) rather than leaving it to
 * the files found next to the model.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class JinferModelCompanion {
	private String capability = null;
	private String ref = null;
	private List<String> candidates = new ArrayList<>();
	private Boolean choosable = null;
	private Boolean downloaded = null;
	private Boolean declared = null;
}
