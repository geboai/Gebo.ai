package ai.gebo.atlassian.confluence.cloud.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;

@Data
public class CloudConfluenceSearchPageResponseSearchResult {
	@Data
	public static class CloudConfluenceSearchResultContent extends CloudConfluenceListItem {

		CloudConfluenceSpacesListItem space = null;
		/** What a comment is about: the page or the blog post holding it */
		CloudConfluenceSearchResultContent container = null;
		CloudConfluenceContentBody body = null;
		CloudConfluenceSearchResultHistory history = null;
	}

	@Data
	public static class CloudConfluenceSearchResultHistory {
		private CloudConfluenceByUser createdBy = null;
		private String createdDate = null;
	}

	@Data
	public static class CloudConfluenceSearchResult {
		private String title = null, url = null, entityType = null;
		private Double score = null;
		private CloudConfluenceSearchResultContent content = null;
	}

	/** The address of the next page of the results, when there is one: next */
	@JsonProperty("_links")
	private Map<String, String> links = new HashMap<String, String>();
	private List<CloudConfluenceSearchResult> results = new ArrayList<CloudConfluenceSearchPageResponseSearchResult.CloudConfluenceSearchResult>();
}
