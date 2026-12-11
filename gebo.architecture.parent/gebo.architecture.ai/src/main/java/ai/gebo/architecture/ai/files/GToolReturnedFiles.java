/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
package ai.gebo.architecture.ai.files;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.beans.factory.ObjectProvider;

import ai.gebo.architecture.ai.service.ToolCallbackDeclarationUtil;

/**
 * The files an external tool returns - a picture, a recording, a document - beside
 * the text its result is: each is kept in the conversation the tool was called for,
 * and the result says where it is, so that it is not lost. The user finds it among
 * the conversation's files, the tools working on files open it, and a model that
 * takes such files sees it on the next request.
 */
public final class GToolReturnedFiles {
	private static final Logger LOGGER = LoggerFactory.getLogger(GToolReturnedFiles.class);

	private GToolReturnedFiles() {
	}

	/**
	 * Keeps a file a tool returned and gives what the result says of it. When it
	 * cannot be kept - no conversation, no store - the result says its kind and type
	 * only.
	 *
	 * @param kind     what it is, for the result: image, audio, file
	 * @param name     its name
	 * @param mimeType its type, null when not known
	 * @param tool     the tool that returned it, for the log
	 * @param store    where the files of the conversations are kept, absent outside a
	 *                 chat application
	 */
	public static String keep(String kind, String name, String mimeType, byte[] data, String tool, ToolContext context,
			ObjectProvider<IGConversationGeneratedFilesStore> store) {
		final String described = describe(kind, mimeType);
		// the model looks at it right after this round of tool calls, when it takes such files
		final boolean shown = Boolean.TRUE.equals(IGToolShownFiles.show(context, name, mimeType, data));
		final String seen = shown ? "; it is shown to you in the next message" : "";
		final String notKept = shown ? described.substring(0, described.length() - 1) + seen + "]" : described;
		final String session = ToolCallbackDeclarationUtil.chatSessionCode(context);
		final IGConversationGeneratedFilesStore files = store != null ? store.getIfAvailable() : null;
		if (session == null || files == null) {
			return notKept;
		}
		try {
			final GLibraryFile file = files.store(session, name, mimeType, data);
			IGConversationFilesKeeper.report(context, file);
			return "[" + kind + " kept in this conversation as " + file.location() + ":" + file.path() + " ("
					+ file.contentType() + ", " + file.size() + " bytes)" + seen + "]";
		} catch (Exception e) {
			LOGGER.error("The " + kind + " returned by the tool '" + tool + "' cannot be kept in session " + session, e);
			return notKept;
		}
	}

	/** What a result says of a file that is not kept: its kind and its type. */
	public static String describe(String kind, String mimeType) {
		return "[" + kind + (mimeType != null ? " " + mimeType : "") + " content]";
	}
}
