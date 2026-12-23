package ai.gebo.integration.content.handler;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.annotations.EntityDescription;


@EntityDescription(description = "The integration input system (no third-party product): external applications push documents to it through the integration REST API", entityCategory = GContentManagementSystem.class)
public class GIntegrationContentSystem extends GContentManagementSystem {

}
