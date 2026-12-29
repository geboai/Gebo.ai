# Gebo.ai connection guides

One Word guide per content system that Gebo.ai can index into its knowledge bases. Each guide covers, step by step:

- **Part A** - in the external system: where to go (exact addresses), which account to create, and how to create the API key, token or secret Gebo.ai needs, with the vendor's screenshots;
- **Part B** - in Gebo.ai, Setup: entering the credential and adding the system, with the connection test;
- **Part C** - in Gebo.ai, Admin > Knowledge bases & projects: adding a data source from that system to a knowledge base, publishing it and checking it in the chat;
- **Part D** - troubleshooting: symptom, cause and fix, command-line tests, certificates and logs;
- **URL references** - every page of the external system used in the guide (direct address and menu path) and every documentation page it relies on.

| System | Guide |
|---|---|
| Microsoft SharePoint Online | [GEBO-AI-SHAREPOINT-CONNECTION-GUIDE.docx](GEBO-AI-SHAREPOINT-CONNECTION-GUIDE.docx) |
| Microsoft OneDrive for Business | [GEBO-AI-ONEDRIVE-CONNECTION-GUIDE.docx](GEBO-AI-ONEDRIVE-CONNECTION-GUIDE.docx) |
| Atlassian Jira Cloud | [GEBO-AI-JIRA-CONNECTION-GUIDE.docx](GEBO-AI-JIRA-CONNECTION-GUIDE.docx) |
| Atlassian Confluence (Cloud and Data Center) | [GEBO-AI-CONFLUENCE-CONNECTION-GUIDE.docx](GEBO-AI-CONFLUENCE-CONNECTION-GUIDE.docx) |
| Google Drive (Workspace shared drives) | [GEBO-AI-GOOGLE-DRIVE-CONNECTION-GUIDE.docx](GEBO-AI-GOOGLE-DRIVE-CONNECTION-GUIDE.docx) |
| Amazon S3 | [GEBO-AI-AWS-S3-CONNECTION-GUIDE.docx](GEBO-AI-AWS-S3-CONNECTION-GUIDE.docx) |
| WebDAV (Nextcloud, ownCloud, OpenCloud, Pydio, Seafile, ONLYOFFICE, Synology...) | [GEBO-AI-WEBDAV-CONNECTION-GUIDE.docx](GEBO-AI-WEBDAV-CONNECTION-GUIDE.docx) |
| GitHub | [GEBO-AI-GITHUB-CONNECTION-GUIDE.docx](GEBO-AI-GITHUB-CONNECTION-GUIDE.docx) |
| Git repositories (GitLab, Bitbucket, Azure DevOps, Gitea/Forgejo...) | [GEBO-AI-GIT-REPOSITORIES-CONNECTION-GUIDE.docx](GEBO-AI-GIT-REPOSITORIES-CONNECTION-GUIDE.docx) |
| Redmine | [GEBO-AI-REDMINE-CONNECTION-GUIDE.docx](GEBO-AI-REDMINE-CONNECTION-GUIDE.docx) |
| OpenProject | [GEBO-AI-OPENPROJECT-CONNECTION-GUIDE.docx](GEBO-AI-OPENPROJECT-CONNECTION-GUIDE.docx) |
| GLPI | [GEBO-AI-GLPI-CONNECTION-GUIDE.docx](GEBO-AI-GLPI-CONNECTION-GUIDE.docx) |
| Zammad | [GEBO-AI-ZAMMAD-CONNECTION-GUIDE.docx](GEBO-AI-ZAMMAD-CONNECTION-GUIDE.docx) |

Shared filesystems, uploaded files, the user space, the integration and MCP client sources, and the web-search providers are configured directly in Gebo.ai, with no credential of an external system to prepare.

Screenshots of Gebo.ai use example values. Vendor screenshots come from the vendors' public documentation or from test installations, as credited under each picture. The guides use `http://localhost:12999` as the Gebo.ai address of a local installation.

Single sign-on with OAuth2 / OpenID Connect providers has its own guides: [../single-sign-on-guides](../single-sign-on-guides/README.md).
