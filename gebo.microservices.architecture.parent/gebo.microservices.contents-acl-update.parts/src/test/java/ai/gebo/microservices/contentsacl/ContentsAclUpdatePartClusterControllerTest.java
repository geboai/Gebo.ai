/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.microservices.contentsacl;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import ai.gebo.core.contents.security.aclupdate.IGContentsAclUpdatePartService;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdatePartProgress;
import ai.gebo.core.contents.security.aclupdate.model.ContentsAclUpdateProgress;
import ai.gebo.microservices.cluster.GeboClusterParticipants;

/** What a content service answers to brain about its part of an update. */
class ContentsAclUpdatePartClusterControllerTest {
	private static final String BASE = "/api/cluster/ContentsAclUpdatePartController/";
	private static final String SCOPE = "{\"projectCodes\":[\"p\"]}";
	private final IGContentsAclUpdatePartService parts = mock(IGContentsAclUpdatePartService.class);
	private final GeboClusterParticipants participants = mock(GeboClusterParticipants.class);
	private final MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new ContentsAclUpdatePartClusterController(parts, participants)).build();

	@BeforeEach
	void setUp() {
		when(participants.isParticipantAddress(any())).thenReturn(true);
	}

	@Test
	void aPartIsStartedOnTheProjectsAndFollowed() throws Exception {
		final ContentsAclUpdateProgress progress = new ContentsAclUpdateProgress();
		progress.setJobId("j");
		when(parts.startPart(argThat(x -> x.getProjectCodes().equals(List.of("p")))))
				.thenReturn(new ContentsAclUpdatePartProgress(progress, false));
		when(parts.getPartProgress("j")).thenReturn(new ContentsAclUpdatePartProgress(progress, true));

		mvc.perform(post(BASE + "startContentsAclUpdatePart").contentType(MediaType.APPLICATION_JSON).content(SCOPE))
				.andExpect(status().isOk()).andExpect(jsonPath("$.progress.jobId").value("j"))
				.andExpect(jsonPath("$.progress.state").value("RUNNING"))
				.andExpect(jsonPath("$.contentsDone").value(false));
		mvc.perform(get(BASE + "getContentsAclUpdatePartProgress").param("jobId", "j")).andExpect(status().isOk())
				.andExpect(jsonPath("$.contentsDone").value(true));
		mvc.perform(post(BASE + "stopContentsAclUpdatePart").param("jobId", "j").param("restore", "true"))
				.andExpect(status().isOk());
		verify(parts).stopPart("j", true);
	}

	@Test
	void aRefusalComesWithItsReason() throws Exception {
		when(parts.startPart(any())).thenThrow(new IllegalStateException("being updated already"));

		mvc.perform(post(BASE + "startContentsAclUpdatePart").contentType(MediaType.APPLICATION_JSON).content(SCOPE)
				.accept(MediaType.APPLICATION_JSON)).andExpect(status().isConflict())
				.andExpect(content().string("being updated already"));
	}

	@Test
	void whoIsNotInTheClusterIsNotAnswered() throws Exception {
		when(participants.isParticipantAddress(any())).thenReturn(false);

		mvc.perform(post(BASE + "startContentsAclUpdatePart").contentType(MediaType.APPLICATION_JSON).content(SCOPE))
				.andExpect(status().isForbidden());
		mvc.perform(post(BASE + "completeContentsAclUpdatePart").param("jobId", "j")).andExpect(status().isForbidden());

		verifyNoInteractions(parts);
	}
}
