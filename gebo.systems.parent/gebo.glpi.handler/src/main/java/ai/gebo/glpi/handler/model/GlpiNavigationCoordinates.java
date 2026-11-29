/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.glpi.handler.model;

import java.util.List;

import ai.gebo.model.virtualfs.GVirtualFilesystemRoot;
import ai.gebo.systems.abstraction.layer.model.AbstractNavigationCoordinates;

public class GlpiNavigationCoordinates extends AbstractNavigationCoordinates<GlpiPathComponent> {
	/** The prefix of the code of a root that is a GLPI entity */
	private static final String ENTITY_PREFIX = "ENTITY:";

	@Override
	public String toString() {
		return "{root=" + (getRoot() != null ? getRoot().getCode() : null) + ", steps=" + getBrowsingStepsCustom()
				+ "}";
	}

	/**
	 * The item these coordinates point at, as an administrator reads it in the
	 * publication log: "follow-up 7 of ticket #1042 of the GLPI entity Root entity &gt;
	 * Sales", "the tickets section of the GLPI entity Sales".
	 */
	public String describe() {
		final String where = "the GLPI entity " + entityName();
		final List<GlpiPathComponent> steps = getBrowsingStepsCustom();
		if (steps == null || steps.isEmpty()) {
			return where;
		}
		final GlpiPathComponent last = steps.get(steps.size() - 1);
		String what = describe(last);
		if (last.type != null && last.type != GlpiPathNodeType.TICKET) {
			for (int i = steps.size() - 2; i >= 0; i--) {
				final GlpiPathComponent step = steps.get(i);
				if (step.type == GlpiPathNodeType.TICKET) {
					what += " of " + describe(step);
					break;
				}
			}
		}
		return what + " of " + where;
	}

	/** The entity's name the root carries, or its id when the root has no name. */
	private String entityName() {
		final GVirtualFilesystemRoot root = getRoot();
		if (root == null) {
			return "(none)";
		}
		final String code = root.getCode();
		final String description = root.getDescription();
		if (description != null && !description.isBlank() && !description.equals(code)) {
			return description;
		}
		if (code != null && code.startsWith(ENTITY_PREFIX)) {
			return "#" + code.substring(ENTITY_PREFIX.length());
		}
		return String.valueOf(code);
	}

	private static String describe(GlpiPathComponent step) {
		if (step.type == null) {
			return String.valueOf(step.id);
		}
		return switch (step.type) {
		case ENTITY -> "entity #" + step.id;
		case TICKETS_SECTION -> "the tickets section";
		case KB_SECTION -> "the knowledge base section";
		case TICKET -> "ticket #" + step.id;
		case TICKET_BODY -> "the description";
		case FOLLOWUP -> "follow-up " + step.id;
		case TASK -> "task " + step.id;
		case SOLUTION -> "solution " + step.id;
		case DOCUMENT -> "document " + step.id;
		case KB_ARTICLE -> "knowledge base article " + step.id;
		};
	}
}
