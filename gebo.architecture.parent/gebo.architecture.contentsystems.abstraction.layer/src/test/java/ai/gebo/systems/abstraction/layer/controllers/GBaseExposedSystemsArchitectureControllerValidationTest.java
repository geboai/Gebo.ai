/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.systems.abstraction.layer.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.security.services.IGSecurityAuditLoggerService;
import ai.gebo.security.services.IGSecurityAuditLoggerService.SecurityEvent;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.executable.ExecutableValidator;

/**
 * Pins that a controller built on {@link GBaseExposedSystemsArchitectureController}
 * can be method validated. Its endpoints override the protected helpers of
 * {@link GAbstractSystemsArchitectureController}, and Hibernate Validator refuses a
 * parameter constraint or a cascade (@Valid) declared on an overriding method
 * (HV000151): the whole controller's validation metadata failed to build, so every
 * method validated call on it answered 500 (the Pro e-mail systems controller could
 * not even list or create a system).
 */
class GBaseExposedSystemsArchitectureControllerValidationTest {

	private static final String BASE = "/api/admin/ExposedTestController/";

	/** A system type, as a concrete handler declares one. */
	public static class TestSystem extends GContentManagementSystem {
		private static final long serialVersionUID = 1L;
	}

	/** A data source type carrying a constraint, as the e-mail account does. */
	public static class ConstrainedEndpoint extends GProjectEndpoint {
		private static final long serialVersionUID = 1L;
		@NotNull
		private String required;

		public String getRequired() {
			return required;
		}

		public void setRequired(String required) {
			this.required = required;
		}
	}

	/**
	 * A concrete exposed controller. Like the Pro e-mail systems controller, it
	 * overrides an exposed endpoint with no annotation of its own.
	 */
	@RestController
	@RequestMapping("api/admin/ExposedTestController")
	static class ExposedTestController
			extends GBaseExposedSystemsArchitectureController<TestSystem, ConstrainedEndpoint> {

		ExposedTestController(IGPersistentObjectManager persistentObjectManager) {
			super(TestSystem.class, ConstrainedEndpoint.class, persistentObjectManager, null, null, null, null, null,
					null);
		}

		@Override
		public List<TestSystem> findSystemByQbe(TestSystem system) throws GeboPersistenceException {
			TestSystem declared = new TestSystem();
			declared.setCode("declared");
			List<TestSystem> returned = new ArrayList<>(List.of(declared));
			returned.addAll(super.findSystemByQbe(system));
			return returned;
		}
	}

	private IGPersistentObjectManager persistence;
	private ExposedTestController controller;
	private MockMvc mvc;

	@BeforeEach
	void setUp() throws Exception {
		persistence = mock(IGPersistentObjectManager.class);
		when(persistence.insert(any())).thenAnswer(invocation -> invocation.getArgument(0));
		controller = new ExposedTestController(persistence);
		controller.securityAuditLoggerService = mock(IGSecurityAuditLoggerService.class);
		when(controller.securityAuditLoggerService.newSecurityEvent()).thenReturn(mock(SecurityEvent.class));
		mvc = MockMvcBuilders.standaloneSetup(controller).build();
	}

	private static TestSystem system(String code) {
		TestSystem system = new TestSystem();
		system.setCode(code);
		return system;
	}

	@Test
	void theExposedEndpointsCanBeMethodValidated() throws Exception {
		try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
			ExecutableValidator executables = factory.getValidator().forExecutables();
			Method deleteSystem = ExposedTestController.class.getMethod("deleteSystem", GContentManagementSystem.class);
			Method insertSystem = ExposedTestController.class.getMethod("insertSystem", GContentManagementSystem.class);
			Method publishEndpoint = ExposedTestController.class.getMethod("publishEndpoint", GProjectEndpoint.class);

			assertTrue(executables.validateParameters(controller, deleteSystem, new Object[] { system("sys") })
					.isEmpty());
			assertTrue(executables.validateParameters(controller, insertSystem, new Object[] { system("sys") })
					.isEmpty());
			// the controller keeps its own parameter constraints where they override nothing
			assertEquals(1, executables.validateParameters(controller, publishEndpoint, new Object[] { null }).size());
		}
	}

	@Test
	void aSystemIsInsertedListedAndDeletedThroughTheEndpoints() throws Exception {
		mvc.perform(post(BASE + "insertSystem").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"sys\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.code").value("sys"));
		verify(persistence).insert(argThat(inserted -> inserted instanceof TestSystem
				&& "sys".equals(((TestSystem) inserted).getCode())));

		// answered by the subclass override, as the e-mail controller lists its declared systems
		mvc.perform(post(BASE + "findSystemByQbe").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$[0].code").value("declared"));

		mvc.perform(delete(BASE + "deleteSystem").contentType(MediaType.APPLICATION_JSON).content("{\"code\":\"sys\"}"))
				.andExpect(status().isOk());
		verify(persistence).delete(argThat(deleted -> deleted instanceof TestSystem
				&& "sys".equals(((TestSystem) deleted).getCode())));
	}

	@Test
	void aMissingOrInvalidBodyIsStillRefused() throws Exception {
		mvc.perform(delete(BASE + "deleteSystem").contentType(MediaType.APPLICATION_JSON))
				.andExpect(status().isBadRequest());
		mvc.perform(delete(BASE + "deleteSystem").contentType(MediaType.APPLICATION_JSON).content("null"))
				.andExpect(status().isBadRequest());
		mvc.perform(post(BASE + "insertSystem").contentType(MediaType.APPLICATION_JSON).content("null"))
				.andExpect(status().isBadRequest());
		verify(persistence, never()).delete(any());

		// the body is still validated: the data source misses a required field
		mvc.perform(post(BASE + "insertEndpoint").contentType(MediaType.APPLICATION_JSON)
				.content("{\"code\":\"source\"}")).andExpect(status().isBadRequest());
		mvc.perform(post(BASE + "publishEndpoint").contentType(MediaType.APPLICATION_JSON)
				.content("{\"code\":\"source\"}")).andExpect(status().isBadRequest());
		verify(persistence, never()).insert(any());
	}

	@Test
	void anExampleMissingRequiredFieldsIsAQueryNotAnInvalidBody() throws Exception {
		// the e-mail destination editor lists the accounts with an empty example
		mvc.perform(post(BASE + "findEndpointByQbe").contentType(MediaType.APPLICATION_JSON).content("{}"))
				.andExpect(status().isOk());
		verify(persistence).findByQbe(any(ConstrainedEndpoint.class));
	}
}
