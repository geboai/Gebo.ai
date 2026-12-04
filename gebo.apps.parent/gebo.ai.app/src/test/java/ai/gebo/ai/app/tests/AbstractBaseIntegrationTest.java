/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 


package ai.gebo.ai.app.tests;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import ai.gebo.security.services.IGSecurityService;
import ai.gebo.security.repository.UsersGroupRepository;
import ai.gebo.security.model.UsersGroup;
import ai.gebo.acl.AclGrantType;
import ai.gebo.architecture.integration.tests.AbstractGeboMonolithicIntegrationTestsWithFakeLLMS;
import ai.gebo.monolithic.app.Main;

/**
 * AI generated comments
 * AbstractBaseIntegrationTest serves as a base class for integration tests within the Gebo monolithic application.
 * It is designed to work with Spring Boot and makes use of testcontainers for MongoDB testing.
 */
@SpringBootTest(classes = Main.class)
public abstract class AbstractBaseIntegrationTest extends AbstractGeboMonolithicIntegrationTestsWithFakeLLMS {
	@Autowired
	private IGSecurityService aclTestSecurity;
	@Autowired
	private UsersGroupRepository aclTestGroups;

	// Paths to various test files used in the integration tests
	public static final String TEST_001_PDF_FILE = "TEST-CONTENTS-001/v4man.pdf";
	public static final String TEST_001_DOCX_FILE = "TEST-CONTENTS-001/demo.docx";
	public static final String TEST_001_ODT_FILE = "TEST-CONTENTS-001/file-sample_1MB.odt";
	public static final String TEST_001_DOC_FILE = "TEST-CONTENTS-001/file-sample_500kB.doc";
	public static final String TEST_001_XLS_FILE = "TEST-CONTENTS-001/file_example_XLS_5000.xls";
	public static final String TEST_001_XLSX_FILE = "TEST-CONTENTS-001/file_example_XLSX_5000.xlsx";
	public static final String TEST_001_ZIP_FILE = "TEST-CONTENTS-001/TEST-CONTENTS-001.zip";
	public static final String TEST_001_WRONG_FILE_FORMAT = "TEST-CONTENTS-001/wrong-file-format.pdf";

	// A list of all test files utilized in the integration testing scenarios
	public static final List<String> ALL_DATA_FILES = List.of(TEST_001_DOC_FILE, TEST_001_DOCX_FILE, TEST_001_ODT_FILE,
			TEST_001_PDF_FILE, TEST_001_WRONG_FILE_FORMAT, TEST_001_XLS_FILE, TEST_001_XLSX_FILE);

	/**
	 * Impersonates the platform admin user (inserted into the users Mongo
	 * collection by {@code createDefaultUser()} in the parent's
	 * {@code prepareEnvironment()}) for the duration of each test, so every
	 * gebo.ai.app test runs with an authenticated ADMIN+USER Spring Security
	 * context instead of an anonymous one.
	 */
	@BeforeEach
	public void impersonateAdminUser() {
		List<SimpleGrantedAuthority> authorities = ALL_ROLES.stream().map(SimpleGrantedAuthority::new).toList();
		Authentication authentication = new UsernamePasswordAuthenticationToken(DEFAULT_ALL_ROLES_USER, "NOPASSWORD",
				authorities);
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}

	@AfterEach
	public void clearImpersonatedAdminUser() {
		SecurityContextHolder.clearContext();
	}

	/** The user is in the directory: an ACL names only who exists. */
	protected void knownUser(String username) {
		if (getUser(username) == null) {
			createUser(username, List.of("USER"));
		}
	}

	/** The group is in the directory: an ACL names only who exists. */
	protected void knownGroup(String code) {
		if (!aclTestGroups.existsById(code)) {
			UsersGroup group = new UsersGroup();
			group.setCode(code);
			group.setDescription(code);
			aclTestGroups.save(group);
		}
	}

	/**
	 * The ACL granting the named users and groups, which are put in the directory
	 * when they are not there: what a test sets on a record to share it.
	 */
	protected List<Integer> aclOf(Collection<String> usernames, Collection<String> groupCodes,
			AclGrantType... grants) {
		if (usernames != null) {
			usernames.forEach(this::knownUser);
		}
		if (groupCodes != null) {
			groupCodes.forEach(this::knownGroup);
		}
		return aclTestSecurity.acl().aliasesFor(false, usernames, groupCodes, grants);
	}

}