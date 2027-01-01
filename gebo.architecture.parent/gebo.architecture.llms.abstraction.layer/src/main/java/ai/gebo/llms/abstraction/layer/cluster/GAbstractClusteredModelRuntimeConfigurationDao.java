/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.llms.abstraction.layer.cluster;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;

import ai.gebo.architecture.patterns.GAbstractRuntimeConfigurationDao;
import ai.gebo.architecture.patterns.IGDynamicConfigurationSource;
import ai.gebo.llms.abstraction.layer.model.GBaseModelConfig;
import ai.gebo.llms.abstraction.layer.model.GModelType;
import ai.gebo.llms.abstraction.layer.model.GModelVoiceCheck;
import ai.gebo.llms.abstraction.layer.model.IGVoiceCheckedConfig;
import ai.gebo.llms.abstraction.layer.services.GModelVoiceTests;
import ai.gebo.llms.abstraction.layer.model.GProviderDeal;
import ai.gebo.llms.abstraction.layer.services.IGConfigurableModel;
import ai.gebo.llms.abstraction.layer.services.IGProviderDealPricedModel;
import ai.gebo.llms.abstraction.layer.services.IGProviderDealService;
import ai.gebo.llms.abstraction.layer.services.IGRuntimeModelConfigurationDao;
import ai.gebo.llms.abstraction.layer.services.LLMConfigException;

/**
 * Base class for {@link IGRuntimeModelConfigurationDao} implementations that
 * manage live (remote-connection) LLM model clients and must stay consistent
 * across a cluster of application instances.
 * <p>
 * It keeps all the existing single-node behaviour of
 * {@link GAbstractRuntimeConfigurationDao} and layers on top the cluster-aware
 * variants of the mutating operations
 * ({@link #addRuntimeByConfigClustered(GBaseModelConfig)},
 * {@link #reconfigureByConfigClustered(GBaseModelConfig)},
 * {@link #deleteByCodeClustered(String)}). Each of these applies the change
 * locally (through the plain operation the subclass already implements) and then
 * asks the {@link GLlmModelClusterSynchronizer} to propagate it to the other
 * instances.
 * <p>
 * The synchronizer is optional ({@code required = false}): when the LLM cluster
 * infrastructure is absent the clustered operations degrade gracefully to plain
 * local operations. When present but clustering is disabled, the broadcast is a
 * no-op. Startup initialization and the application of <em>remote</em> events go
 * through the plain (non-clustered) operations, so they never re-broadcast.
 *
 * @param <IFacetype>   the live model client type managed by this DAO
 * @param <ModelConfig> the configuration type of the managed models
 */
