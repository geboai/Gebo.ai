/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import tools.jackson.databind.json.JsonMapper;

/**
 * Prepares GitHub's OpenAPI description for swagger-codegen (java, resttemplate).
 * Run by the generate-rest-api profile as a single-file program on the module's
 * own classpath (Jackson), between the download and the generation:
 *
 * <pre>
 * java -cp &lt;classpath&gt; GitHubSpecPatch.java &lt;downloaded spec&gt; &lt;patched spec&gt; &lt;tag,tag,...&gt;
 * </pre>
 *
 * What it changes, and why:
 * <ol>
 * <li>Only the operations of the given tags (the api groups the platform uses)
 * are kept, each with only those tags, so only their api classes are
 * generated. Their operationIds ("repos/get-content") get a dash for the
 * slash, which the generator would drop without camel-casing what follows
 * (reposgetContent instead of reposGetContent).</li>
 * <li>The webhooks are dropped: they are payloads GitHub sends, not operations
 * a client calls, and their hundreds of schemas generate model names that
 * differ from the operations' ones only by letter case (PullrequestHead and
 * PullRequestHead), which overwrite each other on a case-insensitive
 * filesystem and clash in any Windows checkout.</li>
 * <li>Every component nothing kept refers to any more is dropped, so the
 * models generated are the ones the kept operations use.</li>
 * <li>No oneOf or anyOf is left: the generator makes each an empty interface
 * that Jackson cannot read without a discriminator matching the JSON (most
 * have none, the authenticated user's names "userViewType" for the JSON
 * "user_view_type", which older Enterprise Servers do not send), so a single
 * label of an issue (a string or an object) would fail the whole issue list.
 * When every alternative is an object, they are merged into one object
 * holding all their properties (a property two alternatives declare
 * differently becomes a free value), which keeps the getters; otherwise (a
 * string or an object, an array or a file) the composition becomes a free
 * JSON value the caller tells apart.</li>
 * <li>The reaction counters "+1" and "-1" are dropped: both become the Java
 * name _1 and the model does not compile. The other reactions, and the
 * total, stay; Jackson ignores the two counters GitHub still sends.</li>
 * <li>The Authorization header is declared as the security of every operation:
 * the description declares none, so the generated operations would send no
 * credentials.</li>
 * <li>Every integer identifier (an "id" or "..._id" property, a "..._id"
 * parameter) without a format becomes int64: the description leaves some
 * 32 bit (the run_id parameter, release and asset ids) while GitHub's ids have
 * outgrown, or are outgrowing, that range (workflow run ids have, and the run
 * model itself already says int64), so those calls could not name a real run.</li>
 * </ol>
 */
public class GitHubSpecPatch {
	private static final List<String> METHODS = List.of("get", "put", "post", "delete", "options", "head", "patch",
			"trace");
	private static final List<String> COMPONENT_KINDS = List.of("schemas", "responses", "parameters", "examples",
			"requestBodies", "headers", "links", "callbacks");
	private static final String COMPONENTS_REF = "#/components/";
	/** The name the platform's resttemplate templates map to a header API key. */
	private static final String AUTHORIZATION_SCHEME = "key-in-header";

	public static void main(String[] args) throws Exception {
		if (args.length != 3) {
			throw new IllegalArgumentException(
					"usage: GitHubSpecPatch <downloaded spec> <patched spec> <comma separated tags>");
		}
		File in = new File(args[0]);
		File out = new File(args[1]);
		Set<String> tags = new HashSet<>(Arrays.asList(args[2].trim().split("\\s*,\\s*")));
		JsonMapper mapper = JsonMapper.builder().build();
		@SuppressWarnings("unchecked")
		Map<String, Object> spec = mapper.readValue(in, LinkedHashMap.class);
		int operations = keepTaggedOperations(spec, tags);
		spec.remove("webhooks");
		spec.remove("x-webhooks");
		keepTags(spec, tags);
		int[] compositions = resolveCompositions(spec);
		int counters = dropReactionCounters(spec);
		declareAuthorizationHeader(spec);
		int widened = widenIntegerIds(spec);
		int pruned = pruneUnreferencedComponents(spec);
		out.getParentFile().mkdirs();
		mapper.writeValue(out, spec);
		System.out.println("GitHubSpecPatch: kept " + operations + " operations of " + tags + ", oneOf/anyOf: "
				+ compositions[0] + " merged into objects, " + compositions[1] + " made free values, " + counters
				+ " +1/-1 reaction counters dropped, " + widened + " integer ids made int64, " + pruned + " unreferenced components dropped -> " + out);
	}

