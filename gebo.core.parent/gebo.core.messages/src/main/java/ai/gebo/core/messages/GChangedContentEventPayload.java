package ai.gebo.core.messages;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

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
	private GChangedContentElement eventData;	

	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	public static class GChangedContentElement<T extends GAbstractVirtualFilesystemObject> {
		private ChangedEventType eventType;
		private T content;
		private List<GChangedContentElement> childs;
		private Date changeDate;

		public boolean isDocumentReference() {
			return content instanceof GDocumentReference;
		}

		public boolean isVirtualFolder() {
			return content instanceof GVirtualFolder;
		}

		public final static GChangedContentElement<GDocumentReference> of(GDocumentReference document,
				ChangedEventType eventType, Date changeDate) {
			return new GChangedContentElement<GDocumentReference>(eventType, document, List.of(), changeDate);
		}

		public final static GChangedContentElement<GVirtualFolder> ofHierarchyRoot(GVirtualFolder folder,
				GDocumentReference rootDocument, ChangedEventType eventType, Date changeDate) {

			GChangedContentElement<GVirtualFolder> virtualFolderEvent = new GChangedContentElement<GVirtualFolder>(
					eventType, folder, new ArrayList<>(), changeDate);
			virtualFolderEvent.getChilds().add(of(rootDocument, eventType, changeDate));
			return virtualFolderEvent;
		}
	}
}
