package ai.gebo.atlassian.jira.handler.impl;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.util.HtmlUtils;

import ai.gebo.application.messaging.model.GStandardModulesConstraints;
import ai.gebo.architecture.search.model.SearchCallParameters;
import ai.gebo.architecture.search.model.CatalogueSample;
import ai.gebo.architecture.search.model.SearchQuery;
import ai.gebo.architecture.search.model.SearchResult;
import ai.gebo.architecture.search.model.SearchResultAnalisysOutcome;
import ai.gebo.architecture.search.model.SearchResultReference;
import ai.gebo.architecture.search.model.SearchServiceException;
import ai.gebo.architecture.search.model.SearchableSystemMetaData;
import ai.gebo.architecture.search.service.CleanQueryUtil;
import ai.gebo.architecture.search.service.INativeSearchService;
import ai.gebo.atlassian.jira.handler.GJiraProjectEndpoint;
import ai.gebo.atlassian.jira.handler.GJiraSystem;
import ai.gebo.atlassian.jira.handler.IGJiraVirtualFilesystemConsumingService;
import ai.gebo.atlassian.jira.handler.config.JiraHandlerConfig;
import ai.gebo.atlassian.jira.handler.impl.model.JiraNativePositionObject;
import ai.gebo.atlassian.jira.handler.impl.model.JiraNavigationCoordinates;
import ai.gebo.atlassian.jira.handler.impl.model.JiraResourceReference;
import ai.gebo.atlassian.jira.search.api.JiraResultsExtractionData;
import ai.gebo.atlassian.jira.search.api.JiraAdditionalSearchFilter;
import ai.gebo.atlassian.jira.search.api.JiraIssuesSearchFilter;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.jira.cloud.client.api.IssueCommentsApi;
import ai.gebo.jira.cloud.client.api.IssueSearchApi;
import ai.gebo.jira.cloud.client.api.IssuesApi;
import ai.gebo.jira.cloud.client.api.ProjectsApi;
import ai.gebo.jira.cloud.client.invoker.ApiClient;
import ai.gebo.jira.cloud.client.model.Comment;
import ai.gebo.jira.cloud.client.model.IssueBean;
import ai.gebo.jira.cloud.client.model.PageOfComments;
import ai.gebo.jira.cloud.client.model.SearchAndReconcileResults;
import ai.gebo.model.base.TypedInputStream;
import ai.gebo.model.virtualfs.PathInfo;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemConsumingService;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemContentManagementSystemHandler;
import ai.gebo.systems.abstraction.layer.GAbstractRemoteVirtualFilesystemSearchService;
import ai.gebo.systems.abstraction.layer.IGVirtualFilesystemBrowsingService;
import ai.gebo.systems.abstraction.layer.impl.DataStructureJoinUtils;