public abstract class GAbstractClusteredModelRuntimeConfigurationDao<IFacetype extends IGConfigurableModel, ModelConfig extends GBaseModelConfig>
		extends GAbstractRuntimeConfigurationDao<IFacetype>
		implements IGRuntimeModelConfigurationDao<IFacetype, ModelConfig>, ApplicationListener<ContextRefreshedEvent> {

	@Autowired(required = false)
	protected GLlmModelClusterSynchronizer clusterSynchronizer;

	@Autowired
	protected ApplicationContext applicationContext;

	/** Associates the configured API keys with provider deals; optional. */
	@Autowired(required = false)
	protected IGProviderDealService providerDealService;

	private static final Logger LOGGER_DEALS = LoggerFactory
			.getLogger(GAbstractClusteredModelRuntimeConfigurationDao.class);

	/** The test calls of the models users set, logged under the runtime DAO's own category. */
	private final Logger LOGGER_TEST_CALLS = LoggerFactory.getLogger(getClass());

	protected GAbstractClusteredModelRuntimeConfigurationDao(List<IFacetype> staticConfigs,
			IGDynamicConfigurationSource<IFacetype> dynamic) {
		super(staticConfigs, dynamic);
	}

	/**
	 * @return the model family this DAO manages, used to route propagated events
	 *         back to the right DAO on remote instances.
	 */
	protected abstract GLlmModelClusterCategory getClusterCategory();

	/**
	 * Loads every persisted model of this family and brings each up at runtime.
	 * Invoked once, when {@link #applicationContext} itself finishes refreshing.
	 */
	protected abstract void initializeRuntimeModels();

	/**
	 * {@link ContextRefreshedEvent} bubbles up from every ancestor-to-descendant
	 * context in the hierarchy to every context's listeners - including the
	 * short-lived per-service child contexts Spring Cloud LoadBalancer creates on
	 * the first call to a {@code @LoadBalanced} client. Since model
	 * initialization itself calls out to load-balanced cluster clients (e.g. to
	 * fetch a secret), reacting unconditionally here would recurse: initializing
	 * a model triggers the client's first-ever call, which creates its
	 * LoadBalancer child context, whose own refresh republishes this same event
	 * up to this listener - forever, until the stack overflows. Only the
	 * event for this DAO's own context may proceed.
	 */
	@Override
	public final void onApplicationEvent(ContextRefreshedEvent event) {
		if (event.getApplicationContext() != applicationContext) {
			return;
		}
		initializeRuntimeModels();
		ensureProviderDealsOfRunningModels();
	}

	/**
	 * Associates the API key of every model brought up at startup with a deal of its
	 * provider, importing the price the provider's API gave with it, exactly as saving
	 * the model does: the models configured before the provider deals existed, or
	 * while their store was unavailable, get covered without being saved again.
	 * <p>
	 * Idempotent, so running on every instance of a cluster is harmless. Runs in the
	 * background: a first association may read the key's spending limits from the
	 * provider's API, and startup must not wait on the network. Best effort, as the
	 * association itself.
	 */
	protected void ensureProviderDealsOfRunningModels() {
		if (providerDealService == null) {
			return;
		}
		try {
			ensureProviderDealsOfRunningModelsUnguarded();
		} catch (Throwable e) {
			LOGGER_DEALS.error("Cannot check the provider deals of the " + getClusterCategory()
					+ " models running at startup, the models run all the same", e);
		}
	}

	@SuppressWarnings("unchecked")
	private void ensureProviderDealsOfRunningModelsUnguarded() {
		List<IFacetype> models = new ArrayList<>(getConfigurations());
		if (models.isEmpty()) {
			return;
		}
		Thread.ofVirtual().name("provider-deals-startup-" + getClusterCategory()).start(() -> {
			int associated = 0;
			for (IFacetype model : models) {
				try {
					if (model.getConfig() != null) {
						ensureProviderDeal((ModelConfig) model.getConfig());
						associated++;
					}
				} catch (Throwable e) {
					LOGGER_DEALS.error("Cannot associate the model code=" + model.getCode()
							+ " with a provider deal at startup", e);
				}
			}
			LOGGER_DEALS.info("Checked the provider deals of " + associated + " " + getClusterCategory()
					+ " model(s) running at startup");
		});
	}

	/**
	 * Adds the model a user sets and makes its test call
	 * ({@link IGConfigurableModel#testCall()}) before anything else hears of it: a model
	 * the provider refuses is removed again and the error reported, so it is neither
	 * associated with a provider deal nor sent to the other instances.
	 */
	@Override
	public void addRuntimeByConfigClustered(ModelConfig config) throws LLMConfigException {
		// what the voice of a new model does is found out, never told by who adds it
		if (config instanceof IGVoiceCheckedConfig voice) {
			voice.setVoiceCheck(null);
		}
		addRuntimeByConfig(config);
		IFacetype added = findByCode(config.getCode());
		if (added != null) {
			try {
				added.testCall();
				voiceChecked(config, true);
			} catch (LLMConfigException | RuntimeException e) {
				if (LOGGER_TEST_CALLS.isDebugEnabled()) {
					LOGGER_TEST_CALLS.debug("Model code=" + config.getCode() + " failed its test call, it is removed");
				}
				try {
					deleteByCode(config.getCode());
				} catch (Throwable th) {
					LOGGER_TEST_CALLS.error("Cannot remove the model code=" + config.getCode()
							+ " that failed its test call", th);
				}
				throw e;
			}
		}
		ensureProviderDeal(config);
		if (clusterSynchronizer != null) {
			clusterSynchronizer.broadcastAdd(getClusterCategory(), config);
		}
	}

	/**
	 * Reconfigures the model a user changes and makes its test call
	 * ({@link IGConfigurableModel#testCall()}): a change the provider refuses is undone -
	 * the model goes back to the configuration it had - and the error reported, so it
	 * is neither saved by the caller nor sent to the other instances.
	 */
	@SuppressWarnings("unchecked")
	@Override
	public void reconfigureByConfigClustered(ModelConfig config) throws LLMConfigException {
		IFacetype handler = findByCode(config.getCode());
		if (handler != null) {
			final ModelConfig previous = (ModelConfig) handler.getConfig();
			if (config instanceof IGVoiceCheckedConfig voice) {
				// what was found out stands while the model and its address stay the same
				final GModelVoiceCheck known = previous instanceof IGVoiceCheckedConfig before
						&& GModelVoiceTests.standsFor(before.getVoiceCheck(), config) ? before.getVoiceCheck() : null;
				voice.setVoiceCheck(known);
			}
			final boolean known = config instanceof IGVoiceCheckedConfig voice && voice.getVoiceCheck() != null;
			handler.reconfigure(config);
			try {
				handler.testCall();
				if (!known) {
					voiceChecked(config, false);
				}
			} catch (LLMConfigException | RuntimeException e) {
				if (LOGGER_TEST_CALLS.isDebugEnabled()) {
					LOGGER_TEST_CALLS.debug("Model code=" + config.getCode()
							+ " failed its test call, it goes back to its previous configuration");
				}
				if (previous != null) {
					try {
						handler.reconfigure(previous);
					} catch (Throwable th) {
						LOGGER_TEST_CALLS.error("Cannot bring the model code=" + config.getCode()
								+ " back to its previous configuration after a failed test call", th);
					}
				}
				throw e;
			}
		}
		ensureProviderDeal(config);
		if (clusterSynchronizer != null) {
			clusterSynchronizer.broadcastUpdate(getClusterCategory(), config);
		}
	}

	/**
	 * Called when the voice of a model being set was just tried, before its configuration
	 * goes anywhere.
	 *
	 * @param added whether the model is a new one
	 */
	protected void voiceChecked(ModelConfig config, boolean added) {
	}

	/**
	 * Tries the voice of a running model again, as an administrator asks: the model stays
	 * as it is whatever comes out, and the other instances get the result.
	 *
	 * @return the configuration with the result, for the caller to store; null when no
	 *         such model is running
	 */
	@SuppressWarnings("unchecked")
	public ModelConfig checkVoiceByCodeClustered(String code) {
		final IFacetype handler = findByCode(code);
		if (handler == null || !(handler.getConfig() instanceof IGVoiceCheckedConfig voice)) {
			return null;
		}
		voice.setVoiceCheck(handler.checkVoice());
		final ModelConfig config = (ModelConfig) handler.getConfig();
		if (clusterSynchronizer != null) {
			clusterSynchronizer.broadcastUpdate(getClusterCategory(), config);
		}
		return config;
	}

	/**
	 * Makes sure the API key chosen for the model, or the NO_API_KEY pseudo key for a
	 * model without one, is covered by a deal of the model's real provider, and
	 * imports into that deal the price the provider's API gave with the model, if
	 * any. Runs on the configuring instance only: these clustered
	 * operations are the user's configuration, while startup and the replicas apply
	 * the plain operations, so a configuration change is associated exactly once.
	 * <p>
	 * Best effort: the association is bookkeeping, so any failure is logged and never
	 * fails the model configuration.
	 */
	protected void ensureProviderDeal(ModelConfig config) {
		if (providerDealService == null || config == null) {
			return;
		}
		try {
			// A configuration without API key is covered by the provider's deal
			// holding the NO_API_KEY pseudo key.
			String secretCode = GProviderDeal.coveredKey(config.getApiSecretCode());
			IFacetype model = findByCode(config.getCode());
			GModelType type = model != null ? model.getType() : null;
			String providerId = type != null ? type.getProviderId() : null;
			if (providerId == null || providerId.isBlank()) {
				LOGGER_DEALS.warn("Model code=" + config.getCode() + " of type=" + config.getModelTypeCode()
						+ " declares no provider, its API key is not associated with a provider deal");
				return;
			}
			providerDealService.ensureDeal(providerId, secretCode);
			// The price the provider's API gave with the chosen model, if any, becomes the
			// deal's price of the model unless the admin set one.
			if (model != null && model.getProviderApiPricingConditions() != null) {
				providerDealService.importModelPricing(providerId, secretCode, model.safeGetModelCode(),
						model.getProviderApiPricingConditions());
			}
		} catch (Throwable e) {
			LOGGER_DEALS.error("Cannot associate the API key of model code=" + config.getCode()
					+ " with a provider deal, the model is configured all the same", e);
		}
	}

	/**
	 * Attaches the provider deals to a model this DAO registers, so that its
	 * {@code getPricingConditions()} returns the price of the deal covering its API
	 * key; to be called on every path registering a model, before any wrapping. A
	 * model not implementing {@link IGProviderDealPricedModel} stays priced by its
	 * configuration.
	 */
	protected void attachProviderDealPricing(IGConfigurableModel model) {
		// Best effort: registering the model must never depend on its pricing.
		try {
			attachProviderDealPricingUnguarded(model);
		} catch (Throwable e) {
			LOGGER_DEALS.error("Cannot attach the provider deals to a model, it is priced by the provider API only", e);
		}
	}

	private void attachProviderDealPricingUnguarded(IGConfigurableModel model) {
		if (model instanceof IGProviderDealPricedModel priced) {
			priced.setProviderDealService(providerDealService);
			if (LOGGER_DEALS.isDebugEnabled()) {
				LOGGER_DEALS.debug("Model code=" + model.getCode() + " priced by the provider deals: "
						+ (providerDealService != null ? "yes" : "no, no deals service"));
			}
		} else if (model != null && LOGGER_DEALS.isDebugEnabled()) {
			LOGGER_DEALS.debug("Model code=" + model.getCode() + " of class=" + model.getClass().getName()
					+ " is priced by the provider API only");
		}
	}

	@Override
	public void deleteByCodeClustered(String code) throws LLMConfigException {
		deleteByCode(code);
		if (clusterSynchronizer != null) {
			clusterSynchronizer.broadcastDelete(getClusterCategory(), code);
		}
	}
}
