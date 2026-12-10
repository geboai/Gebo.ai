/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.handler_resolver;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.handler_resolver.service.IGDataSourceToMessagingComponentResolverService;
import ai.gebo.architecture.handler_resolver.service.UnknownHandlerComponentException;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.microservices.topology.GeboDataSourceHandlerModules;
import ai.gebo.microservices.topology.GeboMicroservicesTopology;
import ai.gebo.model.base.GObjectRef;

/**
 * Resolves, in the microservices architecture, the messaging component that
 * starts the jobs of a data source: the {@code async-publishing-job-component} of
 * the module of the content handler that reads it. The data source is not read
 * (it is in the database of the handler's microservice): its class name, carried
 * by the reference, gives the handler module
 * ({@link GeboDataSourceHandlerModules}), and the topology must declare that
 * module's job launcher, or no message could be routed to it.
 */
public class TopologyDataSourceToMessagingComponentResolverService
		implements IGDataSourceToMessagingComponentResolverService {
	private static final Logger LOGGER = LoggerFactory
			.getLogger(TopologyDataSourceToMessagingComponentResolverService.class);
	private final GeboDataSourceHandlerModules handlerModules;
	private final GeboMicroservicesTopology topology;

	public TopologyDataSourceToMessagingComponentResolverService(GeboDataSourceHandlerModules handlerModules,
			GeboMicroservicesTopology topology) {
		this.handlerModules = handlerModules;
		this.topology = topology;
	}

	@Override
	public MessagingComponent retrieveOwnerComponent(GObjectRef<GProjectEndpoint> reference)
			throws UnknownHandlerComponentException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Begin retrieveOwnerComponent(" + reference + ")");
		}
		if (reference == null || reference.getClassName() == null) {
			throw new UnknownHandlerComponentException("No data source class given: " + reference);
		}
		final String module = handlerModules.moduleFor(reference.getClassName())
				.orElseThrow(() -> new UnknownHandlerComponentException("No handler module declared for the data source class "
						+ reference.getClassName() + " (gebo.microservices.topology.data-source-handler-modules)"));
		final List<String> systems = topology.messagingModuleToSystems().get(module);
		if (systems == null || !systems.contains(GStandardModulesConstraints.ASYNC_PUBLISHING_JOB_COMPONENT)) {
			throw new UnknownHandlerComponentException("The topology declares no "
					+ GStandardModulesConstraints.ASYNC_PUBLISHING_JOB_COMPONENT + " in the module " + module
					+ " of the data source class " + reference.getClassName());
		}
		final MessagingComponent component = new MessagingComponent(module,
				GStandardModulesConstraints.ASYNC_PUBLISHING_JOB_COMPONENT);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("End retrieveOwnerComponent(" + reference + ") => jobs started by " + module + "."
					+ GStandardModulesConstraints.ASYNC_PUBLISHING_JOB_COMPONENT + " of microservice "
					+ topology.messagingModuleToMicroservice().get(module));
		}
		return component;
	}
}
