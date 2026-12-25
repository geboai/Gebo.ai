package ai.gebo.architecture.rag_threasholds_autotune.service.impl.model;

public class AutoTuneMatchRate {
	
	public String documentId = null;
	public Double distance = null;
	public Double rating = null;
	/** Whether the line of the model was in the form asked. */
	public boolean readable = false;
}