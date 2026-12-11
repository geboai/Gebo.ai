package ai.gebo.core.messages;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import ai.gebo.application.messaging.model.GBaseMessagePayload;
import ai.gebo.knlowledgebase.model.contents.GAbstractVirtualFilesystemObject;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.knlowledgebase.model.contents.GVirtualFolder;
import ai.gebo.knlowledgebase.model.projects.GProjectEndpoint;
import ai.gebo.model.base.GObjectRef;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class GChangedContentEventPayload extends GBaseMessagePayload {
	public static enum ChangedEventType {
		MODIFIED, NEW_ELEMENT, DELETED
	}
	private GObjectRef<GProjectEndpoint> dataSource;
	private String correlationId;
	/**
	 * The check job that found the change: the changes of a poll all carry the same one,
	 * and a {@link GChangesCheckEndedPayload} with it follows the last of them.
	 */
	private String jobId;
	private GChangedContentElement eventData;	

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class GChangedContentElement<T extends GAbstractVirtualFilesystemObject> {
		private ChangedEventType eventType;
		/** Written with its kind: the receiver may be in another process. */
		@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "contentKind")
		@JsonSubTypes({ @JsonSubTypes.Type(value = GDocumentReference.class, name = "document"),
				@JsonSubTypes.Type(value = GVirtualFolder.class, name = "folder") })
		private T content;
		private List<GChangedContentElement> childs;
		private Date changeDate;
		/**
		 * The code of the document the content is a child of (the ticket, the page, the
		 * e-mail an attachment belongs to), null when it is a child of none. A document
		 * with childs is notified for its own changes, each child for its own.
		 */
		private String parentDocumentCode;

		@JsonIgnore
		public boolean isDocumentReference() {
			return content instanceof GDocumentReference;
		}

		@JsonIgnore
		public boolean isVirtualFolder() {
			return content instanceof GVirtualFolder;
		}

		public final static GChangedContentElement<GDocumentReference> of(GDocumentReference document,
				ChangedEventType eventType, Date changeDate) {
			return new GChangedContentElement<GDocumentReference>(eventType, document, List.of(), changeDate,
					document.getParentDocumentCode());
		}

		public final static GChangedContentElement<GVirtualFolder> ofHierarchyRoot(GVirtualFolder folder,
				GDocumentReference rootDocument, ChangedEventType eventType, Date changeDate) {

			GChangedContentElement<GVirtualFolder> virtualFolderEvent = new GChangedContentElement<GVirtualFolder>(
					eventType, folder, new ArrayList<>(), changeDate, null);
			virtualFolderEvent.getChilds().add(of(rootDocument, eventType, changeDate));
			return virtualFolderEvent;
		}
	}
}
