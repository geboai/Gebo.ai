package ai.gebo.security.services.impl;

import ai.gebo.security.model.UserInfos;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.repository.UserRepositoryCustom;

@Service
public class UserRepositoryImpl implements UserRepositoryCustom {

	private final MongoTemplate mongoTemplate;

	@Autowired
	public UserRepositoryImpl(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	@Override
	public Page<UserInfos> findByQbe(EditableUser example, Pageable pageable) {
		Query query = buildQuery(example);

		long total = mongoTemplate.count(query, User.class);

		query.with(pageable);

		/*
		 * Opzionale: proietta solo i campi che servono a UserInfos. Questo riduce
		 * payload e mapping.
		 */
		query.fields().include("username").include("name").include("sourname").include("disabled").include("roles")
				.include("customInfos").include("email").include("oauth2RegistrationId").include("oauth2Subject");

		List<User> users = mongoTemplate.find(query, User.class);

		List<UserInfos> content = users.stream().map(UserInfos::of).toList();

		return new PageImpl<>(content, pageable, total);
	}

	private Query buildQuery(EditableUser example) {
		Query query = new Query();

		if (example == null) {
			return query;
		}

		List<Criteria> criteria = new ArrayList<>();

		addContainsIgnoreCase(criteria, "username", example.getUsername());
		addContainsIgnoreCase(criteria, "name", example.getName());
		addContainsIgnoreCase(criteria, "sourname", example.getSourname());
		addContainsIgnoreCase(criteria, "email", example.getEmail());

		/*
		 * Role: match esatto su elemento della lista roles.
		 *
		 * Se example.getRoles() contiene ["ADMIN"], MongoDB cerca documenti dove
		 * l'array roles contiene esattamente "ADMIN".
		 *
		 * Se contiene più ruoli, questa versione cerca utenti che abbiano almeno uno
		 * dei ruoli indicati.
		 */
		List<String> roles = normalizeRoles(example.getRoles());
		if (!roles.isEmpty()) {
			if (roles.size() == 1) {
				criteria.add(Criteria.where("roles").is(roles.get(0)));
			} else {
				criteria.add(Criteria.where("roles").in(roles));
			}
		}

		if (!criteria.isEmpty()) {
			query.addCriteria(new Criteria().andOperator(criteria.toArray(new Criteria[0])));
		}

		return query;
	}

	@Override
	public long countUsersOfOauth2Configuration(String oauth2RegistrationId, AuthProvider provider) {
		// Without an id there is no configuration to count for, and the query below
		// would read "the users that carry no id": every local user among them.
		if (isBlank(oauth2RegistrationId)) {
			return 0;
		}
		return mongoTemplate.count(usersOfOauth2ConfigurationQuery(oauth2RegistrationId, provider), User.class);
	}

	/**
	 * The users of an OAuth2 configuration, see
	 * {@link UserRepositoryCustom#countUsersOfOauth2Configuration}.
	 */
	static Query usersOfOauth2ConfigurationQuery(String oauth2RegistrationId, AuthProvider provider) {
		Criteria ofTheConfiguration = Criteria.where("oauth2RegistrationId").is(oauth2RegistrationId);
		if (provider == null) {
			return new Query(ofTheConfiguration);
		}
		// "No configuration id" is a field that is missing, null or empty: the users
		// created before the field existed have none at all, and null matches both a
		// missing field and a null one.
		Criteria unboundOfTheProvider = Criteria.where("provider").is(provider).and("oauth2RegistrationId")
				.in(null, "");
		return new Query(new Criteria().orOperator(ofTheConfiguration, unboundOfTheProvider));
	}

	private void addContainsIgnoreCase(List<Criteria> criteria, String field, String value) {
		if (isBlank(value)) {
			return;
		}

		String escaped = Pattern.quote(value.trim());

		/*
		 * Regex Mongo: .*test.* => sottostringa i => case-insensitive
		 */
		criteria.add(Criteria.where(field).regex(".*" + escaped + ".*", "i"));
	}

	private List<String> normalizeRoles(List<String> roles) {
		if (roles == null) {
			return List.of();
		}

		return roles.stream().filter(role -> !isBlank(role)).map(String::trim).distinct().toList();
	}

	private boolean isBlank(String value) {
		return value == null || value.trim().isEmpty();
	}
}