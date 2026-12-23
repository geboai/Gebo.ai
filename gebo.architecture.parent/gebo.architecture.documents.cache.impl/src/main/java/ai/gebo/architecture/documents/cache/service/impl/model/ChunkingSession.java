package ai.gebo.architecture.documents.cache.service.impl.model;

import java.util.Date;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.model.base.GBaseObject;
import lombok.Data;
import ai.gebo.model.annotations.EntityDescription;

/**
 * A chunking session: the chunks a procedure (an ingestion job, a tool call, a search)
 * makes and reads, under its unique reference ("job:&lt;id&gt;", ...).
 */
@Document
@Data
@EntityDescription(description = "A chunking session: the chunks one procedure (an ingestion job, a tool call, a search) makes and reads")
public class ChunkingSession extends GBaseObject {
	// its unique index is the one ChunkCacheIndexes creates
	String chunkingReference = null;
	Boolean canBeDeleted = null;
	/**
	 * When the session was disposed, null while it lives. A disposed session keeps its
	 * records for the retention (see CacheOrphansCleanupConfig): a late read produces its
	 * chunks again, a late chunking still records into it; its chunk files go after the
	 * grace period, unless a living session names them.
	 */
	Date logicalDeletionTimestamp = null;

	/** Whether the session was disposed. */
	public boolean disposed() {
		return logicalDeletionTimestamp != null;
	}
}
