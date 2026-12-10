/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.handler_resolver;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService.MessagingComponent;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.microservices.handler_resolver.config.GeboDataSourceResolverAutoConfiguration;
import ai.gebo.microservices.topology.GeboDataSourceHandlerModules;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;
import ai.gebo.microservices.topology.GeboStandardMicroservices;
import ai.gebo.microservices.topology.config.GeboMicroservicesTopologyAutoConfiguration;
import ai.gebo.model.base.GObjectRef;

/**
 * The jobs of a data source are started by the job launcher of its handler's
 * module, found from the class of the data source and the topology alone.
 */
class TopologyDataSourceToMessagingComponentResolverServiceTest {

	private static final String REDMINE_ENDPOINT = "ai.gebo.redmine.handler.GRedmineProjectEndpoint";

	private static GObjectRef<GProjectEndpoint> dataSource(String className) {
		GObjectRef<GProjectEndpoint> reference = new GObjectRef<GProjectEndpoint>();
		reference.setClassName(className);
		reference.setCode("ds1");
		return reference;
	}

	private static TopologyDataSourceToMessagingComponentResolverService resolver(Map<String, String> modules) {
		return new TopologyDataSourceToMessagingComponentResolverService(new GeboDataSourceHandlerModules(modules),
				GeboMicroservicesTopology.defaults());
	}

	@Test
	void aDataSourceIsStartedByTheJobLauncherOfItsHandlerModule() throws Exception {
		MessagingComponent component = resolver(GeboStandardMicroservices.DEFAULT_DATA_SOURCE_HANDLER_MODULES)
				.retrieveOwnerComponent(dataSource(REDMINE_ENDPOINT));

		assertThat(component.getMessagingModuleId()).isEqualTo(GStandardModulesConstraints.REDMINE_MODULE);
		assertThat(component.getMessagingComponentId())
				.isEqualTo(GStandardModulesConstraints.ASYNC_PUBLISHING_JOB_COMPONENT);
	}

	@Test
	void everyDefaultHandlerModuleHasAJobLauncherInTheDefaultTopology() throws Exception {
		TopologyDataSourceToMessagingComponentResolverService resolver = resolver(
				GeboStandardMicroservices.DEFAULT_DATA_SOURCE_HANDLER_MODULES);
		for (Map.Entry<String, String> entry : GeboStandardMicroservices.DEFAULT_DATA_SOURCE_HANDLER_MODULES
				.entrySet()) {
			assertThat(resolver.retrieveOwnerComponent(dataSource(entry.getKey())).getMessagingModuleId())
					.isEqualTo(entry.getValue());
		}
	}

	@Test
	void aDataSourceClassWithNoDeclaredModuleIsUnknown() {
		assertThatThrownBy(() -> resolver(GeboStandardMicroservices.DEFAULT_DATA_SOURCE_HANDLER_MODULES)
				.retrieveOwnerComponent(dataSource("com.example.UnknownEndpoint")))
				.isInstanceOf(UnknownHandlerComponentException.class).hasMessageContaining("com.example.UnknownEndpoint");
	}

	@Test
	void aModuleWithoutAJobLauncherInTheTopologyIsUnknown() {
		assertThatThrownBy(() -> resolver(Map.of(REDMINE_ENDPOINT, GStandardModulesConstraints.TOKENIZER_MODULE))
				.retrieveOwnerComponent(dataSource(REDMINE_ENDPOINT)))
				.isInstanceOf(UnknownHandlerComponentException.class)
				.hasMessageContaining(GStandardModulesConstraints.TOKENIZER_MODULE);
	}

	@Test
	void noReferenceOrNoClassIsUnknown() {
		TopologyDataSourceToMessagingComponentResolverService resolver = resolver(
				GeboStandardMicroservices.DEFAULT_DATA_SOURCE_HANDLER_MODULES);
		assertThatThrownBy(() -> resolver.retrieveOwnerComponent(null))
				.isInstanceOf(UnknownHandlerComponentException.class);
		assertThatThrownBy(() -> resolver.retrieveOwnerComponent(dataSource(null)))
				.isInstanceOf(UnknownHandlerComponentException.class);
	}

	@Test
	void aDeploymentAddsOrMovesADataSourceClassByConfiguration() {
		new ApplicationContextRunner()
				.withConfiguration(AutoConfigurations.of(GeboMicroservicesTopologyAutoConfiguration.class,
						GeboDataSourceResolverAutoConfiguration.class))
				.withPropertyValues(
						"gebo.microservices.topology.data-source-handler-modules[com.example.MyEndpoint]="
								+ GStandardModulesConstraints.GLPI_MODULE)
				.run(context -> {
					IGDataSourceToMessagingComponentResolverService resolver = context
							.getBean(IGDataSourceToMessagingComponentResolverService.class);
					assertThat(resolver.retrieveOwnerComponent(dataSource("com.example.MyEndpoint"))
							.getMessagingModuleId()).isEqualTo(GStandardModulesConstraints.GLPI_MODULE);
					assertThat(resolver.retrieveOwnerComponent(dataSource(REDMINE_ENDPOINT)).getMessagingModuleId())
							.isEqualTo(GStandardModulesConstraints.REDMINE_MODULE);
				});
	}
}
