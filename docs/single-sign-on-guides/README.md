# Gebo.ai single sign-on guides

One Word guide per OAuth2 / OpenID Connect provider offered in Gebo.ai (Setup > Security > Single signon, oauth2 authentication). Each guide covers, step by step:

- **Part A** - at the provider: the exact console addresses, creating the client (application) for Gebo.ai, every setting and why, the client secret and its expiry, with the provider's screenshots;
- **Part B** - in Gebo.ai: the login configuration field by field (with the Gebo.ai screenshot of that provider's form), saving it and copying the redirect address;
- **Part C** - at the provider: registering the Gebo.ai redirect address;
- **Part D** - in Gebo.ai: inviting the users, testing the login, refusals, sessions and logout;
- **Part E** - troubleshooting with the provider's and Gebo.ai's own messages, deployment checks (HTTPS, reverse proxy, certificates, clock), logs and the `application.yml` alternative;
- **URL references** - every provider page and endpoint used, and every documentation page.

| Provider (as shown in Gebo.ai) | Guide |
|---|---|
| Keycloak OIDC auth provider | [GEBO-AI-SSO-KEYCLOAK-GUIDE.docx](GEBO-AI-SSO-KEYCLOAK-GUIDE.docx) |
| Google auth provider | [GEBO-AI-SSO-GOOGLE-GUIDE.docx](GEBO-AI-SSO-GOOGLE-GUIDE.docx) |
| Microsoft accounts auth provider / Microsoft Entra Id multitenant auth provider | [GEBO-AI-SSO-MICROSOFT-GUIDE.docx](GEBO-AI-SSO-MICROSOFT-GUIDE.docx) |
| AWS Cognito Oauth2 provider | [GEBO-AI-SSO-AWS-COGNITO-GUIDE.docx](GEBO-AI-SSO-AWS-COGNITO-GUIDE.docx) |
| AWS IAM Identity Center (through Amazon Cognito) | [GEBO-AI-SSO-AWS-IAM-IDENTITY-CENTER-GUIDE.docx](GEBO-AI-SSO-AWS-IAM-IDENTITY-CENTER-GUIDE.docx) |
| Generic custom OAUTH2 provider (examples: Okta, Auth0) | [GEBO-AI-SSO-GENERIC-OIDC-GUIDE.docx](GEBO-AI-SSO-GENERIC-OIDC-GUIDE.docx) |

The Keycloak guide uses screenshots of a Keycloak 26 test installation and a login actually run against Gebo.ai. The other providers' screenshots come from their public documentation. The behaviour of the sign-in itself is described in [../SINGLE-SIGN-ON-BEHAVIOUR.md](../SINGLE-SIGN-ON-BEHAVIOUR.md).

Content systems (SharePoint, Jira, Redmine...) have their own guides: [../connection-guides](../connection-guides/README.md).
