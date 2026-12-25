/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.security.controller;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import ai.gebo.acl.AclDecoding;
import ai.gebo.acl.AclGrantType;
import ai.gebo.acl.GAclEntry;
import ai.gebo.acl.IAclGrantedAccess;
import ai.gebo.acl.IGAclCodec;
import jakarta.validation.constraints.NotNull;

/**
 * The ACL in clear, for the editors.
 * <p>
 * Every secured record carries its ACL as alias numbers ({@code aclAliases}),
 * the only form that is stored and travels with the record. An editor shows and
 * changes who is granted what: it asks here what the numbers of a record (or of
 * its parent, to propose them for a new child) stand for, and which numbers
 * stand for the entries it was given, then writes those numbers in the record
 * it saves.
 * </p>
 */
@RestController
@PreAuthorize("hasAnyRole('USER','ADMIN')")
@RequestMapping("/api/users/AclEntriesController")
public class AclEntriesController {
	private static final Logger LOGGER = LoggerFactory.getLogger(AclEntriesController.class);
	private final IGAclCodec codec;

	public AclEntriesController(IGAclCodec codec) {
		this.codec = codec;
	}

	/** Who an entry is for. */
	public static enum AclPrincipalKind {
		/** Every user of the installation. */
		EVERYONE,
		/** Nobody: closes a record to all but the administrators. */
		NOBODY,
		/** A user, by username. */
		USER,
		/** A group, by code. */
		GROUP
	}

	/** One entry of an ACL: who, and what they are granted. */
	public static class AclEntryView {
		@NotNull
		public AclPrincipalKind kind = null;
		/** The username or the group code; null for everyone and nobody. */
		public String name = null;
		@NotNull
		public AclGrantType grant = null;
	}

	/** An ACL in clear. */
	public static class AclEntriesView {
		@NotNull
		public List<AclEntryView> entries = new ArrayList<>();
		/** The alias numbers that stand for nothing any more (their record was removed). */
		@NotNull
		public List<Integer> unresolvedAliases = new ArrayList<>();
	}

	/**
	 * What the alias numbers of an ACL stand for.
	 *
	 * @param aliases the {@code aclAliases} of a record; null or empty: no entries
	 * @return the entries, and the numbers no entry answers to
	 */
	@PostMapping(value = "decodeAclAliases", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public AclEntriesView decodeAclAliases(@RequestBody(required = false) List<Integer> aliases) {
		final AclDecoding decoding = codec.toEntries(aliases);
		final AclEntriesView view = new AclEntriesView();
		for (GAclEntry entry : decoding.getEntries()) {
			final AclEntryView item = toView(entry);
			if (item != null) {
				view.entries.add(item);
			}
		}
		view.unresolvedAliases.addAll(decoding.getUnresolvedAliases());
		LOGGER.debug("decodeAclAliases: {} aliases, {} entries, {} unresolved", aliases != null ? aliases.size() : 0,
				view.entries.size(), view.unresolvedAliases.size());
		return view;
	}

	/**
	 * The alias numbers that stand for the given entries, to write in the
	 * {@code aclAliases} of the record being saved. The alias of an entry is
	 * created when there is none yet.
	 *
	 * @param entries the ACL in clear; null or empty: the empty list
	 * @return the alias numbers
	 */
	@PostMapping(value = "encodeAclEntries", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public List<Integer> encodeAclEntries(@RequestBody(required = false) List<AclEntryView> entries) {
		final List<GAclEntry> acl = new ArrayList<>();
		if (entries != null) {
			for (AclEntryView entry : entries) {
				acl.add(toEntry(entry));
			}
		}
		try {
			final List<Integer> aliases = codec.toAliases(acl);
			LOGGER.debug("encodeAclEntries: {} entries, {} aliases", acl.size(), aliases.size());
			return aliases;
		} catch (IllegalArgumentException refused) {
			LOGGER.debug("encodeAclEntries refused: {}", refused.getMessage());
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, refused.getMessage());
		}
	}

	private static AclEntryView toView(GAclEntry entry) {
		final String principal = entry.getAclGrantedUniqueId();
		final AclEntryView view = new AclEntryView();
		view.grant = entry.getGrant();
		if (IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID.equals(principal)) {
			view.kind = AclPrincipalKind.EVERYONE;
		} else if (IAclGrantedAccess.NONE_ACL_UNIQUE_ID.equals(principal)) {
			view.kind = AclPrincipalKind.NOBODY;
		} else if (principal != null && principal.startsWith(IGAclCodec.USER_PREFIX)) {
			view.kind = AclPrincipalKind.USER;
			view.name = principal.substring(IGAclCodec.USER_PREFIX.length());
		} else if (principal != null && principal.startsWith(IGAclCodec.GROUP_PREFIX)) {
			view.kind = AclPrincipalKind.GROUP;
			view.name = principal.substring(IGAclCodec.GROUP_PREFIX.length());
		} else {
			LOGGER.debug("decodeAclAliases: the entry of '{}' is of no known kind and is left out", principal);
			return null;
		}
		return view;
	}

	private static GAclEntry toEntry(AclEntryView entry) {
		if (entry == null || entry.kind == null || entry.grant == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "An ACL entry needs a kind and a grant");
		}
		switch (entry.kind) {
		case EVERYONE:
			return new GAclEntry(IAclGrantedAccess.EVERYONE_ACL_UNIQUE_ID, entry.grant);
		case NOBODY:
			return new GAclEntry(IAclGrantedAccess.NONE_ACL_UNIQUE_ID, entry.grant);
		case USER:
		case GROUP:
			if (entry.name == null || entry.name.isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
						"The ACL entry of a user or a group needs its name");
			}
			return new GAclEntry(entry.kind == AclPrincipalKind.USER ? IGAclCodec.userPrincipal(entry.name)
					: IGAclCodec.groupPrincipal(entry.name), entry.grant);
		default:
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown kind of ACL entry: " + entry.kind);
		}
	}
}
