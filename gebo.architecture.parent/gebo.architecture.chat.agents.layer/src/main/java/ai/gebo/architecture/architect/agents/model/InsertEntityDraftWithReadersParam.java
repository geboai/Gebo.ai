/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * What the model gives the tool asking the user to insert an entity that has an
 * access list: beside what {@link InsertEntityDraftParam} carries, who may read the
 * new entity, by the codes and the usernames the model read in the configuration. The
 * form opens with that list, which stays the user's to check and change.
 *
 * @param <T> the class of the entity, which gives the model the fields it may draft
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@JsonClassDescription("What the user is asked to insert, as you propose it, who may read it, and the texts shown to them")
public class InsertEntityDraftWithReadersParam<T> extends InsertEntityDraftParam<T> {
	@JsonProperty(required = false)
	@JsonPropertyDescription("The codes of the users groups the new entry is given to in reading, each copied exactly as you"
			+ " read it in the configuration or were told it, never made up: the form opens with them in its access list")
	private List<String> readerGroupCodes = null;
	@JsonProperty(required = false)
	@JsonPropertyDescription("The usernames of the users the new entry is given to in reading, each copied exactly as you"
			+ " read it in the configuration or were told it, never made up: the form opens with them in its access list")
	private List<String> readerUsernames = null;
	@JsonProperty(required = false)
	@JsonPropertyDescription("true to give the new entry in reading to every user. Leave it out when the entry is for"
			+ " the groups or the users you name")
	private Boolean readableByEveryone = null;
}
