package ai.gebo.architecture.agents.services.impl;

import ai.gebo.acl.IGAclLifecycle;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import ai.gebo.architecture.agents.model.GAgentConfig;
import ai.gebo.architecture.agents.repository.AgentConfigRepository;
import ai.gebo.architecture.agents.services.IAgentConfigDao;
import ai.gebo.architecture.agents.services.IGDynamicAgentConfigDataSource;
import ai.gebo.architecture.patterns.GAbstractRuntimeConfigurationDao;
import ai.gebo.architecture.patterns.IGDynamicConfigurationSource;
import ai.gebo.architecture.persistence.GDynamicConfigurationSourceAdapter;
import ai.gebo.architecture.persistence.GeboPersistenceException;
import ai.gebo.architecture.persistence.IGPersistentObjectManager;

@Service
public class AgentConfigDaoImpl extends GAbstractRuntimeConfigurationDao<GAgentConfig> implements IAgentConfigDao {
	private static final Logger LOGGER = LoggerFactory.getLogger(AgentConfigDaoImpl.class);
	private final IGPersistentObjectManager persistentObjectManager;

	public AgentConfigDaoImpl(@Autowired(required = false) List<IGDynamicAgentConfigDataSource> dataSources,
			AgentConfigRepository agentsRepo, IGPersistentObjectManager persistentObjectManager,
			@Autowired(required = false) IGAclLifecycle aclLifecycle) {
		super(new ArrayList<>(), compose(dataSources, agentsRepo, aclLifecycle));
		this.persistentObjectManager = persistentObjectManager;

	}

	@Override
	public GAgentConfig findByCode(String code) {
		GAgentConfig config = dynamic.findByCode(code);
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("findByCode(" + code + ") agent config found:" + (config != null) + " readOnly:"
					+ (config != null ? config.getReadOnly() : null));
		}
		if (LOGGER.isTraceEnabled()) {
			LOGGER.trace("<AGENT_CONFIG code=" + code + ">");
			LOGGER.trace(String.valueOf(config));
			LOGGER.trace("</AGENT_CONFIG>");
		}
		return config;
	}

	private static IGDynamicConfigurationSource<GAgentConfig> compose(List<IGDynamicAgentConfigDataSource> dataSources,
			AgentConfigRepository agentsRepo, final IGAclLifecycle aclLifecycle) {
		IGDynamicConfigurationSource staticDss = new IGDynamicConfigurationSource<GAgentConfig>() {

			@Override
			public List<GAgentConfig> getConfigurations() {
				List<GAgentConfig> configurations = new ArrayList<>();
				if (dataSources != null) {
					for (IGDynamicAgentConfigDataSource ds : dataSources) {
						List<GAgentConfig> cfgs = ds.getConfigurations();
						if (LOGGER.isDebugEnabled()) {
							LOGGER.debug("Dynamic agent config data source " + ds.getClass().getName() + " contributed "
									+ (cfgs != null ? cfgs.size() : 0) + " read only configuration(s)");
						}
						for (GAgentConfig cfg : cfgs) {
							GAgentConfig clone = cfg.jsonClone();
							clone.setReadOnly(true);
							// declared in code, never stored: born with the ACL of its kind
							if (aclLifecycle != null) {
								aclLifecycle.beforeInsert(clone);
							}
							configurations.add(clone);
						}
					}
				}
				return configurations;
			}

			@Override
			public GAgentConfig findByCode(String code) {

				return getConfigurations().stream()
						.filter(x -> x.getCode() != null && code != null && x.getCode().equals(code)).findFirst()
						.orElse(null);
			}
		};
		return IGDynamicConfigurationSource.compose(staticDss, GDynamicConfigurationSourceAdapter.of(agentsRepo));
	}

	@Override
	public List<GAgentConfig> findByAgentServiceId(String id) {
		List<GAgentConfig> configs = findListByPredicate(
				x -> x.getAgentServiceId() != null && id != null && x.getAgentServiceId().equals(id));
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("findByAgentServiceId(" + id + ") matched " + (configs != null ? configs.size() : 0)
					+ " agent configuration(s)");
		}
		return configs;
	}

	@Override
	public GAgentConfig insert(GAgentConfig config) throws GeboPersistenceException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Inserting agent config code:" + (config != null ? config.getCode() : null));
		}
		if (config.getReadOnly() != null && config.getReadOnly())
			throw new GeboPersistenceException("This agentConfig cannot be inserted " + config);
		return persistentObjectManager.insert(config);
	}

	@Override
	public GAgentConfig update(GAgentConfig config) throws GeboPersistenceException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Updating agent config code:" + (config != null ? config.getCode() : null));
		}
		if (config.getReadOnly() != null && config.getReadOnly())
			throw new GeboPersistenceException("This agentConfig cannot be updated " + config);
		return persistentObjectManager.update(config);
	}

	@Override
	public void delete(GAgentConfig config) throws GeboPersistenceException {
		if (LOGGER.isDebugEnabled()) {
			LOGGER.debug("Deleting agent config code:" + (config != null ? config.getCode() : null));
		}
		if (config.getReadOnly() != null && config.getReadOnly())
			throw new GeboPersistenceException("This agentConfig cannot be deleted " + config);
		persistentObjectManager.delete(config);

	}
}
