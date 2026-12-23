package ai.gebo.llms.deepsearch.model;

import java.util.UUID;

import org.springframework.data.mongodb.core.index.HashIndexed;

import com.drew.lang.annotations.NotNull;

import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@EntityDescription(description = "The progress and outcome of a deep search")
public class DeepSearchResponse extends GBaseObject {
	private static final String DEEP_SEARCH_AGGREGATOR = "Deep search aggregator";
	@NotNull
	@HashIndexed
	String deepsearchCode = null;
	String processingModel = null;
	@NotNull
	String response = null;
	Boolean searchResultsEmpty = null;
	private double processPercentage = 0.0;

	public DeepSearchResponse() {
		this.setCode(UUID.randomUUID().toString());
	}

}