	/** Keeps the operations having one of the tags, each with only those tags; drops the paths left empty. */
	@SuppressWarnings("unchecked")
	static int keepTaggedOperations(Map<String, Object> spec, Set<String> tags) {
		int kept = 0;
		Map<String, Object> paths = (Map<String, Object>) spec.get("paths");
		for (Iterator<Map.Entry<String, Object>> p = paths.entrySet().iterator(); p.hasNext();) {
			Map<String, Object> path = (Map<String, Object>) p.next().getValue();
			boolean anyOperation = false;
			for (Iterator<Map.Entry<String, Object>> o = path.entrySet().iterator(); o.hasNext();) {
				Map.Entry<String, Object> entry = o.next();
				if (!METHODS.contains(entry.getKey())) {
					continue;
				}
				Map<String, Object> operation = (Map<String, Object>) entry.getValue();
				List<Object> operationTags = (List<Object>) operation.getOrDefault("tags", List.of());
				List<Object> selected = new ArrayList<>();
				for (Object tag : operationTags) {
					if (tags.contains(tag)) {
						selected.add(tag);
					}
				}
				if (selected.isEmpty()) {
					o.remove();
				} else {
					operation.put("tags", selected);
					// "repos/get-content": the generator drops the slash without
					// camel-casing what follows (reposgetContent); with a dash it
					// gives reposGetContent
					if (operation.get("operationId") instanceof String operationId) {
						operation.put("operationId", operationId.replace('/', '-'));
					}
					anyOperation = true;
					kept++;
				}
			}
			if (!anyOperation) {
				p.remove();
			}
		}
		return kept;
	}

	/** Keeps the declarations of the selected tags only. */
	@SuppressWarnings("unchecked")
	static void keepTags(Map<String, Object> spec, Set<String> tags) {
		Object declared = spec.get("tags");
		if (declared instanceof List<?> list) {
			((List<Object>) list).removeIf(t -> !(t instanceof Map<?, ?> m && tags.contains(m.get("name"))));
		}
	}

	/**
	 * Resolves every oneOf and anyOf: merged into one object when all the
	 * alternatives are objects, else made a free value. Returns {merged, freed}.
	 */
	@SuppressWarnings("unchecked")
	static int[] resolveCompositions(Map<String, Object> spec) {
		Map<String, Object> schemas = componentsOf(spec, "schemas");
		int[] counts = { 0, 0 };
		walk(spec, node -> {
			for (String composition : List.of("oneOf", "anyOf")) {
				if (node.get(composition) instanceof List<?> alternatives) {
					node.remove(composition);
					node.remove("discriminator");
					if (mergeObjects(node, alternatives, schemas)) {
						counts[0]++;
					} else {
						node.remove("type");
						node.remove("properties");
						node.remove("required");
						counts[1]++;
					}
				}
			}
		});
		return counts;
	}

	/** The keys an alternative may have and still only constrain the object it is in. */
	private static final Set<String> CONSTRAINT_KEYS = Set.of("required", "description", "title", "nullable");

	/**
	 * Merges object alternatives into the node: the union of their properties
	 * (with the node's own), required what all of them require. False, the node
	 * untouched, when an alternative is not an object.
	 */
	@SuppressWarnings("unchecked")
	static boolean mergeObjects(Map<String, Object> node, List<?> alternatives, Map<String, Object> schemas) {
		Map<String, Object> properties = new LinkedHashMap<>();
		if (node.get("properties") instanceof Map<?, ?> own) {
			properties.putAll((Map<String, Object>) own);
		}
		boolean nodeIsObject = "object".equals(node.get("type")) || !properties.isEmpty();
		List<String> required = null;
		boolean anyObject = nodeIsObject;
		for (Object alternative : alternatives) {
			Map<String, Object> schema = resolve(alternative, schemas);
			if (schema == null || schema.containsKey("oneOf") || schema.containsKey("anyOf")
					|| schema.containsKey("allOf")) {
				return false;
			}
			boolean object = "object".equals(schema.get("type")) || schema.get("properties") instanceof Map;
			boolean constraint = !object && CONSTRAINT_KEYS.containsAll(schema.keySet());
			if (!object && !(constraint && nodeIsObject)) {
				return false;
			}
			anyObject = anyObject || object;
			if (schema.get("properties") instanceof Map<?, ?> declared) {
				for (Map.Entry<String, Object> property : ((Map<String, Object>) declared).entrySet()) {
					Object existing = properties.get(property.getKey());
					if (existing == null) {
						properties.put(property.getKey(), property.getValue());
					} else if (!sameShape(existing, property.getValue())) {
						properties.put(property.getKey(), new LinkedHashMap<String, Object>());
					}
				}
			}
			if (object) {
				List<String> alternativeRequired = schema.get("required") instanceof List<?> list
						? (List<String>) list
						: List.of();
				if (required == null) {
					required = new ArrayList<>(alternativeRequired);
				} else {
					required.retainAll(alternativeRequired);
				}
			}
		}
		if (!anyObject) {
			return false;
		}
		node.put("type", "object");
		node.put("properties", properties);
		List<String> nodeRequired = node.get("required") instanceof List<?> list ? (List<String>) list : null;
		List<String> merged = new ArrayList<>(nodeRequired != null ? nodeRequired : List.of());
		if (required != null) {
			for (String name : required) {
				if (!merged.contains(name)) {
					merged.add(name);
				}
			}
		}
		if (merged.isEmpty()) {
			node.remove("required");
		} else {
			node.put("required", merged);
		}
		return true;
	}

