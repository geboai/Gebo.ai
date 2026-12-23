package ai.gebo.llms.deepsearch.model;

import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

import ai.gebo.architecture.rag.support.layer.model.RagQueryOptions;
import ai.gebo.model.IGObjectWithSecurity;
import ai.gebo.model.base.GBaseObject;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ai.gebo.model.annotations.EntityDescription;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document
@EntityDescription(description = "A deep search configuration: the search type, the retrieval options and thresholds and who may use it")
public class DeepSearchConfig extends GBaseObject implements IGObjectWithSecurity {
	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class DeepSearchDataSourceAccess implements IGObjectWithSecurity {
		// List of group IDs or names that have access to this project.
		private List<String> accessibleGroups = null;
		// List of user IDs or usernames that have access to this project.
		private List<String> accessibleUsers = null;
		// Indicates whether the project is accessible to all users.
		private Boolean accessibleToAll = null;
		private String dataSourceId = null;
		/** The ACL of this source: alias numbers; the lists above are no longer read. */
		private List<Integer> aclAliases = null;

		public String owner() {
			return "anonymous";
		}
	}

	public static enum SearchType {
		SINGLE_HOP, MULTI_HOP
	}

	@NotNull
	protected SearchType searchType = null;

	protected RagQueryOptions ragQueryOptions;
	protected Double firstHopSimilarityThreashold = null;
	protected Double secondHopSimilarityThreashold = null;
	protected Integer graphRagTopN = null;
	protected Integer tokensLimit = null;
	protected Boolean manualThreasholdsConfiguration = null;
	protected Boolean defaultConfig = null;
	// List of group IDs or names that have access to this project.
	private List<String> accessibleGroups = null;
	// List of user IDs or usernames that have access to this project.
	private List<String> accessibleUsers = null;
	// Indicates whether the project is accessible to all users.
	private Boolean accessibleToAll = null;
	private List<DeepSearchDataSourceAccess> dataSourcesAccesses = new ArrayList<>();
	private Boolean perDataSourceConfigured=null;
	/**
	 * Whether the external search sources (the internal knowledge base excluded),
	 * when configured, can be searched by everyone where the users/groups access is
	 * not configured. Null, as in the configurations saved before it existed, means
	 * true.
	 */
	private Boolean externalSourceSearchEnabledByDefault = null;
	/**
	 * The ACL: the alias numbers of the principals and grants it names. The access
	 * lists above are no longer read by any decision.
	 */
	private List<Integer> aclAliases = null;

	public DeepSearchConfig(DeepSearchConfig c) {
		this(c.searchType, c.ragQueryOptions, c.firstHopSimilarityThreashold, c.secondHopSimilarityThreashold,
				c.graphRagTopN, c.tokensLimit, c.manualThreasholdsConfiguration, c.defaultConfig, c.accessibleGroups,
				c.accessibleUsers, c.accessibleToAll, c.dataSourcesAccesses, c.perDataSourceConfigured,
				c.externalSourceSearchEnabledByDefault, c.aclAliases);
		this.setCode(c.getCode());
		this.setDescription(c.getDescription());
	}

}
