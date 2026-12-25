package ai.gebo.llms.chat.abstraction.layer.services.impl;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import ai.gebo.architecture.ai.model.GPromptUseInfo;
import ai.gebo.architecture.ai.service.IGPromptUseInfoDao;
import ai.gebo.architecture.ai.service.IGStaticPromptUseInfoProvider;
import ai.gebo.architecture.patterns.GAbstractRuntimeConfigurationDao;

@Component
@Scope("singleton")
public class GPromptUseInfoDaoImpl extends GAbstractRuntimeConfigurationDao<GPromptUseInfo>
		implements IGPromptUseInfoDao {
	/** The declared uses are read before the instance logger exists. */
	private static final Logger DECLARED_LOGGER = LoggerFactory.getLogger(GPromptUseInfoDaoImpl.class);

	public GPromptUseInfoDaoImpl(@Autowired(required = false) List<IGStaticPromptUseInfoProvider> staticProviders) {
		super(declared(staticProviders), null);

	}

	private static List<GPromptUseInfo> declared(List<IGStaticPromptUseInfoProvider> staticProviders) {
		if (staticProviders == null || staticProviders.isEmpty())
			return List.of();
		List<GPromptUseInfo> out = new ArrayList<GPromptUseInfo>();
		// a provider registered twice by its configuration reaches this list twice
		List<IGStaticPromptUseInfoProvider> read = new ArrayList<IGStaticPromptUseInfoProvider>();
		for (IGStaticPromptUseInfoProvider provider : staticProviders) {
			if (read.contains(provider)) {
				if (DECLARED_LOGGER.isDebugEnabled()) {
					DECLARED_LOGGER.debug("Skipping a second registration of the prompt uses provider:"
							+ provider.getClass().getName());
				}
				continue;
			}
			read.add(provider);
			out.addAll(provider.uses());
		}
		if (DECLARED_LOGGER.isDebugEnabled()) {
			DECLARED_LOGGER.debug("Declared prompt uses:" + out.size() + " from " + read.size() + " provider(s)");
		}
		return out;
	}

	@Override
	public GPromptUseInfo findByCode(String code) {
		return findByPredicate(x -> x.getCode().equals(code));
	}

	@Override
	public List<GPromptUseInfo> findByModule(String module) {
		return findListByPredicate(x -> x.getModule() != null && x.getModule().equals(module));
	}

}
