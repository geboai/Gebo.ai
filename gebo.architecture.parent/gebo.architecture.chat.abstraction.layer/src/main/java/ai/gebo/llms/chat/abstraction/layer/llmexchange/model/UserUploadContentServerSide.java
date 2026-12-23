package ai.gebo.llms.chat.abstraction.layer.llmexchange.model;

import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

import ai.gebo.knlowledgebase.model.contents.UserUploadedContent;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

// the uploads of a user context
@CompoundIndex(name = "userContextCode", def = "{'userContextCode': 1}")
@Data
@Document
@EntityDescription(description = "A file a user uploaded into a chat, with where it is stored and whether it was ingested", entityCategory = UserUploadedContent.class)
public class UserUploadContentServerSide extends UserUploadedContent {
	public UserUploadContentServerSide() {
		this.setCode(UUID.randomUUID().toString());
	}
	@NotNull
	protected String relativeFilePath = null;
	protected String geboDocumentCode = null;
	protected String ingestedJsonPath=null;
	protected GObjectRef<GProjectEndpoint> publishedEndpoint = null;
	protected Boolean published = null;
	
	
}
