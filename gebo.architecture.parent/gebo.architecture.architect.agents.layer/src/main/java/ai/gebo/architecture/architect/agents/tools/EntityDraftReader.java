/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.architect.agents.tools;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import org.springframework.ai.util.json.schema.JsonSchemaGenerator;
import org.springframework.core.ResolvableType;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ai.gebo.architecture.architect.agents.model.InsertEntityDraftParam;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.model.annotations.GObjectReference;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GBaseVersionableObject;

/**
 * The new entity of a type as a model drafts it: the fields it is offered, and the
 * draft it gave read into the entity, so that what reaches the form is one.
 * <p>
 * A draft is a new entity: its code is always reset, the platform writes it when the
 * entity is inserted. The other fields that are not the model's to propose
 * ({@link #PLATFORM_FIELDS}) are neither offered nor kept, since the user may not see
 * them in the form they save: who created it, whether the installation declares it, and
 * who may access it, which stays the user's choice.
 */
final class EntityDraftReader {
	static final String CODE = "code";
	private static final Set<String> PLATFORM_FIELDS = Set.of(CODE, "userCreated", "userModified", "dateCreated",
			"dateModified", "readonly", "readOnly", "hidden", "objectSpaceType", "accessibleToAll", "accessibleUsers",
			"accessibleGroups", "aclAliases", "aclInherited");
	private static final Set<String> VERSION_FIELDS = Set.of("creationDate", "modificationDate", "version");
	private static final String DRAFT = "draft";
	private static final String PROPERTIES = "properties";
	private static final String REQUIRED = "required";
	private static final String REFERENCE = "$ref";
	private static final String DEFINITIONS = "$defs";
	static final String NOT_AN_OBJECT = "The draft is not an object: give the fields of the entry with their values.";
	static final String NOT_READABLE = "The draft cannot be read, correct it and ask again: ";
	static final String NO_SUCH_FIELD = "The draft has a field that does not exist, correct it and ask again. Not a field: ";
	static final String NO_SUCH_REFERENCE = "The draft names an entry that is not there or the user may not work on: read its code and ask again. Field: ";
	/** Refuses the fields an entity does not have: the model is told, not left to believe it proposed them. */
	private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules()
			.setSerializationInclusion(JsonInclude.Include.NON_NULL);

	private final Class<?> type;
	private final IEntityOperationAccessService access;
	private final Set<String> notDrafted;
	/** The fields holding the code of another entity, with the type of that one. */
	private final Map<String, Class<? extends GBaseObject>> references;

	EntityDraftReader(Class<?> type, IEntityOperationAccessService access) {
		this.type = Objects.requireNonNull(type, "The type of the entity is required");
		this.access = Objects.requireNonNull(access, "The access service is required: the codes come from the model");
		final Set<String> excluded = new TreeSet<>(PLATFORM_FIELDS);
		if (GBaseVersionableObject.class.isAssignableFrom(type)) {
			excluded.addAll(VERSION_FIELDS);
		}
		this.notDrafted = Set.copyOf(excluded);
		this.references = referencesOf(type);
	}

	/** Why a draft is not put to the user: what the model reads. */
	static final class DraftRefusedException extends Exception {
		private static final long serialVersionUID = 1L;

		private DraftRefusedException(String toldToTheModel) {
			super(toldToTheModel);
		}
	}

	/**
	 * The schema of the parameter of the insert tool: every field of the entity but the
	 * ones that are not the model's, none required, or the model would have to make a
	 * value up for each.
	 */
	String parameterSchema() {
		final String whole = JsonSchemaGenerator.generateForType(
				ResolvableType.forClassWithGenerics(InsertEntityDraftParam.class, type).getType());
		try {
			final JsonNode schema = JSON.readTree(whole);
			final JsonNode draft = schema.path(PROPERTIES).path(DRAFT);
			final String reference = draft.path(REFERENCE).asText("");
			final JsonNode entity = reference.isEmpty() ? draft
					: schema.path(DEFINITIONS).path(reference.substring(reference.lastIndexOf('/') + 1));
			if (entity.path(PROPERTIES) instanceof ObjectNode fields) {
				fields.remove(notDrafted);
			}
			requireNothing(draft);
			requireNothing(schema.path(DEFINITIONS));
			return JSON.writeValueAsString(schema);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("The schema of a draft of " + type.getName() + " cannot be read", e);
		}
	}