@Service
public class JiraSearchService extends
		GAbstractRemoteVirtualFilesystemSearchService<JiraResultsExtractionData, GJiraSystem, GJiraProjectEndpoint, JiraNativePositionObject, JiraNavigationCoordinates, JiraResourceReference, IGJiraVirtualFilesystemConsumingService, JiraBrowsingContext>
		implements INativeSearchService<JiraResultsExtractionData, JiraIssuesSearchFilter> {
	private static final String END_JIRA_PROJECTS = "END_JIRA_PROJECTS";
	private static final String END_JIRA_PROJECT = "END_JIRA_PROJECT";
	private static final String CODE = "code: ";
	private static final String DESCRIPTION = "description: ";
	private static final String NEWLINE = "\r\n";
	private static final String JIRA_PROJECT = "JIRA_PROJECT";
	private static final String JIRA_PROJECTS = "JIRA_PROJECTS";
	private static final String JIRA_PROJECTS_PROMPT_PARAM = "jiraProjects";
	public static final String JIRA_NATIVE_QUERY_EXTRACTION_PROMPT = "jira-native-query-extraction-prompt";
	public static final String JIRA_STANDARD_QUERY_EXTRACTION_PROMPT = "jira-standard-query-extraction-prompt";
	private static final String JQL_PARAM = "jql=";
	private static final String JIRA = "jira";
	/** Comments asked per call; Jira gives no more than 100. */
	private static final int COMMENTS_PER_PAGE = 100;
	private static final DateTimeFormatter COMMENT_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
			.withZone(ZoneOffset.UTC);
	final JiraApiClientFactory jiraConnectionFactory;

	public JiraSearchService(JiraApiClientFactory jiraConnectionFactory,
			GAbstractRemoteVirtualFilesystemConsumingService<GJiraSystem, GJiraProjectEndpoint, JiraNativePositionObject, JiraNavigationCoordinates, JiraResourceReference> virtualFileSystemConsumingService,
			GAbstractRemoteVirtualFilesystemContentManagementSystemHandler<GJiraSystem, GJiraProjectEndpoint, JiraResourceReference, IGJiraVirtualFilesystemConsumingService> contentManagementSystemHandler,
			JiraHandlerConfig config, JiraBrowsingService browsingService) {
		super(virtualFileSystemConsumingService, contentManagementSystemHandler, browsingService);
		this.jiraConnectionFactory = jiraConnectionFactory;
	}

	@Override
	public String getDescription() {

		return "Jira Search";
	}

	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit)
			throws IOException, SearchServiceException {
		return search(query, system, nEntryLimit, null);
	}

	/** Searches with a Jira client whose timeouts are the call parameters', when given. */
	@Override
	public List<SearchResult> search(SearchQuery query, SearchableSystemMetaData system, int nEntryLimit,
			SearchCallParameters parameters) throws IOException, SearchServiceException {
		query = CleanQueryUtil.cleanQuery(query);
		if (system.getSystemConfigurationReference() instanceof GJiraSystem jiraSystem) {

			return executeJql(system, JiraJsqlUtil.createTextJqlString(query.getQueryText()), nEntryLimit, parameters);

		}
		return List.of();
	}

	@Override
	public String getId() {

		return JIRA;
	}

	@Override
	public Class<JiraResultsExtractionData> getCustomResultsAggregationDataType() throws SearchServiceException {

		return JiraResultsExtractionData.class;
	}

	@Override
	public JiraResultsExtractionData aggregate(JiraResultsExtractionData oldConsolidated,
			JiraResultsExtractionData consolidated) {
		JiraResultsExtractionData data = basicAggregate(oldConsolidated, consolidated, new JiraResultsExtractionData());
		data.setAdditionalJiraSearchIdeas(joinFilters(oldConsolidated, consolidated));
		return data;
	}

	private JiraAdditionalSearchFilter joinFilters(JiraResultsExtractionData oldConsolidated,
			JiraResultsExtractionData consolidated) {
		JiraAdditionalSearchFilter outData = new JiraAdditionalSearchFilter();
		join(oldConsolidated, outData);
		join(consolidated, outData);
		return outData;
	}

	private void join(JiraResultsExtractionData container, JiraAdditionalSearchFilter data) {
		if (container != null && container.getAdditionalJiraSearchIdeas() != null) {
			join(container.getAdditionalJiraSearchIdeas(), data);
		}
	}

	private void join(JiraAdditionalSearchFilter joined, JiraAdditionalSearchFilter data) {
		DataStructureJoinUtils.join(joined.getDescriptionTerms(), data::getDescriptionTerms, data::setDescriptionTerms);
		DataStructureJoinUtils.join(joined.getCommentTerms(), data::getCommentTerms, data::setCommentTerms);
		DataStructureJoinUtils.join(joined.getIssueKeys(), data::getIssueKeys, data::setIssueKeys);
		DataStructureJoinUtils.join(joined.getSummaryTerms(), data::getSummaryTerms, data::setSummaryTerms);
		data.setDescriptionTermsMatchMode(joined.getDescriptionTermsMatchMode());
		data.setSummaryTermsMatchMode(joined.getSummaryTermsMatchMode());
		data.setCommentTermsMatchMode(joined.getCommentTermsMatchMode());
	}

	@Override
	public String getQueriesGenerationPromptUseCode() {

		return JIRA_STANDARD_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public String getMessagingModuleId() {
		return GStandardModulesConstraints.ATLASSIAN_JIRA_MODULE;
	}

	@Override
	public SearchResultAnalisysOutcome extractRelatedAnalisysReferences(String systemId,
			JiraResultsExtractionData extractedData) throws IOException, SearchServiceException {
		SearchResultAnalisysOutcome outcome = null;
		if (extractedData != null && extractedData.getAdditionalJiraSearchIdeas() != null) {
			JiraIssuesSearchFilter searchFilter = new JiraIssuesSearchFilter();
			boolean atLeastASearchFieldIsSet = false;
			atLeastASearchFieldIsSet = DataStructureJoinUtils.doneCopy(extractedData.getAdditionalJiraSearchIdeas().getDescriptionTerms(),
					searchFilter.getIssuesAttributesFilter()::setDescriptionTerms);
			atLeastASearchFieldIsSet |= DataStructureJoinUtils.doneCopy(extractedData.getAdditionalJiraSearchIdeas().getIssueKeys(),
					searchFilter.getIssuesAttributesFilter()::setIssueKeys);
			atLeastASearchFieldIsSet |= DataStructureJoinUtils.doneCopy(extractedData.getAdditionalJiraSearchIdeas().getSummaryTerms(),
					searchFilter.getIssuesAttributesFilter()::setSummaryTerms);
			atLeastASearchFieldIsSet |= DataStructureJoinUtils.doneCopy(extractedData.getAdditionalJiraSearchIdeas().getCommentTerms(),
					searchFilter.getIssuesAttributesFilter()::setCommentTerms);
			searchFilter.getIssuesAttributesFilter().setDescriptionTermsMatchMode(
					extractedData.getAdditionalJiraSearchIdeas().getDescriptionTermsMatchMode());
			searchFilter.getIssuesAttributesFilter()
					.setSummaryTermsMatchMode(extractedData.getAdditionalJiraSearchIdeas().getSummaryTermsMatchMode());
			searchFilter.getIssuesAttributesFilter()
					.setCommentTermsMatchMode(extractedData.getAdditionalJiraSearchIdeas().getCommentTermsMatchMode());
			if (atLeastASearchFieldIsSet) {
				List<SearchableSystemMetaData> systems = getSearchableSystems();
				List<SearchResult> searchResults = new ArrayList<SearchResult>();
				for (SearchableSystemMetaData system : systems) {
					List<SearchResult> _searchResults = nativeSearch(searchFilter, system, 50);
					if (_searchResults != null)
						searchResults.addAll(_searchResults);
				}
				outcome = new SearchResultAnalisysOutcome(null, searchResults);

			}
		}
		return outcome;
	}

	@Override
	protected JiraBrowsingContext createBrowsingContext(GJiraSystem systemType) {

		return JiraBrowsingContext.of(systemType.getCode());
	}

	@Override
	public List<SearchResult> nativeSearch(JiraIssuesSearchFilter query, SearchableSystemMetaData system,
			int nEntryLimit) throws IOException, SearchServiceException {
		return nativeSearch(query, system, nEntryLimit, null);
	}

	/** Searches natively with a Jira client whose timeouts are the call parameters', when given. */
	@Override
	public List<SearchResult> nativeSearch(JiraIssuesSearchFilter query, SearchableSystemMetaData system,
			int nEntryLimit, SearchCallParameters parameters) throws IOException, SearchServiceException {
		String jql = JiraJsqlUtil.createJqlString(query);
		return executeJql(system, jql, nEntryLimit, parameters);

	}

	@Override
	public Class<JiraIssuesSearchFilter> getNativeSearchDataStructureType() {
		return JiraIssuesSearchFilter.class;
	}

	@Override
	public String getNativePromptTemplateUseCode() {

		return JIRA_NATIVE_QUERY_EXTRACTION_PROMPT;
	}

	@Override
	public Map<String, Object> createCustomTemplateParamsMap(SearchableSystemMetaData searchableSystemMetaData,
			List<CatalogueSample> cataloguesSample) {

		return Map.of(JIRA_PROJECTS_PROMPT_PARAM, renderJiraProjects(cataloguesSample));
	}

	private Object renderJiraProjects(List<CatalogueSample> cataloguesSample) {
		StringBuffer buffer = new StringBuffer();
		if (cataloguesSample != null && !cataloguesSample.isEmpty()) {
			buffer.append(JIRA_PROJECTS);
			buffer.append(NEWLINE);
			for (CatalogueSample catalogueSample : cataloguesSample) {
				buffer.append(JIRA_PROJECT);
				buffer.append(NEWLINE);
				buffer.append(catalogueSample.getCode());
				buffer.append(NEWLINE);
				buffer.append(DESCRIPTION);
				buffer.append(catalogueSample.getDescription());
				buffer.append(NEWLINE);
				buffer.append(END_JIRA_PROJECT);
				buffer.append(NEWLINE);
			}
			buffer.append(END_JIRA_PROJECTS);
			buffer.append(NEWLINE);
		}
		return buffer.toString();
	}

	private List<SearchResult> executeJql(SearchableSystemMetaData system, String jql, Integer howmany,
			SearchCallParameters parameters) throws SearchServiceException {
		try {
			List<SearchResult> results = new ArrayList<SearchResult>();
			if (jql.isBlank()) {
				// nothing to look for, and Jira refuses a query without a condition
				return results;
			}
			if (system.getSystemConfigurationReference() instanceof GJiraSystem jiraSystem) {
				ApiClient connection = jiraConnectionFactory.getApiClient(jiraSystem, parameters);
				IssueSearchApi searchApi = new IssueSearchApi(connection);
				SearchAndReconcileResults data = searchApi.searchAndReconsileIssuesUsingJql(jql, null, howmany,
						List.of("*all"),
						"renderedFields",
						null, null, null, null);

				if (data != null && data.getIssues() != null) {
					results = toSearchResults(data.getIssues(), jiraSystem);
				}
			}
			return results;
		} catch (GeboCryptSecretException e) {
			throw new SearchServiceException("Error in secret format", e);
		} finally {

		}
	}

	/**
	 * The content of an issue found is its status, its resolution, its description and
	 * its comments, where the solution is often told; an attachment is its file. A
	 * comment restricted to a group or a role, or not shown to the customers of a
	 * service project, is left out: who searches is not known to Jira.
	 */
	@Override
	public TypedInputStream loadSearchResult(SearchResult result) throws IOException, SearchServiceException {
		final PathInfo path = result.getNavigationReference() != null ? result.getNavigationReference().path : null;
		final String issueKey = path != null && path.absolutePath != null
				&& !path.absolutePath.contains(JiraNavigationUtil.ATTACHMENT_PREFIX) ? JiraNavigationUtil.lastIssueKey(path)
						: null;
		final SearchableSystemMetaData system = issueKey != null ? findSystemBySearchResult(result) : null;
		if (system == null || !(system.getSystemConfigurationReference() instanceof GJiraSystem jiraSystem)) {
			return super.loadSearchResult(result);
		}
		try {
			final ApiClient connection = jiraConnectionFactory.getApiClient(jiraSystem, null);
			final IssueBean issue = new IssuesApi(connection).getIssue(issueKey,
					List.of("status", "resolution", "description"), null, "renderedFields", null, null, null);
			final String content = toContent(issue, publicComments(issueKey, new IssueCommentsApi(connection)));
			return TypedInputStream.of(new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)), "text/html",
					null);
		} catch (GeboCryptSecretException e) {
			throw new SearchServiceException("Error in secret format", e);
		}
	}

	private static List<Comment> publicComments(String issueKey, IssueCommentsApi commentsApi) {
		final List<Comment> comments = new ArrayList<Comment>();
		long read = 0;
		PageOfComments page = null;
		do {
			page = commentsApi.getComments(issueKey, read, COMMENTS_PER_PAGE, null, "renderedBody");
			if (page != null && page.getComments() != null) {
				read += page.getComments().size();
				page.getComments().stream()
						.filter(x -> x.getVisibility() == null && !Boolean.FALSE.equals(x.isJsdPublic()))
						.forEach(comments::add);
			}
		} while (page != null && page.getComments() != null && !page.getComments().isEmpty()
				&& (page.getTotal() == null || read < page.getTotal()));
		return comments;
	}

	private static String toContent(IssueBean issue, List<Comment> comments) {
		final StringBuilder html = new StringBuilder();
		appendNamed(html, "Status", issue, "status");
		appendNamed(html, "Resolution", issue, "resolution");
		final String description = JiraNavigationUtil.get(issue, "description");
		if (description != null) {
			html.append(description);
		}
		if (!comments.isEmpty()) {
			html.append("<h2>Comments</h2>");
		}
		for (Comment comment : comments) {
			html.append("<h3>");
			if (comment.getAuthor() != null && comment.getAuthor().getDisplayName() != null) {
				html.append(HtmlUtils.htmlEscape(comment.getAuthor().getDisplayName())).append(", ");
			}
			if (comment.getCreated() != null) {
				html.append(COMMENT_DATE.format(comment.getCreated().toInstant()));
			}
			html.append("</h3>").append(comment.getRenderedBody() != null ? comment.getRenderedBody() : "");
		}
		return html.toString();
	}

	private static void appendNamed(StringBuilder html, String label, IssueBean issue, String field) {
		if (issue.getFields() != null && issue.getFields().get(field) instanceof Map<?, ?> value
				&& value.get("name") != null) {
			html.append("<p>").append(label).append(": ").append(HtmlUtils.htmlEscape(value.get("name").toString()))
					.append("</p>");
		}
	}

	private SearchResult toSearchResultNode(IssueBean issueBean, GJiraSystem jiraSystem, boolean asFolder) {
		SearchResult result = new SearchResult();
		result.setSystemConfigurationCode(jiraSystem.getCode());
		setOriginOn(result);
		String summary = JiraNavigationUtil.get(issueBean, "summary");
		String description = JiraNavigationUtil.get(issueBean, "description");
		result.setId(issueBean.getId());
		result.setNavigationReference(JiraNavigationUtil.toVirtualFilesystemReference(issueBean, asFolder));
		result.setDescriptiveText(summary != null ? summary : description);
		if (issueBean.getSelf() != null) {
			result.setResultReference(new SearchResultReference());
			result.getResultReference().setUri(JiraNavigationUtil.toIssuePage(issueBean.getSelf(), issueBean.getKey()));
			result.getResultReference().setName(summary);
			result.getResultReference().setTitle(summary);
			result.getResultReference().setContentType("text/html");
		}
		if (result.getChilds() == null) {
			result.setChilds(new ArrayList<SearchResult>());
		}
		return result;
	}

	private List<SearchResult> toSearchResults(List<IssueBean> issues, GJiraSystem jiraSystem) {
		List<SearchResult> out = new ArrayList<SearchResult>();
		for (IssueBean issueBean : issues) {
			SearchResult result = toSearchResultNode(issueBean, jiraSystem, true);
			result.getChilds().add(toSearchResultNode(issueBean, jiraSystem, false));
			addAttachments(result.getChilds(), issueBean, jiraSystem);
			addIssueLinks(result.getChilds(), issueBean, jiraSystem);
			out.add(result);
		}
		return out;
	}

	private void addIssueLinks(List<SearchResult> childs, IssueBean issueBean, GJiraSystem jiraSystem) {
		Object issuelinksNode = issueBean.getFields().get("issuelinks");
		if (issuelinksNode != null && issuelinksNode instanceof Collection issuelinks) {
			for (Object entry : issuelinks) {
				if (entry instanceof Map entryasMap) {
					Object outwardIssue = entryasMap.get("outwardIssue");
					if (outwardIssue != null && outwardIssue instanceof Map outwardIssueMap) {
						Object id = outwardIssueMap.get("id");
						Object key = outwardIssueMap.get("key");
						Object self = outwardIssueMap.get("self");
						Object fields = outwardIssueMap.get("fields");
						if (fields != null && fields instanceof Map fieldsMap) {
							Object summary = fieldsMap.get("summary");
							Object description = fieldsMap.get("description");
							SearchResult r = new SearchResult();
							r.setId(id != null ? id.toString() : null);
							r.setDescriptiveText(summary != null ? summary.toString()
									: description != null ? description.toString() : "");
							r.setSystemConfigurationCode(jiraSystem.getCode());
							r.setNestingLevel(1);
							r.setNavigationReference(JiraNavigationUtil.toVirtualFilesystemReferenceFromIssueLink(id,
									key, summary, description));
							if (self != null) {
								r.setResultReference(new SearchResultReference());
								r.getResultReference().setContentType("text/html");
								r.getResultReference().setName(
										summary != null ? summary.toString() : key != null ? key.toString() : "");
								r.getResultReference().setUri(JiraNavigationUtil.toIssuePage(self.toString(),
										key != null ? key.toString() : null));
							}
							setOriginOn(r);
							childs.add(r);
						}
					}

				}
			}
		}
	}

	private void addAttachments(List<SearchResult> childs, IssueBean issueBean, GJiraSystem jiraSystem) {
		Object attachmentNode = issueBean.getFields().get("attachment");
		if (attachmentNode != null && attachmentNode instanceof Collection attachments) {
			for (Object entry : attachments) {
				if (entry instanceof Map entryasMap) {
					Object id = entryasMap.get("id");
					Object filename = entryasMap.get("filename");
					if (id != null && filename != null) {
						Object mimeType = entryasMap.get("mimeType");
						Object self = entryasMap.get("self");
						Object size = entryasMap.get("size");
						SearchResult r = new SearchResult();
						r.setId(id != null ? id.toString() : null);
						r.setDescriptiveText(filename != null ? filename.toString() : null);
						r.setSystemConfigurationCode(jiraSystem.getCode());
						r.setNestingLevel(1);
						r.setNavigationReference(
								JiraNavigationUtil.toVirtualFilesystemReferenceFromAttachmentId(id, filename, self));
						if (self != null) {
							r.setResultReference(new SearchResultReference());
							r.getResultReference().setContentType(mimeType != null ? mimeType.toString() : null);
							r.getResultReference().setName(filename != null ? filename.toString() : null);
							r.getResultReference()
									.setSize(size != null && size instanceof Number n ? n.longValue() : null);
							Object content = entryasMap.get("content");
							r.getResultReference().setUri(content != null ? content.toString() : self.toString());
						}
						setOriginOn(r);
						childs.add(r);
					}
				}
			}
		}

	}

	@Override
	public String getProductId() {
		
		return JIRA;
	}

}
