package ai.gebo.webdavcms.handler;

import org.springframework.data.mongodb.core.mapping.Document;

import ai.gebo.knlowledgebase.model.systems.GContentManagementSystem;
import ai.gebo.model.annotations.EntityDescription;

@Document
@EntityDescription(description = "A WebDAV server (such as Nextcloud, ownCloud or any WebDAV share) with its authentication", entityCategory = GContentManagementSystem.class)
public class GWebdavContentManagementSystem extends GContentManagementSystem {

	private WebdavVersion webdavAuthType = null;
	private String secretCode = null;

	public GWebdavContentManagementSystem() {
	}

	public WebdavVersion getWebdavAuthType() {
		return webdavAuthType;
	}

	public void setWebdavAuthType(WebdavVersion webdavAuthType) {
		this.webdavAuthType = webdavAuthType;
	}

	public String getSecretCode() {
		return secretCode;
	}

	public void setSecretCode(String secretCode) {
		this.secretCode = secretCode;
	}

}
