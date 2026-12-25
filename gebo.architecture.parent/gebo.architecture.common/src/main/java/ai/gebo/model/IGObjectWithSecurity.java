/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

package ai.gebo.model;

import java.util.List;

import ai.gebo.acl.IAclGrantedResource;

/**
 * Interface representing an object with security features.
 * Provides methods for accessing ownership, accessibility, and predicates to determine object accessibility.
 * 
 * AI generated comments
 */
public interface IGObjectWithSecurity extends IAclGrantedResource {

    /**
     * Retrieves the owner of the object.
     * 
     * @return the owner as a String
     */
    public String owner();

    /**
     * Checks if the object is accessible to all users.
     * 
     * @return true if accessible to all, otherwise false
     */
    public Boolean getAccessibleToAll();

    /**
     * Retrieves a list of users who have access to the object.
     * 
     * @return List of accessible user identifiers
     */
    public List<String> getAccessibleUsers();

    /**
     * Retrieves a list of groups that have access to the object.
     * 
     * @return List of accessible group identifiers
     */
    public List<String> getAccessibleGroups();

    /**
     * Determines if the provided user profile matches the owner of the object.
     * 
     * @param profile the user security profile to check
     * @return true if the profile's username matches the owner, otherwise false
     */
    public default boolean isOwner(IGUserSecurityProfile profile) {
        String owner = owner();
        return owner != null && owner.equals(profile.getUsername());
    }
}