package ai.gebo.atlassian.confluence.search.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;

@Data
@JsonClassDescription("Confluence content filter over people participating the process")
public class ConfluencePeopleFilter {

    @JsonPropertyDescription("List of creators (full name, account id or currentUser()) (CQL: creator)")
    private List<String> creatorsList = null;

    @JsonPropertyDescription("List of contributors (full name, account id or currentUser()) (CQL: contributor)")
    private List<String> contributorsList = null;

    @JsonPropertyDescription("List of mentioned users (full name, account id or currentUser()) (CQL: mention)")
    private List<String> mentionsList = null;

    @JsonPropertyDescription("List of owners (full name, account id or currentUser()) (CQL: owner)")
    private List<String> ownersList = null;
}