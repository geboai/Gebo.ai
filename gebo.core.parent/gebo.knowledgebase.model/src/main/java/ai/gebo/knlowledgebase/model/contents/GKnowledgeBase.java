/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.knlowledgebase.model.contents;

import ai.gebo.acl.IAclInheritingResource;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.acl.IAclGrantedResource;
import ai.gebo.acl.IContentAclResource;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.base.GBaseObject;
import ai.gebo.model.base.GObjectRef;
import lombok.Data;
import ai.gebo.knlowledgebase.model.projects.GProject;
import ai.gebo.model.annotations.EntityDescription;
import ai.gebo.model.annotations.GObjectReference;

/**
 * GKnowledgeBase class represents a knowledge base document in a MongoDB
 * database. It extends GBaseObject and implements IGObjectWithSecurity for
 * security features. AI generated comments
 */
@Document
@Data
@EntityDescription(description = "A knowledge base: the projects and data sources it holds and who may access it")
public class GKnowledgeBase extends GBaseObject implements IGObjectWithSecurity, IContentAclResource, IAclInheritingResource {

	/** Serial version UID for serialization. */
	private static final long serialVersionUID = 2198630339276800089L;

	/** List of groups that have access to this knowledge base. */
	private List<String> accessibleGroups = null;

	/** List of users that have access to this knowledge base. */
	private List<String> accessibleUsers = null;

	/** Indicates if this knowledge base is accessible to all users. */
	private Boolean accessibleToAll = null;

	/** References to other knowledge bases. */
	@GObjectReference(referencedType = GKnowledgeBase.class, guardsDeletion = false)
	private List<String> knowledgeBaseReferences = new ArrayList<String>();

	/** References to related projects. */
	@GObjectReference(referencedType = GProject.class, guardsDeletion = false)
	private List<String> projectsReferences = new ArrayList<String>();

	/** References to embedding models associated with this knowledge base. */
	private List<GObjectRef> embeddingModelReferences = new ArrayList<GObjectRef>();

	/** Username associated with this knowledge base. */
	private String username = null;

	/** Code of the parent knowledge base, if any. */
	@GObjectReference(referencedType = GKnowledgeBase.class, guardsDeletion = false)
	private String parentKnowledgebaseCode = null;

	/** Type of the object space. */
	private ObjectSpaceType objectSpaceType = null;

	private List<Integer> aclAliases = null;
	/** Whether the ACL was taken from the parent and follows it; null or false: its own. */
	private Boolean aclInherited = null;

	/**
	 * Whether this record is owned by the deployment's configuration rather than by
	 * the admin UI. Set by the seeder that writes the entries declared under
	 * {@code ai.gebo.knowledgebases} / {@code ai.gebo.projects}; the admin UI
	 * disables save and delete on it and the controllers refuse the same writes.
	 * Declared here rather than on the shared base for the same reason
	 * {@code GContentManagementSystem} and {@code GProjectEndpoint} declare their
	 * own: only the types a deployment can declare carry it.
	 */
	private Boolean readonly = null;


}