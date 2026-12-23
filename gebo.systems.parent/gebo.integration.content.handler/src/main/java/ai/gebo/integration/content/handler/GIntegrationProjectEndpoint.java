package ai.gebo.integration.content.handler;

import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@Document
@EntityDescription(description = "Documents pushed by external applications through the integration API", entityCategory = GProjectEndpoint.class)
public class GIntegrationProjectEndpoint extends GProjectEndpoint {

	public GIntegrationProjectEndpoint() {

	}

	private List<String> allowedApplicationUsers = new ArrayList<>();
}
