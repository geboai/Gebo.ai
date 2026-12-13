/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.github.handler.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import ai.gebo.github.handler.GGitHubProjectEndpoint;
import ai.gebo.github.handler.config.GitHubDataSourcesConfig;
import ai.gebo.github.handler.model.GitHubPathComponent;
import ai.gebo.github.handler.model.GitHubPathNodeType;
import ai.gebo.github.handler.model.GitHubSection;
import ai.gebo.github.handler.repositories.GitHubProjectEndpointRepository;
import ai.gebo.model.virtualfs.VFilesystemReference;
import ai.gebo.systems.abstraction.layer.GAbstractDeclaredDataSourcesSeeder;
import ai.gebo.systems.abstraction.layer.config.GDeclaredDataSource;
import ai.gebo.systems.abstraction.layer.config.GDeclaredDataSourcePath;

/**
 * Seeds the GitHub data sources declared under ai.gebo.github.datasources.
 * A declared path starts with the owner login and can go down:
 * <ul>
 * <li>{@code <owner>}: every repository of the owner, and its Projects</li>
 * <li>{@code <owner>/projects}, {@code <owner>/projects/<number>}: its
 * Projects, or one of them</li>
 * <li>{@code <owner>/<repository>}: the whole repository</li>
 * <li>{@code <owner>/<repository>/<section>}: one section, sources, issues,
 * pull_requests, discussions, releases or actions</li>
 * <li>{@code <owner>/<repository>/sources/<path>}: a folder, or a file with
 * {@code folder: false}</li>
 * <li>{@code <owner>/<repository>/issues/<number>},
 * {@code .../pull_requests/<number>}, {@code .../discussions/<number>} with
 * {@code folder: false}: one item</li>
 * </ul>
 */
@Service
public class GitHubDeclaredDataSourcesSeeder
		extends GAbstractDeclaredDataSourcesSeeder<GGitHubProjectEndpoint, GitHubProjectEndpointRepository> {

	public GitHubDeclaredDataSourcesSeeder(GitHubDataSourcesConfig config, GitHubProjectEndpointRepository repository,
			ApplicationContext applicationContext) {
		super(config.getDatasources(), repository, applicationContext);
	}

	@Override
	protected GGitHubProjectEndpoint newEndpoint(GDeclaredDataSource declaration) {
		GGitHubProjectEndpoint endpoint = new GGitHubProjectEndpoint();
		endpoint.setGithubSystemCode(declaration.getSystemCode());
		return endpoint;
	}

	@Override
	protected void setPaths(GGitHubProjectEndpoint endpoint, List<VFilesystemReference> references) {
		endpoint.setPaths(references);
	}

	@Override
	protected VFilesystemReference toReference(GDeclaredDataSource declaration, GDeclaredDataSourcePath declaredPath) {
		return toReference(declaredPath.getPath(), declaredPath.isFolder());
	}

	private static GitHubSection section(String value, String declared) {
		try {
			return GitHubSection.valueOf(value.toUpperCase());
		} catch (IllegalArgumentException e) {
			throw new IllegalStateException("A GitHub declared path names a section: sources, issues, pull_requests, "
					+ "discussions, releases or actions (projects under the owner): " + declared);
		}
	}

	static VFilesystemReference toReference(String declared, boolean folder) {
		String path = declared.trim();
		while (path.startsWith("/")) {
			path = path.substring(1);
		}
		while (path.endsWith("/")) {
			path = path.substring(0, path.length() - 1);
		}
		String[] parts = path.split("/", 4);
		if (parts[0].isEmpty()) {
			throw new IllegalStateException("A GitHub declared path starts with the owner login: " + declared);
		}
		String owner = parts[0];
		List<GitHubPathComponent> steps = new ArrayList<GitHubPathComponent>();
		if (parts.length > 1 && parts[1].equalsIgnoreCase("projects")) {
			steps.add(new GitHubPathComponent(GitHubPathNodeType.SECTION, GitHubSection.PROJECTS.name()));
			if (parts.length > 2) {
				steps.add(new GitHubPathComponent(GitHubPathNodeType.PROJECT, number(parts[2], declared)));
			}
			if (parts.length > 3) {
				throw new IllegalStateException("A GitHub project is the end of a declared path: " + declared);
			}
		} else if (parts.length > 1) {
			steps.add(new GitHubPathComponent(GitHubPathNodeType.REPOSITORY, parts[1]));
			if (parts.length > 2) {
				GitHubSection section = section(parts[2], declared);
				if (section.isOwnerSection()) {
					throw new IllegalStateException("The Projects are under the owner, not a repository: " + declared);
				}
				steps.add(new GitHubPathComponent(GitHubPathNodeType.SECTION, section.name()));
				if (parts.length > 3) {
					String rest = parts[3];
					switch (section) {
					case SOURCES:
						steps.add(new GitHubPathComponent(
								folder ? GitHubPathNodeType.SOURCE_FOLDER : GitHubPathNodeType.SOURCE_FILE, rest));
						break;
					case ISSUES:
						steps.add(new GitHubPathComponent(GitHubPathNodeType.ISSUE, number(rest, declared)));
						break;
					case PULL_REQUESTS:
						steps.add(new GitHubPathComponent(GitHubPathNodeType.PULL_REQUEST, number(rest, declared)));
						break;
					case DISCUSSIONS:
						steps.add(new GitHubPathComponent(GitHubPathNodeType.DISCUSSION, number(rest, declared)));
						break;
					default:
						throw new IllegalStateException(
								"A GitHub declared path ends at the " + section.name().toLowerCase() + " section: " + declared);
					}
				}
			}
		}
		boolean isFolder = steps.isEmpty() || steps.get(steps.size() - 1).type.isFolder();
		if (isFolder != folder) {
			throw new IllegalStateException("The GitHub declared path " + declared + " is "
					+ (isFolder ? "a folder, declare it folder: true" : "a document, declare it folder: false"));
		}
		return GitHubNavigationUtil.toReference(owner, steps, null);
	}

	private static String number(String value, String declared) {
		try {
			return String.valueOf(Integer.parseInt(value.startsWith("#") ? value.substring(1) : value));
		} catch (NumberFormatException e) {
			throw new IllegalStateException("Not a GitHub number in the declared path " + declared, e);
		}
	}
}
