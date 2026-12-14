/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collection;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ai.gebo.architecture.ai.model.ToolCallConfirmation;
import ai.gebo.architecture.ai.service.IGConfirmableToolCallback;
import ai.gebo.architecture.ai.service.IGExternalToolCallback;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.architecture.ai.model.ToolDataFlowTarget;
import ai.gebo.architecture.openapiclients.model.OpenApiOperation;
import ai.gebo.architecture.openapiclients.model.OpenApiServiceConfig;
import ai.gebo.architecture.openapiclients.repository.OpenApiServiceConfigRepository;
import ai.gebo.security.services.IGSecurityService;

/** The operations of the registered web services as tools: which, for whom, and where their data go. */
class OpenApiToolsSourceTest {
	private final OpenApiServiceConfigRepository repository = mock(OpenApiServiceConfigRepository.class);
	private final IGSecurityService security = mock(IGSecurityService.class);
	private final OpenApiOperationCaller caller = mock(OpenApiOperationCaller.class);
	private final OpenApiToolsSource source = new OpenApiToolsSource(repository, security, caller);
	private List<Integer> granted = List.of(1);

	@BeforeEach
	void grants() {
		when(security.filterCanDoAction(any(), anyBoolean(), any(AclGrantType[].class)))
				.thenAnswer(x -> ((Collection<?>) x.getArgument(0)).stream().filter(y -> {
					final List<Integer> aliases = ((IAclGrantedResource) y).getAclAliases();
					return aliases != null && aliases.stream().anyMatch(granted::contains);
				}).toList());
		final OpenApiServiceConfig service = new OpenApiServiceConfig();
		service.setCode("svc-1");
		service.setDescription("Orders");
		service.setBaseUrl("https://erp.example.com/v1");
		service.setSecretCode("key");
		service.setExportingPrefix("orders_");
		service.setAclAliases(List.of(1, 2));
		service.setOperations(List.of(operation("read", "Reads an order", true),
				operation("notChosen", "Deletes an order", null), operation("gone", "Was there", true),
				operation("wrong", "Cannot be called", true), operation("write", "Writes an order", true)));
		service.getOperations().get(2).setRemoved(true);
		service.getOperations().get(3).setNotUsableWhy("it is not described");
		service.getOperations().get(4).setAclInherited(false);
		service.getOperations().get(4).setAclAliases(List.of(2));
		when(repository.findAllWithTools()).thenReturn(List.of(service));
	}

	private static OpenApiOperation operation(String name, String description, Boolean exported) {
		final OpenApiOperation operation = new OpenApiOperation();
		operation.setName(name);
		operation.setMethod("GET");
		operation.setPath("/" + name);
		operation.setDescription(description);
		operation.setExported(exported);
		return operation;
	}

	private List<String> names() {
		return source.getToolCallbacks().stream().map(x -> x.getToolDefinition().name()).toList();
	}

	@Test
	void theOperationsChosenAreToolsForWhoMayUseThem() {
		assertEquals(List.of("orders_read"), names(), "the one with a list of its own is not for this user");
		granted = List.of(2);
		assertEquals(List.of("orders_read", "orders_write"), names());
		granted = List.of(3);
		assertEquals(List.of(), names());
	}

	@Test
	void theyReachOnlyTheAgentsTheyAreChosenFor() {
		assertTrue(source.isMountedOnlyWhenAsked());
	}

	@Test
	void theAdministratorReadsTheServiceAndTheCallAndTheModelWhatItDoes() {
		final var reference = source.getFullToolReferences().get(0);
		assertEquals("Reads an order", reference.getDescription());
		assertEquals("Orders: GET /read. Reads an order", reference.getUserUIfunctionDescription());
		repository.findAllWithTools().get(0).getOperations().get(0).setOwnDescription("Finds an order by its number");
		assertEquals("Finds an order by its number", source.getToolCallbacks().get(0).getToolDefinition().description());
	}

	@Test
	void theDataOfACallGoToTheService() {
		final ToolDataFlowTarget target = source.getDataFlowTargets("orders_read").get(0);
		assertEquals(ToolDataFlowTarget.Kind.WEB_SERVICE, target.kind());
		assertEquals("svc-1", target.reference());
		assertEquals("https://erp.example.com/v1", target.locator());
		assertEquals("key", target.secretReference());
		assertEquals(List.of(), source.getDataFlowTargets("another"));
	}

	@Test
	void anOperationThatNeedsItRunsOnlyWhenAPersonAllowedIt() {
		final OpenApiOperation read = repository.findAllWithTools().get(0).getOperations().get(0);
		read.setPath("/orders/{orderId}");
		read.setInputSchema("{\"type\":\"object\",\"properties\":{\"orderId\":"
				+ "{\"type\":\"string\",\"description\":\"The number of the order\"}}}");
		IGConfirmableToolCallback tool = assertInstanceOf(IGConfirmableToolCallback.class,
				source.getToolCallbacks().get(0));
		assertFalse(tool.isConfirmationNeeded(), "it only reads: called directly, when nobody says otherwise");

		read.setConfirmation(ToolCallConfirmation.AGENTS_WAIT);
		tool = (IGConfirmableToolCallback) source.getToolCallbacks().get(0);
		assertTrue(tool.isConfirmationNeeded());
		assertEquals(ToolCallConfirmation.AGENTS_WAIT, source.getFullToolReferences().get(0).getConfirmation(),
				"who chooses the tool is told");
		assertEquals(IGConfirmableToolCallback.NOT_CONFIRMED, tool.call("{\"orderId\":\"O-1\"}"));
		assertEquals(IGConfirmableToolCallback.NOT_CONFIRMED, tool.call("{\"orderId\":\"O-1\"}", null));
		// no call is made, and each refusal is in the security log
		verify(caller, never()).call(any(), any(), any(), any(), any());
		verify(caller, times(2)).refused(any(), any(), any(), any(), eq(IGExternalToolCallback.NOBODY_ASKED));
		// told by whoever asked a person and was refused
		((IGExternalToolCallback) tool).refused("{\"orderId\":\"O-1\"}", null, IGExternalToolCallback.REFUSED_BY_A_PERSON);
		verify(caller).refused(any(), any(), any(), any(), eq(IGExternalToolCallback.REFUSED_BY_A_PERSON));
		verify(caller, never()).call(any(), any(), any(), any(), any());
		assertEquals(
				List.of("Web service | Orders", "Operation | GET /orders/{orderId}",
						"Address | https://erp.example.com/v1/orders/{orderId}", "What it does | Reads an order",
						"orderId | O-1"),
				tool.attributesOf("{\"orderId\":\"O-1\"}").stream().map(x -> x.getAttribute() + " | " + x.getValue())
						.toList());
		assertEquals("The number of the order", tool.attributesOf("{\"orderId\":\"O-1\"}").get(4).getDescription());
	}
}
