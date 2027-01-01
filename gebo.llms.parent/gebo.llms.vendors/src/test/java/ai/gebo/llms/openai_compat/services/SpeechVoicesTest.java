/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */


package ai.gebo.llms.openai_compat.services;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

import ai.gebo.llms.abstraction.layer.services.IGConfigurableTextToSpeechModel;
import ai.gebo.llms.abstraction.layer.services.IGLlmsServiceClientsProviderFactory;
import ai.gebo.llms.models.metainfos.GProviderModelsLibrary;
import ai.gebo.llms.models.metainfos.config.ModelsLibraryConfig;
import ai.gebo.llms.models.metainfos.impl.GModelsLibraryDaoImpl;
import ai.gebo.llms.openai_compat.config.OpenRouterModelsLibrary;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPITextToSpeechModelChoice;
import ai.gebo.llms.openai_compat.model.GenericOpenAIAPITextToSpeechModelConfig;
import ai.gebo.llms.openai_compat.modeltypes.GenericOpenAITextToSpeechModelType;
import ai.gebo.openrouter.client.model.OpenRouterModel;
import ai.gebo.security.model.UserInfosImpl;
import ai.gebo.security.services.IGSecurityService;
import okhttp3.Interceptor;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * A speech model is asked for a voice it is published with, in the language of the
 * person listening. The names are the ones of openrouter.ai/api/v1/models (2027-01-01).
 */
class SpeechVoicesTest {
	private static final List<String> MAI = List.of("cs-CZ-Grant:MAI-Voice-2.1", "en-AU-Isla:MAI-Voice-2.1",
			"it-IT-Rosa:MAI-Voice-2.1", "pt-BR-Caio:MAI-Voice-2.1", "pt-PT-Rui:MAI-Voice-2.1");
	private static final List<String> AURA = List.of("aura-2-thalia-en", "aura-2-agathe-fr", "aura-2-cesare-it");
	private static final List<String> KOKORO = List.of("af_alloy", "bf_emma", "if_sara", "zf_xiaobei");
	private static final List<String> GEMINI = List.of("Zephyr", "Puck", "Charon");
	private static final byte[] SOUND = { 1, 2, 3 };

	private final List<JsonNode> asked = new CopyOnWriteArrayList<>();
	private final IGSecurityService security = mock(IGSecurityService.class);
	private HttpServer provider;

	@BeforeEach
	void setUp() throws Exception {
		provider = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		provider.createContext("/", exchange -> {
			asked.add(JsonMapper.shared().readTree(exchange.getRequestBody().readAllBytes()));
			exchange.getResponseHeaders().add("Content-Type", "audio/mpeg");
			exchange.sendResponseHeaders(200, SOUND.length);
			exchange.getResponseBody().write(SOUND);
			exchange.close();
		});
		provider.start();
	}

	@AfterEach
	void tearDown() {
		provider.stop(0);
	}

	@Test
	void theVoiceSpeaksTheLanguage() {
		assertEquals("it-IT-Rosa:MAI-Voice-2.1", SpeechVoices.choose(MAI, "it"));
		assertEquals("aura-2-cesare-it", SpeechVoices.choose(AURA, "it"));
		assertEquals("if_sara", SpeechVoices.choose(KOKORO, "it"));
		assertEquals("nb-NO-Grant:MAI-Voice-2.1",
				SpeechVoices.choose(List.of("en-AU-Isla:MAI-Voice-2.1", "nb-NO-Grant:MAI-Voice-2.1"), "no"));
		assertEquals("zf_xiaobei", SpeechVoices.choose(KOKORO, "zh-Hant"));
		assertEquals("x-aurora_pt_br", SpeechVoices.choose(List.of("x-farol_pt", "x-aurora_pt_br"), "pt-BR"));
	}

	@Test
	void theRegionOfTheLanguageWins() {
		assertEquals("pt-PT-Rui:MAI-Voice-2.1", SpeechVoices.choose(MAI, "pt-PT"));
		assertEquals("pt-BR-Caio:MAI-Voice-2.1", SpeechVoices.choose(MAI, "pt"));
	}

