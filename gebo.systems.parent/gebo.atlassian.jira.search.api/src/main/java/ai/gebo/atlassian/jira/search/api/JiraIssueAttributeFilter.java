package ai.gebo.atlassian.jira.search.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;

@Data
@JsonClassDescription("Filters on Jira Tasks/Issues attributes")
public class JiraIssueAttributeFilter {
	@JsonClassDescription("Group of keywords search matching policy")
	public static enum TextMatchMode {
		ANY, ALL
	};

	@JsonPropertyDescription("List of jira project keys of the searched tasks/issues, without the PROJECT-KEY: prefix of the catalog")
	List<String> projectCodes = null;
	@JsonPropertyDescription("List of jira issue types of the searched tasks/issues")
	List<String> issuetypeCodes = null;
	@JsonPropertyDescription("List of jira issueKeys of the searched tasks/issues")
	List<String> issueKeys = null;
	@JsonPropertyDescription("List of jira terms for keyword/phrases search contained in the summary of issues/tasks")
	List<String> summaryTerms = null;
	TextMatchMode summaryTermsMatchMode = null;
	@JsonPropertyDescription("List of jira terms for keyword/phrases contained in the description of issues/tasks")
	List<String> descriptionTerms = null;
	TextMatchMode descriptionTermsMatchMode = null;
	@JsonPropertyDescription("List of keywords/phrases contained in the comments of issues/tasks: what was discussed, answered or decided about them")
	List<String> commentTerms = null;
	TextMatchMode commentTermsMatchMode = null;
	@JsonPropertyDescription("List of jira labels contained in the labels field of issues/tasks")
	List<String> labels = null;
	TextMatchMode labelsMatchMode = null;
	@JsonPropertyDescription("List of jira priorities of issues/tasks")
	List<String> priorityCodes = null;
	@JsonPropertyDescription("List of jira status of issues/tasks")
	List<String> statusCodes = null;
	@JsonPropertyDescription("true for the issues/tasks still open whatever their status, false for the completed ones, null for both")
	Boolean open = null;
	@JsonPropertyDescription("List of jira resolutions of issues/tasks (e.g., Done, Duplicate, Unresolved)")
	List<String> resolutions = null;
	@JsonPropertyDescription("List of the names of the project components the issues/tasks are about")
	List<String> components = null;
	@JsonPropertyDescription("List of the issue keys of the epics or parent issues the searched issues/tasks are under")
	List<String> parentKeys = null;
	@JsonPropertyDescription("List of the names of the sprints of the issues/tasks; openSprints() is the current one, futureSprints() and closedSprints() the others")
	List<String> sprints = null;
	@JsonPropertyDescription("List of affected versions of the artifact the issues/tasks regarding a defect or bug belongs to")
	List<String> affectedVersions = null;
	@JsonPropertyDescription("List of released versions of the artifact the issues/tasks is starting to be included ")
	List<String> fixVersions = null;
	@JsonPropertyDescription("Issues/tasks created from this day on, yyyy-MM-dd")
	String createdFrom = null;
	@JsonPropertyDescription("Issues/tasks created up to this day included, yyyy-MM-dd")
	String createdTo = null;
	@JsonPropertyDescription("Issues/tasks last updated from this day on, yyyy-MM-dd")
	String updatedFrom = null;
	@JsonPropertyDescription("Issues/tasks last updated up to this day included, yyyy-MM-dd")
	String updatedTo = null;
	@JsonPropertyDescription("Issues/tasks resolved from this day on, yyyy-MM-dd")
	String resolvedFrom = null;
	@JsonPropertyDescription("Issues/tasks resolved up to this day included, yyyy-MM-dd")
	String resolvedTo = null;
	@JsonPropertyDescription("Issues/tasks due from this day on, yyyy-MM-dd")
	String dueFrom = null;
	@JsonPropertyDescription("Issues/tasks due up to this day included, yyyy-MM-dd")
	String dueTo = null;
}