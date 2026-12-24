/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.architecture.persistence;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.NoRepositoryBean;

import ai.gebo.model.base.GBaseObject;

/**
 * Gebo.ai comment agent
 *
 * This interface extends the MongoRepository interface to provide custom
 * methods for handling operations related to GBaseObject types in MongoDB. It
 * is a generic repository interface for any object that extends GBaseObject.
 *
 * @param <Type> The type of the domain object this repository manages.
 */
@NoRepositoryBean
public interface IGBaseMongoDBRepository<Type extends GBaseObject> extends MongoRepository<Type, String> {

	/**
	 * Finds objects in the database that match the properties of the example
	 * object. This method uses Query by Example (QBE) technique.
	 * <p>
	 * A property the example leaves at the value a new instance already holds (a
	 * default flag, an empty list) is not taken as asked for, so an empty example
	 * ({@code {}} from a client) also finds the records stored without that
	 * property, as a screen saves them when it sends the property empty:
	 * </p>
	 * <ul>
	 * <li>a collection left at its default is no criterion, since an example
	 * compares a list as a whole;</li>
	 * <li>any other value left at its default matches the records that read back
	 * with it: those holding it and those stored without it. A record holding
	 * another value (a logically deleted document, a read-only system) stays out,
	 * as before.</li>
	 * </ul>
	 *
	 * @param example The example object with properties to match.
	 * @return A list of objects that match the given example.
	 */
	default List<Type> findByQbe(Type example) {
		final Map<Field, Object> leftAtDefault = propertiesLeftAtDefault(example);
		if (leftAtDefault.isEmpty()) {
			return this.findAll(Example.of(example));
		}
		final String[] ignored = leftAtDefault.keySet().stream().map(Field::getName).toArray(String[]::new);
		final List<Type> results = this.findAll(Example.of(example, ExampleMatcher.matching().withIgnorePaths(ignored)));
		return results.stream().filter(record -> readsBackTheDefaults(record, leftAtDefault))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	/**
	 * The properties the example holds with the value of a new instance of its
	 * type, with that value. None when the type has no constructor without
	 * arguments: the example is then matched as it is.
	 */
	private static Map<Field, Object> propertiesLeftAtDefault(Object example) {
		final Map<Field, Object> leftAtDefault = new HashMap<Field, Object>();
		try {
			final Object fresh = example.getClass().getDeclaredConstructor().newInstance();
			for (Class<?> type = example.getClass(); type != null && type != Object.class; type = type
					.getSuperclass()) {
				for (Field field : type.getDeclaredFields()) {
					if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers())
							|| field.isSynthetic()) {
						continue;
					}
					field.setAccessible(true);
					final Object initial = field.get(fresh);
					if (initial != null && initial.equals(field.get(example))) {
						leftAtDefault.put(field, initial);
					}
				}
			}
		} catch (ReflectiveOperationException | RuntimeException e) {
			leftAtDefault.clear();
		}
		return leftAtDefault;
	}

	/**
	 * Whether the record reads back every value the example left at its default:
	 * it holds the value, or it was stored without the property. Collections are
	 * no criterion.
	 */
	private static boolean readsBackTheDefaults(Object record, Map<Field, Object> leftAtDefault) {
		for (Map.Entry<Field, Object> entry : leftAtDefault.entrySet()) {
			final Object initial = entry.getValue();
			if (initial instanceof Collection || initial instanceof Map || initial.getClass().isArray()
					|| !entry.getKey().getDeclaringClass().isInstance(record)) {
				continue;
			}
			try {
				final Object value = entry.getKey().get(record);
				if (value != null && !value.equals(initial)) {
					return false;
				}
			} catch (IllegalAccessException e) {
				// the field was made accessible when the example was read
			}
		}
		return true;
	}

	/**
	 * Gets the Class type of the managed domain object. This method is used to
	 * retrieve the type of objects managed by this repository.
	 *
	 * @return The Class object corresponding to the Type parameter.
	 */
	Class<Type> getManagedType();

	List<Type> findByUserCreated(String username);

	Page<Type> findByUserCreated(String username, Pageable pageable);
}