	/**
	 * The entity a model drafted, as JSON, without the fields that are not the model's;
	 * null when it drafted nothing.
	 *
	 * @param given the draft as the call carries it: an object, or the text of one, as
	 *              some models write it
	 * @throws DraftRefusedException when it is not such an entity, or names one that is not there
	 */
	String read(Object given) throws DraftRefusedException {
		try {
			final JsonNode tree = given instanceof String text ? JSON.readTree(text) : JSON.valueToTree(given);
			if (tree == null || tree.isNull() || tree.isMissingNode()) {
				return null;
			}
			if (!(tree instanceof ObjectNode draft)) {
				throw new DraftRefusedException(NOT_AN_OBJECT);
			}
			draft.remove(notDrafted);
			removeUnfilled(draft);
			if (draft.isEmpty()) {
				return null;
			}
			final Object entity = JSON.treeToValue(draft, type);
			checkReferences(draft);
			final ObjectNode written = JSON.valueToTree(entity);
			written.remove(notDrafted);
			return JSON.writeValueAsString(written);
		} catch (UnrecognizedPropertyException e) {
			final Set<String> known = new TreeSet<>();
			if (e.getKnownPropertyIds() != null) {
				e.getKnownPropertyIds().forEach(x -> known.add(String.valueOf(x)));
			}
			known.removeAll(notDrafted);
			throw new DraftRefusedException(NO_SUCH_FIELD + e.getPropertyName() + ". The fields are: " + known);
		} catch (JsonProcessingException e) {
			throw new DraftRefusedException(NOT_READABLE + e.getOriginalMessage());
		}
	}

	/** A model that fills every field leaves the ones it has nothing for null or blank. */
	private static void removeUnfilled(ObjectNode draft) {
		final List<String> unfilled = new ArrayList<>();
		draft.fieldNames().forEachRemaining(name -> {
			final JsonNode value = draft.get(name);
			if (value.isNull() || (value.isTextual() && value.asText().isBlank())) {
				unfilled.add(name);
			}
		});
		draft.remove(unfilled);
	}

	private void checkReferences(ObjectNode draft) throws DraftRefusedException {
		for (Map.Entry<String, Class<? extends GBaseObject>> reference : references.entrySet()) {
			final JsonNode code = draft.get(reference.getKey());
			if (code != null && !access.isCanChange(reference.getValue(), code.asText())) {
				throw new DraftRefusedException(NO_SUCH_REFERENCE + reference.getKey() + ", code: " + code.asText());
			}
		}
	}

	private static Map<String, Class<? extends GBaseObject>> referencesOf(Class<?> type) {
		final Map<String, Class<? extends GBaseObject>> found = new LinkedHashMap<>();
		for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
			for (Field field : declaring.getDeclaredFields()) {
				final GObjectReference reference = field.getAnnotation(GObjectReference.class);
				// one of a family of types is not looked for: the code alone does not say which
				if (reference != null && !reference.referencesExtensions() && field.getType() == String.class) {
					found.put(field.getName(), reference.referencedType());
				}
			}
		}
		return found;
	}

	/** Drops the lists of the required fields, not a field that had that name. */
	private static void requireNothing(JsonNode schema) {
		if (schema instanceof ObjectNode object && object.path(REQUIRED).isArray()) {
			object.remove(REQUIRED);
		}
		schema.forEach(EntityDraftReader::requireNothing);
	}
}
