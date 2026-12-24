/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

package ai.gebo.llms.google_vertex.services;

import java.util.List;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vertexai.embedding.VertexAiEmbeddingConnectionDetails;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingModel;
import org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.llms.abstraction.layer.model.GEmbeddingModelType;
import ai.gebo.llms.abstraction.layer.services.GAbstractConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableEmbeddingModel;
import ai.gebo.llms.abstraction.layer.services.IGEmbeddingModelConfigurationSupportService;
import ai.gebo.llms.abstraction.layer.services.ILLMTypeFiltrerRepositoryPattern;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;
import ai.gebo.llms.abstraction.layer.services.ModelRuntimeConfigureHandler;
import ai.gebo.llms.abstraction.layer.vectorstores.IGVectorStoreFactoryProvider;
import ai.gebo.llms.google_vertex.model.GGoogleVertexEmbeddingModelChoice;
import ai.gebo.llms.google_vertex.model.GGoogleVertexEmbeddingModelConfig;
import ai.gebo.model.OperationStatus;
import ai.gebo.secrets.model.AbstractGeboSecretContent;
import ai.gebo.secrets.model.GeboTokenContent;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.crypting.services.GeboCryptSecretException;
import ai.gebo.secrets.services.IGeboSecretsAccessService;
import io.micrometer.observation.ObservationRegistry;
import lombok.AllArgsConstructor;

/**
 * AI generated comments
 * 
 * Service responsible for configuring and creating Google Vertex AI embedding
 * models.
 */
