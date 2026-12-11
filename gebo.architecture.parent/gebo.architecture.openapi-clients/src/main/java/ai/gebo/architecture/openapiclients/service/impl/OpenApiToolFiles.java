/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.io.InputStream;
import java.util.List;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.ai.files.GLibraryFile;
import ai.gebo.architecture.ai.files.GLibraryFileContent;
import ai.gebo.architecture.ai.files.GToolReturnedFiles;
import ai.gebo.architecture.ai.files.IGAILibraryFilesService;
import ai.gebo.architecture.ai.files.IGConversationGeneratedFilesStore;
import ai.gebo.architecture.ai.files.IGFilesLocation;
import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;
import lombok.AllArgsConstructor;

/**
 * The files of the conversation a tool is called for: the ones a call sends to the
 * web service, and the ones the service answers with. Outside a chat application
 * there are none.
 */
@Component
@AllArgsConstructor
class OpenApiToolFiles {
	private final ObjectProvider<IGAILibraryFilesService> libraries;
	private final ObjectProvider<IGConversationGeneratedFilesStore> generated;

	/**
	 * Reads the file an argument names, as location:path; without a location, in the
	 * first place of the conversation that has it.
	 */
	OpenApiRequest.SentFile read(String where, ToolContext context) throws Exception {
		final String session = ToolCallbackDeclarationUtil.chatSessionCode(context);
		final IGAILibraryFilesService files = libraries.getIfAvailable();
		if (session == null || files == null) {
			throw new IllegalArgumentException(
					"the file " + where + " cannot be read: the tool is not called in a conversation");
		}
		final List<IGFilesLocation> locations = files.locationsOf(session);
		final String given = where.trim();
		final int colon = given.indexOf(':');
		final IGFilesLocation named = colon > 0
				? locations.stream().filter(x -> given.substring(0, colon).equals(x.getId())).findFirst().orElse(null)
				: null;
		final String path = named != null ? given.substring(colon + 1) : given;
		for (IGFilesLocation location : named != null ? List.of(named) : locations) {
			final GLibraryFile file = location.describe(path);
			if (file == null) {
				continue;
			}
			final GLibraryFileContent content = location.read(path);
			try (InputStream stream = content.content().getInputStream()) {
				final String name = file.path().substring(file.path().lastIndexOf('/') + 1);
				return new OpenApiRequest.SentFile(name,
						file.contentType() != null ? file.contentType() : "application/octet-stream",
						stream.readAllBytes());
			}
		}
		throw new IllegalArgumentException("there is no file " + where + " in this conversation: its files are in "
				+ String.join(", ", locations.stream().map(IGFilesLocation::getId).toList()));
	}

	/** Keeps a file the service answered with, and gives what the result says of it. */
	String keep(String name, String contentType, byte[] content, String tool, ToolContext context) {
		final String kind = contentType != null && contentType.startsWith("image/") ? "image"
				: contentType != null && contentType.startsWith("audio/") ? "audio" : "file";
		return GToolReturnedFiles.keep(kind, name, contentType, content, tool, context, generated);
	}

	/** Whether what is kept stays somewhere: in a conversation, where its files are. */
	boolean canKeep(ToolContext context) {
		return ToolCallbackDeclarationUtil.chatSessionCode(context) != null && generated.getIfAvailable() != null;
	}
}
