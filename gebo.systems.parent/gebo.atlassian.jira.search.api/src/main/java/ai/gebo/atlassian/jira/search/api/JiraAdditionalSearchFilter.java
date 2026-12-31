package ai.gebo.atlassian.jira.search.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import ai.gebo.atlassian.jira.search.api.JiraIssueAttributeFilter.TextMatchMode;
import lombok.Data;

@Data
@JsonClassDescription("Additional search related to the actual analyzed text")
public class JiraAdditionalSearchFilter {
	@JsonPropertyDescription("List of jira issueKeys of the searched tasks/issues")
	List<String> issueKeys = null;
	@JsonPropertyDescription("List of jira terms for keyword/phrases search contained in the summary of issues/tasks")
	List<String> summaryTerms = null;
	TextMatchMode summaryTermsMatchMode = null;
	@JsonPropertyDescription("List of jira terms for keyword/phrases contained in the description of issues/tasks")
	List<String> descriptionTerms = null;
	TextMatchMode descriptionTermsMatchMode = null;
	@JsonPropertyDescription("List of keywords/phrases contained in the comments of issues/tasks")
	List<String> commentTerms = null;
	TextMatchMode commentTermsMatchMode = null;
}
