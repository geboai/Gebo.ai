package ai.gebo.ui;

import org.springframework.stereotype.Service;

import ai.gebo.multilanguage.support.services.BundledTextResourcesDao;

/** The English texts of this UI: those of the reusable library and those of the administration. */
@Service
public class ExistingBundledTextResourcesDaoImpl extends BundledTextResourcesDao {

	public ExistingBundledTextResourcesDaoImpl() {
		super(new TextsFile("/static/assets/i18n/en.json", "gebo.ui/projects/gebo-ai-reusable-ui/src/assets/i18n/en.json"),
				new TextsFile("/static/assets/i18n-admin/en.json",
						"gebo.ui/projects/gebo-ai-admin-ui/src/assets/i18n/en.json"));
	}

}
