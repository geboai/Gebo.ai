package ai.gebo.ui;

import org.springframework.stereotype.Service;

import ai.gebo.multilanguage.support.services.BundledTextResourcesDao;

/** The English texts of this UI: those of the reusable library and those of the administration. */
@Service
public class ExistingBundledTextResourcesDaoImpl extends BundledTextResourcesDao {

	public ExistingBundledTextResourcesDaoImpl() {
		super("/static/assets/i18n/en.json", "/static/assets/i18n-admin/en.json");
	}

}
