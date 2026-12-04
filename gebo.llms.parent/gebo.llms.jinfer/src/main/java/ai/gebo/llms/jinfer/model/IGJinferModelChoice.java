/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.jinfer.model;

import java.util.Map;

/**
 * What a jinfer model choice tells beside its code (the model reference): whether its file is
 * already in the local models folder, how large it is when known, the companions it is loaded
 * with, and whether it comes from the catalog Gebo ships or from the local folder.
 */
public interface IGJinferModelChoice {
	public String getCode();

	public Boolean getCached();

	public void setCached(Boolean cached);

	public Long getSizeBytes();

	public void setSizeBytes(Long sizeBytes);

	public Map<String, String> getCompanions();

	public void setCompanions(Map<String, String> companions);

	public Boolean getInCatalog();

	public void setInCatalog(Boolean inCatalog);
}
