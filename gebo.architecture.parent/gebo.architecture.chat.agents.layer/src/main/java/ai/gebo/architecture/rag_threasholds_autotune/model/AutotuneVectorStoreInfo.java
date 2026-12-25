package ai.gebo.architecture.rag_threasholds_autotune.model;

import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

@Data
@EntityDescription(description = "A vector store with the result of its similarity thresholds autotune")
public class AutotuneVectorStoreInfo extends GBaseObject {
	private ThreasholdAutotuneProcessResult autotuneResult = null;

	public AutotuneVectorStoreInfo() {

	}

	public AutotuneVectorStoreInfo(GBaseObject o) {
		super(o);

	}

}
