package ai.gebo.multilanguage.support.services;

import java.util.LinkedHashMap;

public interface IExistingBundledTextResourcesDao {
	public LinkedHashMap getAllEnglishResources();

	/**
	 * The same texts kept apart by the file each comes from, in the order they are merged.
	 * 
	 * @return the texts by the path of their file in the sources
	 */
	@SuppressWarnings("unchecked")
	public default LinkedHashMap<String, LinkedHashMap<String, Object>> getEnglishResourcesBySource() {
		LinkedHashMap<String, LinkedHashMap<String, Object>> bySource = new LinkedHashMap<>();
		LinkedHashMap<String, Object> all = getAllEnglishResources();
		if (all != null)
			bySource.put("en.json", all);
		return bySource;
	}
}
