package ai.gebo.knlowledgebase.model.contents;

import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;

import org.springframework.data.mongodb.core.index.HashIndexed;

import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@Document
@EntityDescription(description = "A value of a documents attribute that takes its values from a list")
public class GDocumentAttributeListValue extends GBaseObject {
	@HashIndexed
	private String documentAttributeTypeCode = null;
	private TranslatedAttribute multilanguageDescription = null;
	private Map<String, Object> customAttributes = new HashMap<>();
}
