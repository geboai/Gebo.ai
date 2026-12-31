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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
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
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclInheritingResource;
import ai.gebo.architecture.architect.agents.model.InsertEntityDraftParam;
import ai.gebo.architecture.architect.agents.model.InsertEntityDraftWithReadersParam;
import ai.gebo.architecture.architect.agents.services.IEntityOperationAccessService;
import ai.gebo.model.annotations.GAgentDraftable;
import ai.gebo.model.annotations.GObjectReference;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GBaseVersionableObject;
import ai.gebo.model.base.GObjectRef;
import ai.gebo.security.services.IGAclSupport;
import ai.gebo.security.services.IGAclSupport.AclDescription;

/**
 * The new entity of a type as a model drafts it: the fields it is offered, and the
 * draft it gave read into the entity, so that what reaches the form is one.
 * <p>
 * A draft is a new entity: its code is always reset, the platform writes it when the
 * entity is inserted. The other fields that are not the model's to propose
 * ({@link #PLATFORM_FIELDS}) are neither offered nor kept, since the user may not see
 * them in the form they save: who created it, whether the installation declares it, and
 * the stored form of who may access it.
 * <p>
 * Who may read the new entity is proposed by the model beside the draft, by the codes
 * of the groups and the usernames it read ({@link #withReaders}): the draft then
 * carries the access list as the platform stores it, and the form opens with it. The
 * list stays the user's choice, who checks it and changes it before saving.
 * <p>
 * A type that marks the fields a model may propose ({@link GAgentDraftable}), as the
 * request of the fast setup of a content system, is drafted by those alone: its other
 * fields, the credentials first, are neither offered nor taken, and the model is told
 * what each marked field is by the description it carries. An entity the platform
 * stores ({@link GBaseObject}) that marks its fields is drafted with its name too, the
 * description every such entity carries, which its class does not declare.
 * <p>
 * Every code a draft gives of another entity is looked for: the fields declaring what
 * they refer to ({@link GObjectReference}), a code or a list of them, the references
 * carrying their class ({@link GObjectRef}), and the ones whoever declares the tool
 * tells ({@link DraftedCode}). The model is told all the wrong ones at once, what each
 * field takes and, when the code is the one of an entity of another kind, which.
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
	/** Of a reference carrying its class ({@link GObjectRef}). */
	private static final String CLASS_NAME = "className";
	private static final String DESCRIPTION = "description";
	private static final String DEFINITIONS = "$defs";
	static final String NOT_AN_OBJECT = "The draft is not an object: give the fields of the entry with their values.";
	static final String NOT_READABLE = "The draft cannot be read, correct it and ask again: ";
	static final String NO_SUCH_FIELD = "The draft has a field that does not exist, correct it and ask again. Not a field: ";
	static final String NO_SUCH_REFERENCE = "The form was not opened: the draft gives a wrong code. Read the codes in the"
			+ " configuration, correct the draft and ask again, leaving out a field you have no code for.";
	static final String NO_SUCH_READER = "The entry is given to a users group or a user that is not there: read the codes of"
			+ " the groups and the usernames in the configuration and ask again, naming only the ones that are there. Not found: ";
	private static final String ACL_ALIASES = "aclAliases";
	/** The name of an entity the platform stores, and what a model is told of it. */
	private static final String NAME = "description";
	static final String NAME_OF_THE_ENTRY = "The name of the entry, as it will be listed";
	private static final String ACL_INHERITED = "aclInherited";
	/** Refuses the fields an entity does not have: the model is told, not left to believe it proposed them. */
	private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules()
			.setSerializationInclusion(JsonInclude.Include.NON_NULL);

	private final Class<?> type;
	private final IEntityOperationAccessService access;
	private final Set<String> notDrafted;
	/**
	 * The fields the type marks as the model's to propose, with what the model is told
	 * of each; empty when the type marks none and is drafted as a whole.
	 */
	private final Map<String, String> marked;
	/** The fields holding the code of another entity, or a list of them, with the type of that one. */
	private final Map<String, Class<? extends GBaseObject>> references;
	/** The fields holding a reference with its class, or a list of them, with the type it must be of. */
	private final Map<String, Class<?>> classReferences;
	/** The fields holding the code of something their class cannot declare. */
	private final List<DraftedCode> codes;

	EntityDraftReader(Class<?> type, IEntityOperationAccessService access) {
		this(type, access, List.of());
	}

	/**
	 * @param codes the fields holding the code of something the type cannot declare a
	 *              reference to
	 */
	EntityDraftReader(Class<?> type, IEntityOperationAccessService access, List<DraftedCode> codes) {
		this.type = Objects.requireNonNull(type, "The type of the entity is required");
		this.access = Objects.requireNonNull(access, "The access service is required: the codes come from the model");
		final Set<String> excluded = new TreeSet<>(PLATFORM_FIELDS);
		if (GBaseVersionableObject.class.isAssignableFrom(type)) {
			excluded.addAll(VERSION_FIELDS);
		}
		this.notDrafted = Set.copyOf(excluded);
		this.marked = markedOf(type);
		if (!this.marked.isEmpty() && GBaseObject.class.isAssignableFrom(type)) {
			this.marked.putIfAbsent(NAME, NAME_OF_THE_ENTRY);
		}
		this.marked.keySet().removeAll(excluded);
		this.references = referencesOf(type);
		this.classReferences = classReferencesOf(type);
		this.codes = List.copyOf(codes);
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
		return parameterSchema(InsertEntityDraftParam.class);
	}

	/**
	 * The schema of the parameter of an insert tool whose parameter is of the class
	 * given, which adds its own fields to the draft: see {@link #parameterSchema()}.
	 */
	@SuppressWarnings("rawtypes")
	String parameterSchema(Class<? extends InsertEntityDraftParam> parameterType) {
		final String whole = JsonSchemaGenerator
				.generateForType(ResolvableType.forClassWithGenerics(parameterType, type).getType());
		try {
			final JsonNode schema = JSON.readTree(whole);
			final JsonNode draft = schema.path(PROPERTIES).path(DRAFT);
			final String reference = draft.path(REFERENCE).asText("");
			final JsonNode entity = reference.isEmpty() ? draft
					: schema.path(DEFINITIONS).path(reference.substring(reference.lastIndexOf('/') + 1));
			if (entity.path(PROPERTIES) instanceof ObjectNode fields) {
				fields.remove(notDrafted);
				if (!marked.isEmpty()) {
					fields.retain(marked.keySet());
					marked.forEach((name, told) -> {
						if (!told.isBlank() && fields.get(name) instanceof ObjectNode field) {
							field.put(DESCRIPTION, told);
						}
					});
				}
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
			if (!marked.isEmpty()) {
				// a field that is not the model's is told as one the entry does not have: the
				// model is not left to believe it proposed it, and its value goes nowhere
				final List<String> drafted = new ArrayList<>();
				draft.fieldNames().forEachRemaining(drafted::add);
				for (String name : drafted) {
					if (!marked.containsKey(name)) {
						throw new DraftRefusedException(
								NO_SUCH_FIELD + name + ". The fields are: " + new TreeSet<>(marked.keySet()));
					}
				}
			}
			final Object entity = JSON.treeToValue(draft, type);
			checkReferences(draft);
			final ObjectNode written = JSON.valueToTree(entity);
			written.remove(notDrafted);
			if (!marked.isEmpty()) {
				written.retain(marked.keySet());
			}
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

	/**
	 * The draft with the access list giving the new entity in reading to who the model
	 * named, as the platform stores it and as the entity's own list, not its parent's;
	 * the draft as it is when the model named nobody, the form then proposing its usual
	 * list.
	 *
	 * @param draft what {@link #read(Object)} gave: null when the model drafted no field
	 * @param acl   turns the names into the stored list, and tells who a stored list names
	 * @throws DraftRefusedException when a group or a user named is not there
	 */
	String withReaders(String draft, IGAclSupport acl, InsertEntityDraftWithReadersParam<?> named)
			throws DraftRefusedException {
		final List<String> groups = namesIn(named.getReaderGroupCodes());
		final List<String> users = namesIn(named.getReaderUsernames());
		final boolean everyone = Boolean.TRUE.equals(named.getReadableByEveryone());
		if (!everyone && groups.isEmpty() && users.isEmpty()) {
			return draft;
		}
		final List<Integer> aliases = acl.aliasesFor(everyone, users, groups, AclGrantType.READ);
		// a name that is not there is left out of the list, not refused: the model is told which
		final AclDescription given = acl.describe(aliases, AclGrantType.READ);
		final List<String> notFound = new ArrayList<>();
		groups.stream().filter(x -> !given.groups().contains(x)).forEach(x -> notFound.add("group " + x));
		users.stream().filter(x -> !given.users().contains(x)).forEach(x -> notFound.add("user " + x));
		if (!notFound.isEmpty()) {
			throw new DraftRefusedException(NO_SUCH_READER + String.join(", ", notFound));
		}
		try {
			final ObjectNode entity = draft != null ? (ObjectNode) JSON.readTree(draft) : JSON.createObjectNode();
			final ArrayNode stored = entity.putArray(ACL_ALIASES);
			aliases.forEach(stored::add);
			if (IAclInheritingResource.class.isAssignableFrom(type)) {
				entity.put(ACL_INHERITED, false);
			}
			return JSON.writeValueAsString(entity);
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("The draft of " + type.getName() + " cannot take its access list", e);
		}
	}

	/** The names given, each once and without the blanks around it. */
	private static List<String> namesIn(List<String> given) {
		final Set<String> names = new LinkedHashSet<>();
		if (given != null) {
			given.stream().filter(x -> x != null && !x.isBlank()).forEach(x -> names.add(x.strip()));
		}
		return new ArrayList<>(names);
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

	/** Looks for every entity the draft names: all the ones that are not there are told together. */
	private void checkReferences(ObjectNode draft) throws DraftRefusedException {
		final List<String> wrong = new ArrayList<>();
		references.forEach((field, referred) -> {
			for (JsonNode code : elementsOf(draft.get(field))) {
				if (!access.isCanChange(referred, code.asText())) {
					wrong.add(wrongCode(field, code.asText(), nameOf(referred)) + whatItIs(code.asText(), referred));
				}
			}
		});
		classReferences.forEach((field, referred) -> {
			for (JsonNode reference : elementsOf(draft.get(field))) {
				final String code = reference.path(CODE).asText("");
				final Class<? extends GBaseObject> named = entityClass(reference.path(CLASS_NAME).asText(""), referred);
				if (named == null) {
					wrong.add("Field: " + field + ", code: " + code + ", className: "
							+ reference.path(CLASS_NAME).asText("") + ". This className is not the one of a "
							+ nameOf(referred) + ".");
				} else if (!access.isCanChange(named, code)) {
					wrong.add(wrongCode(field, code, nameOf(named)));
				}
			}
		});
		for (DraftedCode drafted : codes) {
			for (JsonNode code : elementsOf(draft.get(drafted.field()))) {
				if (!drafted.there().test(code.asText())) {
					wrong.add(wrongCode(drafted.field(), code.asText(), drafted.named()));
				}
			}
		}
		if (!wrong.isEmpty()) {
			throw new DraftRefusedException(NO_SUCH_REFERENCE + " " + String.join(" ", wrong));
		}
	}

	private static String wrongCode(String field, String code, String named) {
		return "Field: " + field + ", code: " + code + ". There is no " + named
				+ " with this code the user may work on.";
	}

	/**
	 * What a wrong code is the one of, when it is an entity the draft could have meant:
	 * one another field of the draft takes, which is then named, or one the entity
	 * expected is itself under, as the knowledge base of a project. Empty otherwise.
	 */
	private String whatItIs(String code, Class<? extends GBaseObject> expected) {
		final Map<Class<? extends GBaseObject>, String> others = new LinkedHashMap<>();
		references.forEach((field, referred) -> others.putIfAbsent(referred, field));
		referencesOf(expected).values().forEach(referred -> others.putIfAbsent(referred, null));
		others.remove(expected);
		for (Map.Entry<Class<? extends GBaseObject>, String> other : others.entrySet()) {
			if (access.isCanChange(other.getKey(), code)) {
				return " It is the code of a " + nameOf(other.getKey())
						+ (other.getValue() != null ? ", which the field " + other.getValue() + " takes." : ".");
			}
		}
		return "";
	}

	/** The class a model names when it is of an entity of the type expected; null otherwise. */
	private static Class<? extends GBaseObject> entityClass(String className, Class<?> expected) {
		try {
			// not initialized: the name comes from the model
			final Class<?> named = Class.forName(className, false, EntityDraftReader.class.getClassLoader());
			return expected.isAssignableFrom(named) ? named.asSubclass(GBaseObject.class) : null;
		} catch (ClassNotFoundException | LinkageError e) {
			return null;
		}
	}

	/** The values a field gives: the ones of a list, the value itself otherwise; none when it is not given. */
	private static List<JsonNode> elementsOf(JsonNode value) {
		final List<JsonNode> elements = new ArrayList<>();
		if (value == null || value.isNull()) {
			return elements;
		}
		if (value.isArray()) {
			value.forEach(elements::add);
			elements.removeIf(JsonNode::isNull);
		} else {
			elements.add(value);
		}
		return elements;
	}

	/** How the model reads the name of a type of entity: GKnowledgeBase is a knowledge base. */
	static String nameOf(Class<?> type) {
		return type.getSimpleName().replaceFirst("^G(?=[A-Z])", "").replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ")
				.toLowerCase(Locale.ROOT);
	}

	/** The fields of the type that are references carrying their class, or lists of them. */
	private static Map<String, Class<?>> classReferencesOf(Class<?> type) {
		final Map<String, Class<?>> found = new LinkedHashMap<>();
		for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
			for (Field field : declaring.getDeclaredFields()) {
				final ResolvableType declared = ResolvableType.forField(field);
				final ResolvableType value = List.class.isAssignableFrom(field.getType())
						? declared.as(List.class).getGeneric(0)
						: declared;
				if (value.resolve() == GObjectRef.class) {
					final GObjectReference reference = field.getAnnotation(GObjectReference.class);
					found.put(field.getName(), reference != null ? reference.referencedType()
							: value.getGeneric(0).resolve(GBaseObject.class));
				}
			}
		}
		return found;
	}

	private static Map<String, Class<? extends GBaseObject>> referencesOf(Class<?> type) {
		final Map<String, Class<? extends GBaseObject>> found = new LinkedHashMap<>();
		for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
			for (Field field : declaring.getDeclaredFields()) {
				final GObjectReference reference = field.getAnnotation(GObjectReference.class);
				// one of a family of types is not looked for: the code alone does not say which
				if (reference != null && !reference.referencesExtensions() && (field.getType() == String.class
						|| ResolvableType.forField(field).as(List.class).getGeneric(0).resolve() == String.class)) {
					found.put(field.getName(), reference.referencedType());
				}
			}
		}
		return found;
	}

	/** The fields of the type marked as the model's to propose, with what the model is told of each. */
	private static Map<String, String> markedOf(Class<?> type) {
		final Map<String, String> found = new LinkedHashMap<>();
		for (Class<?> declaring = type; declaring != null; declaring = declaring.getSuperclass()) {
			for (Field field : declaring.getDeclaredFields()) {
				final GAgentDraftable draftable = field.getAnnotation(GAgentDraftable.class);
				if (draftable != null) {
					found.putIfAbsent(field.getName(), draftable.description());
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