	@Test
	void withoutAVoiceOfTheLanguageAnEnglishOneElseTheFirst() {
		assertEquals("en-AU-Isla:MAI-Voice-2.1", SpeechVoices.choose(MAI, "el"));
		assertEquals("en-AU-Isla:MAI-Voice-2.1", SpeechVoices.choose(MAI, null));
		assertEquals("Zephyr", SpeechVoices.choose(GEMINI, "it"));
		assertNull(SpeechVoices.choose(List.of(), "it"));
		assertNull(SpeechVoices.choose(null, "it"));
	}

	@Test
	void eachPersonHearsTheirOwnLanguage() throws Exception {
		final IGConfigurableTextToSpeechModel<?> model = model("deepgram/aura-2", AURA);
		listener("it");
		assertArrayEquals(SOUND, model.call("Buongiorno").readAllBytes());
		listener("fr");
		model.call("Bonjour");

		assertEquals(List.of("aura-2-cesare-it", "aura-2-agathe-fr"), voicesAsked());
		final JsonNode first = asked.get(0);
		assertEquals("deepgram/aura-2", first.get("model").asString());
		assertEquals("Buongiorno", first.get("input").asString());
		assertEquals("mp3", first.get("response_format").asString());
	}

	@Test
	void withNobodyAskingTheVoiceIsStillOneOfTheModel() throws Exception {
		when(security.getCurrentUser()).thenThrow(new RuntimeException("No principal name set"));
		model("deepgram/aura-2", AURA).call("Hello");

		assertEquals(List.of("aura-2-thalia-en"), voicesAsked());
	}

	@Test
	void aFormatOfTheModelIsKeptWithItsVoice() throws Exception {
		listener("it");
		model("google/gemini-3.8-flash-tts", GEMINI).call("Ciao");

		assertEquals(List.of("Zephyr"), voicesAsked());
		assertEquals("pcm", asked.get(0).get("response_format").asString());
	}

	@Test
	void theVoiceARuleNamesAndTheOneOfAModelPublishingNoneAreUnchanged() throws Exception {
		listener("it");
		model("minimax/speech-2.8-hd", List.of("English_expressive_narrator")).call("Ciao");
		model("fish-audio/s3-pro", null).call("Ciao");

		assertEquals(List.of("alloy", "alloy"), voicesAsked());
	}

	private void listener(String language) {
		final UserInfosImpl person = new UserInfosImpl();
		person.setLangCode(language);
		when(security.getCurrentUser()).thenReturn(person);
	}

	private List<String> voicesAsked() {
		return asked.stream().map(body -> body.get("voice").asString()).toList();
	}

	private IGConfigurableTextToSpeechModel<?> model(String id, List<String> voices) throws Exception {
		final IGLlmsServiceClientsProviderFactory clients = mock(IGLlmsServiceClientsProviderFactory.class,
				RETURNS_DEEP_STUBS);
		when(clients.get(any()).getClientConfig().getReadTimeoutMs()).thenReturn(5_000L);
		final Interceptor none = chain -> chain.proceed(chain.request());
		when(clients.get(any()).getOkHttpRetryInterceptor()).thenReturn(none);
		final GenericOpenAITextToSpeechModelType type = new GenericOpenAITextToSpeechModelType();
		type.setCode("tts-openrouter.ai");
		type.setProviderId("openrouter.ai");
		type.setBaseUrl("http://127.0.0.1:" + provider.getAddress().getPort() + "/v1");
		final OpenRouterModel listed = new OpenRouterModel();
		listed.setId(id);
		listed.setSupportedVoices(voices);
		final GenericOpenAIAPITextToSpeechModelChoice choice = new GenericOpenAIAPITextToSpeechModelChoice();
		choice.setCode(id);
		// as it is read back from a saved configuration
		choice.setNativeModelMetaInfos(JsonMapper.shared().convertValue(listed, java.util.Map.class));
		final GenericOpenAIAPITextToSpeechModelConfig config = new GenericOpenAIAPITextToSpeechModelConfig();
		config.setCode("voice");
		config.setChoosedModel(choice);
		return new GenericOpenAIAPITextToSpeechModelConfigurationSupportService(type, null, null, null, clients, null,
				new GModelsLibraryDaoImpl(new ModelsLibraryConfig(),
						List.of(GProviderModelsLibrary.load(OpenRouterModelsLibrary.YML, OpenRouterModelsLibrary.PREFIX,
								OpenRouterModelsLibrary.class))),
				security).create(config);
	}
}
