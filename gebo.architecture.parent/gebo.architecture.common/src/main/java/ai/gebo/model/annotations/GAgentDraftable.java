/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.model.annotations;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * Marks a field an agent may propose when it drafts an entry for a form the user
 * fills, as the request of the fast setup of a content system: its name, its address,
 * which variant of the product it is.
 * <p>
 * A type with fields so marked is drafted by them alone: its other fields, the
 * credentials first, are neither offered to the model nor taken from it, and a field
 * added later stays out until it is marked. A type with no field marked is drafted as
 * a whole.
 */
@Retention(RUNTIME)
@Target(FIELD)
public @interface GAgentDraftable {
	/** What the model is told of the field: what it holds and when to leave it out. */
	public String description() default "";
}
