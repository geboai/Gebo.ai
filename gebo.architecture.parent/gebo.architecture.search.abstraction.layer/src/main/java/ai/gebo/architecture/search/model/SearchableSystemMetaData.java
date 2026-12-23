package ai.gebo.architecture.search.model;

import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@EntityDescription(description = "The description of a searchable system: its configuration reference and system type")
public class SearchableSystemMetaData<SystemConfigurationReference, SystemType> extends GBaseObject {
	private SystemConfigurationReference systemConfigurationReference = null;
	private SystemType systemType = null;

}