	/**
	 * Whether two property schemas hold the same kind of value: the same $ref, or
	 * the same type and format (their descriptions and examples may differ; of
	 * two arrays, their items alike).
	 */
	static boolean sameShape(Object a, Object b) {
		if (!(a instanceof Map<?, ?> x) || !(b instanceof Map<?, ?> y)) {
			return java.util.Objects.equals(a, b);
		}
		if (x.containsKey("$ref") || y.containsKey("$ref")) {
			return java.util.Objects.equals(x.get("$ref"), y.get("$ref"));
		}
		if (x.containsKey("oneOf") || x.containsKey("anyOf") || y.containsKey("oneOf") || y.containsKey("anyOf")) {
			return x.equals(y);
		}
		return java.util.Objects.equals(x.get("type"), y.get("type"))
				&& java.util.Objects.equals(x.get("format"), y.get("format"))
				&& (!"array".equals(x.get("type")) || sameShape(x.get("items"), y.get("items")));
	}

	/** A schema, following its $ref to the components; null when it cannot be followed. */
	@SuppressWarnings("unchecked")
	static Map<String, Object> resolve(Object schema, Map<String, Object> schemas) {
		Set<String> seen = new HashSet<>();
		while (schema instanceof Map<?, ?> map) {
			Object ref = map.get("$ref");
			if (ref == null) {
				return (Map<String, Object>) map;
			}
			if (!(ref instanceof String r) || !r.startsWith(COMPONENTS_REF + "schemas/") || !seen.add(r)) {
				return null;
			}
			schema = schemas.get(r.substring((COMPONENTS_REF + "schemas/").length()));
		}
		return null;
	}

	/** Drops the "+1" and "-1" properties, and their required entries, wherever a schema has them. */
	@SuppressWarnings("unchecked")
	static int dropReactionCounters(Map<String, Object> spec) {
		int[] dropped = { 0 };
		walk(spec, node -> {
			if (node.get("properties") instanceof Map<?, ?> properties) {
				for (String counter : List.of("+1", "-1")) {
					if (properties.remove(counter) != null) {
						dropped[0]++;
					}
					if (node.get("required") instanceof List<?> required) {
						required.remove(counter);
					}
				}
			}
		});
		return dropped[0];
	}

	/**
	 * Makes int64 every integer identifier without a format: the "id" and
	 * "..._id" properties and the "..._id" parameters.
	 */
	@SuppressWarnings("unchecked")
	static int widenIntegerIds(Map<String, Object> spec) {
		int[] widened = { 0 };
		walk(spec, node -> {
			if (node.get("in") instanceof String && node.get("name") instanceof String name && isIdName(name)
					&& widen(node.get("schema"))) {
				widened[0]++;
			}
			if (node.get("properties") instanceof Map<?, ?> properties) {
				for (Map.Entry<?, ?> property : properties.entrySet()) {
					if (isIdName(String.valueOf(property.getKey())) && widen(property.getValue())) {
						widened[0]++;
					}
				}
			}
		});
		return widened[0];
	}

	static boolean isIdName(String name) {
		return name.equals("id") || name.endsWith("_id");
	}

	@SuppressWarnings("unchecked")
	static boolean widen(Object schema) {
		if (schema instanceof Map<?, ?> map && "integer".equals(map.get("type")) && !map.containsKey("format")) {
			((Map<String, Object>) map).put("format", "int64");
			return true;
		}
		return false;
	}

