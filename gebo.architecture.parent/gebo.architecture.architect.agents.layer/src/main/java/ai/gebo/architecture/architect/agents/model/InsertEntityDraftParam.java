/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.model;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * What the model gives the tool asking the user to insert an entity: the entity as
 * it proposes it, beside what {@link InsertEntityParam} carries.
 *
 * @param <T> the class of the entity, which gives the model the fields it may draft
 */
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@JsonClassDescription("What the user is asked to insert, as you propose it, and the texts shown to them")
public class InsertEntityDraftParam<T> extends InsertEntityParam {
	@JsonProperty(required = false)
	@JsonPropertyDescription("The entry as you propose it: the form opens already filled with it. Give only the fields you have a value for;"
			+ " the code of another entry is copied exactly as you read it, never made up")
	private T draft = null;
}
