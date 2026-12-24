package ai.gebo.architecture.fastsetup.system.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Scope;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.fastsetup.system.configuration.SystemInitializationAdminConfiguration;
import ai.gebo.knlowledgebase.model.licence.GeboLicence;
import ai.gebo.knlowledgebase.model.licence.GeboLicence.GeboLicenceType;
import ai.gebo.knowledgebase.repositories.GeboLicenceRepository;
import ai.gebo.security.model.AuthProvider;
import ai.gebo.security.model.EditableUser;
import ai.gebo.security.repository.UserRepository;
import ai.gebo.security.services.IGUsersAdminService;

@Component
@Scope("singleton")
public class SystemInitializationAdminService {
	private final SystemInitializationAdminConfiguration configuration;
	// The single way a user is created: the password secret, the user row, its ACL
	// aliases and the audit event, as for an admin created by the setup wizard
	private final IGUsersAdminService usersAdminService;
	private final UserRepository userRepository;
	private final GeboLicenceRepository licenceRepository;
	private final static Logger LOGGER = LoggerFactory.getLogger(SystemInitializationAdminService.class);

	public SystemInitializationAdminService(
			@Autowired(required = false) SystemInitializationAdminConfiguration configuration,
			IGUsersAdminService usersAdminService, UserRepository userRepository,
			GeboLicenceRepository licenceRepository) {
		this.configuration = configuration;
		this.usersAdminService = usersAdminService;
		this.userRepository = userRepository;
		this.licenceRepository = licenceRepository;
	}

	@Scheduled(initialDelay = 20000)
	public void onTick() {
		// if not yet configured interactiverly
		if (configuration != null && configuration.getAdminUsername() != null
				&& configuration.getAdminPassword() != null && configuration.getAdminUsername().contains("@")
				&& this.userRepository.count() == 0 && this.licenceRepository.count() == 0) {
			LOGGER.info("Creating system admin user");
			try {
				EditableUser user = new EditableUser();
				user.setAuthProvider(AuthProvider.local);
				user.setUsername(configuration.getAdminUsername());
				user.setRoles(List.of("USER", "ADMIN"));
				user.setDisabled(false);
				// Through the users service, as every user: it writes the password secret
				// before the row (a secret with no user is inert, an admin row with no
				// password an account nobody can sign in as - and this is the only account
				// there is), and registers the user's ACL aliases: every user has them
				final EditableUser created = usersAdminService.insertUser(user, configuration.getAdminPassword());
				if (LOGGER.isDebugEnabled()) {
					LOGGER.debug("System admin user " + created.getUsername() + " created with its ACL aliases");
				}
				GeboLicence geboLicence = new GeboLicence();
				geboLicence.setCode("ConfigLicence");
				geboLicence.setAgreedLicence("Silent registration");
				geboLicence.setLicenceType(GeboLicenceType.COMMON);
				geboLicence.setSignerUser(created.getUsername());
				licenceRepository.insert(geboLicence);
			} catch (Throwable e) {
				LOGGER.error("Error in admin account creation", e);
			}
		}
	}

}