	/**
	 * Declares how GitHub authenticates every call, which its description does
	 * not: the Authorization header (a personal access token or an installation
	 * token, "Bearer &lt;token&gt;"), under the name the platform's templates map to
	 * a header API key ("key-in-header"). Without it every generated operation
	 * applies no authentication at all.
	 */
	@SuppressWarnings("unchecked")
	static void declareAuthorizationHeader(Map<String, Object> spec) {
		Map<String, Object> components = (Map<String, Object>) spec.computeIfAbsent("components",
				k -> new LinkedHashMap<>());
		Map<String, Object> schemes = (Map<String, Object>) components.computeIfAbsent("securitySchemes",
				k -> new LinkedHashMap<>());
		Map<String, Object> header = new LinkedHashMap<>();
		header.put("type", "apiKey");
		header.put("in", "header");
		header.put("name", "Authorization");
		header.put("description", "\"Bearer <token>\": a personal access token, or a GitHub App installation token");
		schemes.put(AUTHORIZATION_SCHEME, header);
		Map<String, Object> requirement = new LinkedHashMap<>();
		requirement.put(AUTHORIZATION_SCHEME, List.of());
		spec.put("security", List.of(requirement));
	}

	/**
	 * Drops the components nothing refers to: the references are followed from
	 * everything outside the components (the paths, above all), then from the
	 * components reached, until nothing new is reached.
	 */
	@SuppressWarnings("unchecked")
	static int pruneUnreferencedComponents(Map<String, Object> spec) {
		Map<String, Object> components = (Map<String, Object>) spec.get("components");
		if (components == null) {
			return 0;
		}
		Set<String> reached = new HashSet<>();
		Deque<Object> toVisit = new ArrayDeque<>();
		for (Map.Entry<String, Object> entry : spec.entrySet()) {
			if (!"components".equals(entry.getKey())) {
				toVisit.add(entry.getValue());
			}
		}
		// security schemes are referred to by name, not by $ref: kept as they are
		for (Map.Entry<String, Object> kind : components.entrySet()) {
			if (!COMPONENT_KINDS.contains(kind.getKey())) {
				toVisit.add(kind.getValue());
			}
		}
		while (!toVisit.isEmpty()) {
			Object node = toVisit.pop();
			List<String> refs = new ArrayList<>();
			collectRefs(node, refs);
			for (String ref : refs) {
				if (ref.startsWith(COMPONENTS_REF) && reached.add(ref)) {
					String[] kindAndName = ref.substring(COMPONENTS_REF.length()).split("/", 2);
					Map<String, Object> kind = (Map<String, Object>) components.get(kindAndName[0]);
					Object target = kind != null && kindAndName.length == 2 ? kind.get(kindAndName[1]) : null;
					if (target != null) {
						toVisit.push(target);
					}
				}
			}
		}
		int pruned = 0;
		for (String kindName : COMPONENT_KINDS) {
			Map<String, Object> kind = (Map<String, Object>) components.get(kindName);
			if (kind == null) {
				continue;
			}
			for (Iterator<String> names = kind.keySet().iterator(); names.hasNext();) {
				if (!reached.contains(COMPONENTS_REF + kindName + "/" + names.next())) {
					names.remove();
					pruned++;
				}
			}
			if (kind.isEmpty()) {
				components.remove(kindName);
			}
		}
		return pruned;
	}

	@SuppressWarnings("unchecked")
	static void collectRefs(Object node, List<String> refs) {
		if (node instanceof Map<?, ?> map) {
			Object ref = map.get("$ref");
			if (ref instanceof String r) {
				refs.add(r);
			}
			for (Object value : map.values()) {
				collectRefs(value, refs);
			}
		} else if (node instanceof List<?> list) {
			for (Object value : list) {
				collectRefs(value, refs);
			}
		}
	}

	interface NodeVisitor {
		void visit(Map<String, Object> node);
	}

	@SuppressWarnings("unchecked")
	static void walk(Object node, NodeVisitor visitor) {
		if (node instanceof Map<?, ?> map) {
			visitor.visit((Map<String, Object>) map);
			for (Object value : new ArrayList<>(map.values())) {
				walk(value, visitor);
			}
		} else if (node instanceof List<?> list) {
			for (Object value : new ArrayList<>(list)) {
				walk(value, visitor);
			}
		}
	}

	@SuppressWarnings("unchecked")
	static Map<String, Object> componentsOf(Map<String, Object> spec, String kind) {
		Map<String, Object> components = (Map<String, Object>) spec.get("components");
		Object found = components != null ? components.get(kind) : null;
		return found instanceof Map<?, ?> m ? (Map<String, Object>) m : Map.of();
	}
}
