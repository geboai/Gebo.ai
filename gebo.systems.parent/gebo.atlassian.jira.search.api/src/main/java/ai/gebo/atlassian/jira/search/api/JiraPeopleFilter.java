package ai.gebo.atlassian.jira.search.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonClassDescription;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;

import lombok.Data;

@Data
@JsonClassDescription("Jira Issue filter over people participating the process")
public class JiraPeopleFilter {
	@JsonPropertyDescription("List of possible issues/tasks assignee; EMPTY is for the issues/tasks nobody is assigned to")
	List<String> assigneesList = null;
	@JsonPropertyDescription("List of  possible  issues/tasks reporters")
	List<String> reportersList = null;
	@JsonPropertyDescription("List of  possible  issues/tasks creators")
	List<String> creatorsList = null;
}
