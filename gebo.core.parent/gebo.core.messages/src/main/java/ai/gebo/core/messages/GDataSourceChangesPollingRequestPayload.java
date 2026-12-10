package ai.gebo.core.messages;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GDataSourceChangesPollingRequestPayload extends GBaseMessagePayload {
	public static enum TriggeredEvent {
		MODIFIED_CONTENT, NEW_CONTENT
	}
	
	@NotNull
	private GObjectRef<GProjectEndpoint> dataSource = null;
	@NotNull @NotEmpty
	private List<TriggeredEvent> triggeringEvents = new ArrayList<>();
	private Date minimumModificationTimestamp=null;
	@NotNull
	private String correlationId=null;
}
