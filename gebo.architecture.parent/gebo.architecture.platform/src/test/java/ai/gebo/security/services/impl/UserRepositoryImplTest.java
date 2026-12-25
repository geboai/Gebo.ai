package ai.gebo.security.services.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.repository.query.parser.PartTree;

import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.model.User;
import ai.gebo.security.repository.UserRepository;

/**
 * The two queries on users that are written by hand: how many users an OAuth2
 * configuration has, and the search of the users list.
 */
class UserRepositoryImplTest {

    private MongoTemplate mongoTemplate;
    private UserRepositoryImpl repository;

    @BeforeEach
    void setUp() {
        mongoTemplate = mock(MongoTemplate.class);
        repository = new UserRepositoryImpl(mongoTemplate);
    }

    private Query counted() {
        ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).count(query.capture(), eq(User.class));
        return query.getValue();
    }

    /**
     * The users of a login configuration: the ones that carry its id, and the ones of
     * its provider that carry none yet. "None" is a missing field for the users
     * stored before the field existed, which a comparison with null matches too.
     */
    @Test
    void theUsersOfAConfigurationAreItsOwnAndTheUnboundOnesOfItsProvider() {
        when(mongoTemplate.count(any(Query.class), eq(User.class))).thenReturn(4L);

        long users = repository.countUsersOfOauth2Configuration("keycloak-company", AuthProvider.keycloak);

        assertThat(users).isEqualTo(4);
        Document query = counted().getQueryObject();
        @SuppressWarnings("unchecked")
        List<Document> either = (List<Document>) query.get("$or");
        assertThat(either).hasSize(2);
        assertThat(either.get(0)).isEqualTo(new Document("oauth2RegistrationId", "keycloak-company"));
        assertThat(either.get(1).get("provider")).isEqualTo(AuthProvider.keycloak);
        assertThat(either.get(1).get("oauth2RegistrationId", Document.class).getList("$in", Object.class))
                .containsExactly(null, "");
    }

    /** Without a provider, only the users that carry the id: no other is its own. */
    @Test
    void withoutAProviderOnlyTheUsersThatCarryTheIdAreCounted() {
        repository.countUsersOfOauth2Configuration("keycloak-connector", null);

        assertThat(counted().getQueryObject()).isEqualTo(new Document("oauth2RegistrationId", "keycloak-connector"));
    }

    /**
     * No id is no configuration. Asked all the same, the query would read "the users
     * that carry no id", every local user among them.
     */
    @Test
    void withoutAnIdNobodyIsCounted() {
        assertThat(repository.countUsersOfOauth2Configuration(null, AuthProvider.keycloak)).isZero();
        assertThat(repository.countUsersOfOauth2Configuration("  ", null)).isZero();

        verify(mongoTemplate, never()).count(any(Query.class), eq(User.class));
    }

    /**
     * The users list is searched by e-mail too, as by username, name and surname: a
     * part of it, in any case. And what it reads of each user includes the three
     * fields the list and the form show.
     */
    @Test
    void theUsersSearchLooksInTheEmailToo() {
        EditableUser example = new EditableUser();
        example.setEmail("Example.com");

        repository.findByQbe(example, PageRequest.of(0, 10));

        ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(query.capture(), eq(User.class));
        String filter = query.getValue().getQueryObject().toJson();
        assertThat(filter).contains("\"email\"").contains("Example.com");
        assertThat(query.getValue().getFieldsObject().keySet()).contains("email", "oauth2RegistrationId",
                "oauth2Subject", "username");
    }

    /**
     * The lookups by permanent id and by e-mail are queries Spring Data derives from
     * the names of the repository methods, and it does so when the application
     * starts: a name that does not read as the fields of a user would stop it there.
     * Each of them is parsed here as Spring Data parses it.
     */
    @Test
    void theDerivedLookupsReadAsFieldsOfTheUser() throws Exception {
        PartTree bySubject = new PartTree(UserRepository.class
                .getMethod("findByOauth2RegistrationIdAndOauth2Subject", String.class, String.class).getName(),
                User.class);
        PartTree byEmail = new PartTree(UserRepository.class.getMethod("findByEmail", String.class).getName(),
                User.class);
        PartTree byEmailOfAConfiguration = new PartTree(UserRepository.class
                .getMethod("findByEmailAndOauth2RegistrationId", String.class, String.class).getName(), User.class);

        assertThat(bySubject.getParts().map(part -> part.getProperty().toDotPath()).toList())
                .containsExactly("oauth2RegistrationId", "oauth2Subject");
        assertThat(byEmail.getParts().map(part -> part.getProperty().toDotPath()).toList()).containsExactly("email");
        assertThat(byEmailOfAConfiguration.getParts().map(part -> part.getProperty().toDotPath()).toList())
                .containsExactly("email", "oauth2RegistrationId");
    }

    /** No e-mail in the search is no condition on it: every user is still found. */
    @Test
    void aSearchWithoutAnEmailDoesNotFilterOnIt() {
        EditableUser example = new EditableUser();
        example.setUsername("jdoe");

        repository.findByQbe(example, PageRequest.of(0, 10));

        ArgumentCaptor<Query> query = ArgumentCaptor.forClass(Query.class);
        verify(mongoTemplate).find(query.capture(), eq(User.class));
        assertThat(query.getValue().getQueryObject().toJson()).doesNotContain("email").contains("username");
    }
}
