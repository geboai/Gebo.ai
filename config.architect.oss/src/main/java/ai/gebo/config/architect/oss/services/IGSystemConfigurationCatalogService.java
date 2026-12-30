package ai.gebo.config.architect.oss.services;

/**********************************************************************************************************
 * This service gives a photograph of the oss system actual configuration to be
 * handled by the configuration agent
 * 
 */
public interface IGSystemConfigurationCatalogService {
	public String getSystemsCatalog();

	public String getUsersGroupsCatalog();

	public String getKnowledgeBasesCatalog();

	public String getChatProfilesCatalog();

	public String getMcpServersCatalog();

	public String getWebSearchCatalog();
}
