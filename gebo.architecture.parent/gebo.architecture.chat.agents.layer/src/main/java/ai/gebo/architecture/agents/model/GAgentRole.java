package ai.gebo.architecture.agents.model;

import java.util.List;

import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@EntityDescription(description = "An agent role: what an agent with this role does and which agent services can play it")
public class GAgentRole extends GBaseObject {
	@NotNull
	private String longExplanation = null;
	private List<String> agentServiceIds = null;
}
