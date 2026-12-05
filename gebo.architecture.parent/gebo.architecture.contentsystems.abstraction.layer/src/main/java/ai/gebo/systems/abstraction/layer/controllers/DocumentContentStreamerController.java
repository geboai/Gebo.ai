package ai.gebo.systems.abstraction.layer.controllers;

import ai.gebo.security.services.IGSecurityService;
import ai.gebo.architecture.search.service.ISearchResultAccessCheck;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.ObjectProvider;
import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import java.io.IOException;

import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ai.gebo.architecture.documents.access.DocumentContentStreamerException;
import ai.gebo.architecture.documents.access.IGDocumentContentStreamer;
import ai.gebo.architecture.documents.access.StreamingPurpose;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;
import ai.gebo.model.base.TypedInputStream;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@RestController
@PreAuthorize("hasAnyRole('ADMIN','USER','APPLICATION')")
@RequestMapping("api/users/DocumentContentStreamerController")
@AllArgsConstructor
public class DocumentContentStreamerController {
	private static final Logger LOGGER = LoggerFactory.getLogger(DocumentContentStreamerController.class);
	private final IGDocumentContentStreamer streamer;
	private final IGSecurityService securityService;
	private final IGPersistentObjectManager persistentObjectManager;
	private final ObjectProvider<ISearchResultAccessCheck> searchResultAccessCheck;

	@Data
	public static class GDocumentReferenceStreamRequest {
		@NotNull
		public StreamingPurpose streamingPurpose;
		@NotNull
		public GDocumentReference reference;
	}

	@Data
	public static class SearchResultStreamRequest {
		@NotNull
		public StreamingPurpose streamingPurpose;
		@NotNull
		public SearchResult reference;
	}

	@PostMapping(value = "streamDocumentReference", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
	public ResponseEntity<Resource> streamDocumentReference(@RequestBody GDocumentReferenceStreamRequest document)
			throws DocumentContentStreamerException, IOException {
		final GDocumentReference readable = readable(document.reference);
		if (readable == null) {
			return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
		}
		TypedInputStream tis = streamer.streamContent(document.streamingPurpose, readable);
		if (tis == null || tis.getInputStream() == null) {
			return ResponseEntity.noContent().build();
		}
		MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
		if (tis.getContentType() != null) {

			contentType = MediaType.parseMediaType(tis.getContentType());

		}
		ResponseEntity.BodyBuilder builder = ResponseEntity.ok().contentType(contentType);
		if (tis.getExtension() != null) {
			builder.header("X-Gebo-Content-Extension", tis.getExtension());
		}
		return builder.body(new InputStreamResource(tis.getInputStream()));

	}

	/**
	 * The reference to stream for the current user, null when they may not read
	 * it. Who reads every content (an administrator, a user a product lets bypass
	 * the ACL) streams what was sent, as before. Anyone
	 * else streams the stored document of that code, and only if its ACL lets them
	 * read it: neither the ACL nor the location a client sends are trusted.
	 */
	private GDocumentReference readable(GDocumentReference sent) {
		if (!securityService.isContentAclEnforced()) {
			LOGGER.debug("Document streaming: the caller reads every content");
			return sent;
		}
		final String code = sent != null ? sent.getCode() : null;
		GDocumentReference stored = null;
		try {
			stored = code != null ? persistentObjectManager.findById(GDocumentReference.class, code) : null;
		} catch (GeboPersistenceException e) {
			LOGGER.warn("Document streaming: the document " + code + " could not be looked up", e);
		}
		final boolean readable = stored != null && securityService.isCanReadContent(stored);
		LOGGER.debug("Document streaming: document {} stored: {}, readable by the current user: {}", code,
				stored != null, readable);
		return readable ? stored : null;
	}

	@PostMapping(value = "streamSearchResult", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
	public ResponseEntity<Resource> streamSearchResult(@RequestBody SearchResultStreamRequest document)
			throws DocumentContentStreamerException, IOException {
		// the content of a result is read by who may search the source it comes from
		if (securityService.isContentAclEnforced()) {
			final ISearchResultAccessCheck check = searchResultAccessCheck.getIfAvailable();
			final boolean readable = check != null && check.isReadableByCurrentUser(document.reference);
			LOGGER.debug("Search result streaming: access check available: {}, readable by the current user: {}",
					check != null, readable);
			if (!readable) {
				return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
			}
		}
		TypedInputStream tis = streamer.streamContent(document.streamingPurpose, document.reference);
		if (tis == null || tis.getInputStream() == null) {
			return ResponseEntity.noContent().build();
		}
		MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
		if (tis.getContentType() != null) {

			contentType = MediaType.parseMediaType(tis.getContentType());

		}
		ResponseEntity.BodyBuilder builder = ResponseEntity.ok().contentType(contentType);
		if (tis.getExtension() != null) {
			builder.header("X-Gebo-Content-Extension", tis.getExtension());
		}
		return builder.body(new InputStreamResource(tis.getInputStream()));

	}
}
