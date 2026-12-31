/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.atlassian.confluence.cloud.client;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.web.util.UriUtils;

import ai.gebo.atlassian.confluence.cloud.model.CloudConfluenceAttachmentItem;
import ai.gebo.confluence.cloud.client.api.AttachmentApi;
import ai.gebo.restintegration.abstraction.layer.GeboRestIntegrationException;
import lombok.AllArgsConstructor;

/**
 * The attachments of a Confluence Cloud site: their description, read with the REST API
 * v2, and their content, downloaded at the address the description gives.
 */
@AllArgsConstructor
public class CloudConfluenceAttachmentApi {
	/** Connection handler for Confluence Cloud API */
	protected final CloudConfluenceConnection api;

	/**
	 * Retrieve details of an attachment by its ID.
	 * 
	 * @param id the ID of the attachment.
	 * @return CloudConfluenceAttachmentItem containing attachment details.
	 * @throws GeboRestIntegrationException if an error occurs during retrieval.
	 */
	public CloudConfluenceAttachmentItem getAttachment(String id) throws GeboRestIntegrationException {
		return new CloudConfluenceV2Mapper(api).attachment(
				api.v2(client -> new AttachmentApi(client).getAttachmentById(id, null, null, null, null, null, null,
						null)));
	}

	/**
	 * Retrieve the content of an attachment by its title.
	 * 
	 * @param confluenceContentId the content ID in Confluence.
	 * @param attachmentTitle     the title of the attachment.
	 * @return InputStream of the attachment content.
	 * @throws GeboRestIntegrationException if an error occurs during retrieval.
	 */
	public InputStream getAttachmentContent(String confluenceContentId, String attachmentTitle)
			throws GeboRestIntegrationException {
		return getAttachmentContentByDownloadUrl("/download/attachments/" + confluenceContentId + "/"
				+ UriUtils.encodePathSegment(attachmentTitle, StandardCharsets.UTF_8));
	}

	/**
	 * Retrieve the content of an attachment at its download address, which Confluence
	 * gives under /wiki and already encoded.
	 * 
	 * @param downloadUrl the download address of the attachment
	 * @return InputStream of the attachment content.
	 * @throws GeboRestIntegrationException if an error occurs during retrieval.
	 */
	public InputStream getAttachmentContentByDownloadUrl(String downloadUrl) throws GeboRestIntegrationException {
		URI uri = URI.create(api.wikiUrl(downloadUrl));
		return new ByteArrayInputStream(api.restTemplate
				.exchange(uri, HttpMethod.GET, new HttpEntity<Void>(api.createHeaders()), byte[].class).getBody());
	}
}