@Service
@AllArgsConstructor
public class GoogleVertexEmbeddingModelConfigurationSupportService implements
		IGEmbeddingModelConfigurationSupportService<GGoogleVertexEmbeddingModelChoice, GGoogleVertexEmbeddingModelConfig> {
	/**
	 * Static definition of the embedding model type with code and description.
	 */
	static final GEmbeddingModelType type = new GEmbeddingModelType();
	static {
		type.setCode("embedding-google-vertex");
		type.setDescription("Google vertex embedding models");
		type.setModelConfigurationClass(GGoogleVertexEmbeddingModelConfig.class.getName());
		type.setProviderId("google-vertex");
		type.setProviderName("Google Vertex AI");
	}

	/**
	 * The text embedding models this provider offers: the ones the Vertex embeddings page
	 * lists for the predict API the text embedding model calls
	 * (docs.cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-text-embeddings).
	 * gemini-embedding-001 (2026-11-27: multilingual, "up to 3072" dimensions, 3072 by
	 * default, 2048 tokens per text, called on predict) takes "a single input text" per
	 * request: its requests go one text at a time ({@link SingleTextEmbeddingModel}). It
	 * "unifies the previously specialized models like text-embedding-005 and
	 * text-multilingual-embedding-002", which retire on April 1, 2027 (model-versions).
	 * gemini-embedding-2 is not offered: the pages do not say it takes the predict API.
	 * Spring AI's {@code VertexAiTextEmbeddingModelName} still names text-embedding-004,
	 * which the page no longer lists.
	 */
	static final List<GGoogleVertexEmbeddingModelChoice> choices = List.of(
			choice("gemini-embedding-001",
					"Gemini embedding 001, multilingual (3072 dimensions, 2048 tokens, one text per request)"),
			choice("text-multilingual-embedding-002",
					"Text multilingual embedding 002 (768 dimensions, 2048 tokens; retires April 1, 2027)"),
			choice("text-embedding-005",
					"Text embedding 005, English and code (768 dimensions, 2048 tokens; retires April 1, 2027)"));

	static GGoogleVertexEmbeddingModelChoice choice(String code, String description) {
		GGoogleVertexEmbeddingModelChoice choice = new GGoogleVertexEmbeddingModelChoice();
		choice.setCode(code);
		choice.setDescription(description);
		choice.setContextLength(2048);
		choice.setInformativeUrl("https://docs.cloud.google.com/vertex-ai/generative-ai/docs/embeddings/get-text-embeddings");
		return choice;
	}

	/**
	 * Provider for vector store factories.
	 */
	final IGVectorStoreFactoryProvider vectorStoreFactoryProvider;

	/**
	 * Utility for configuring Vertex AI connections.
	 */
	final VertexAIConfigurator configurator;
	final ModelRuntimeConfigureHandler configureHandler;
	final ILLMTypeFiltrerRepositoryPattern llmTypeFiltrerRepoPattern;
	final ObservationRegistry observationRegistry;
	/**
	 * Inner class that implements a configurable Google Vertex embedding model.
	 */
	class GoogleVertexConfigurableEmbeddingModel
			extends GAbstractConfigurableEmbeddingModel<GGoogleVertexEmbeddingModelConfig, EmbeddingModel> {

		/**
		 * Constructor for the embedding model.
		 *
		 * @throws LLMConfigException if there's an issue with the model configuration
		 */
		public GoogleVertexConfigurableEmbeddingModel() throws LLMConfigException {
			super(GoogleVertexEmbeddingModelConfigurationSupportService.this.vectorStoreFactoryProvider,
					GoogleVertexEmbeddingModelConfigurationSupportService.this.observationRegistry);

		}

		/**
		 * Configures the Vertex AI text embedding model based on the provided
		 * configuration.
		 * 
		 * @param config the configuration for the model
		 * @param type   the embedding model type
		 * @return a configured VertexAiTextEmbeddingModel, sending one text per request
		 *         where the model takes no more ({@link SingleTextEmbeddingModel})
		 * @throws LLMConfigException if there's an issue with the model configuration
		 */
		@Override
		protected EmbeddingModel configureModel(GGoogleVertexEmbeddingModelConfig config,
				GEmbeddingModelType type) throws LLMConfigException {

			org.springframework.ai.vertexai.embedding.text.VertexAiTextEmbeddingOptions.Builder oBuilder = VertexAiTextEmbeddingOptions
					.builder();
			if (config.getChoosedModel() != null) {
				oBuilder = oBuilder.model(config.getChoosedModel().getCode());
			}
			VertexAiEmbeddingConnectionDetails connectionDetails = configurator
					.createVertexAiEmbeddingConnectionDetails(config.getApiSecretCode(), config.getBaseUrl());
			VertexAiTextEmbeddingOptions options = oBuilder.build();
			VertexAiTextEmbeddingModel model = new VertexAiTextEmbeddingModel(connectionDetails, options,
					new org.springframework.core.retry.RetryTemplate(), observationRegistry);
			return SingleTextEmbeddingModel.forModel(options.getModel(), model);
		}

	};

	

	/**
	 * Returns the embedding model type for Google Vertex.
	 * 
	 * @return the embedding model type
	 */
	@Override
	public GEmbeddingModelType getType() {

		return type;
	}

	/**
	 * Creates a new configurable embedding model with the given configuration.
	 * 
	 * @param config the configuration for the model
	 * @return a configured embedding model
	 * @throws LLMConfigException if there's an issue with the model configuration
	 */
	@Override
	public IGConfigurableEmbeddingModel<GGoogleVertexEmbeddingModelConfig> create(
			GGoogleVertexEmbeddingModelConfig config) throws LLMConfigException {
		GoogleVertexConfigurableEmbeddingModel model = new GoogleVertexConfigurableEmbeddingModel();
		model.initialize(config, type);
		return model;
	}

	/**
	 * Returns the list of available model choices for Google Vertex embedding.
	 * 
	 * @param config the current configuration
	 * @return operation status containing the list of model choices
	 */
	@Override
	public OperationStatus<List<GGoogleVertexEmbeddingModelChoice>> getModelChoices(
			GGoogleVertexEmbeddingModelConfig config) {

		return OperationStatus.of(choices);
	}

	/**
	 * Creates a base configuration for a Google Vertex embedding model with the
	 * specified model name.
	 * 
	 * @param presetModel the name of the model to use
	 * @return a basic configuration for the specified model
	 */
	@Override
	public GGoogleVertexEmbeddingModelConfig createBaseConfiguration(String presetModel) {
		GGoogleVertexEmbeddingModelConfig clean = new GGoogleVertexEmbeddingModelConfig();
		clean.setModelTypeCode(getType().getCode());
		clean.setChoosedModel(new GGoogleVertexEmbeddingModelChoice());
		clean.getChoosedModel().setCode(presetModel);
		clean.getChoosedModel().setDescription("embedding model " + presetModel);
		clean.setDescription("Google vertex  embedding model " + presetModel);
		clean.setModelTypeCode(getType().getCode());
		return clean;
	}

	@Override
	public OperationStatus<GGoogleVertexEmbeddingModelConfig> insertAndConfigure(
			GGoogleVertexEmbeddingModelConfig config) throws GeboPersistenceException, LLMConfigException {
		
		return configureHandler.insertAndConfigure(config, type);
	}

}