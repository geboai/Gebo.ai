package ai.gebo.multilanguage.support.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tools.jackson.core.util.DefaultIndenter;
import tools.jackson.core.util.DefaultPrettyPrinter;
import tools.jackson.core.util.Separators;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.ObjectWriter;

import ai.gebo.multilanguage.support.model.UIExistingText;
import ai.gebo.multilanguage.support.repository.UIExistingTextRepository;

@Service

public class UIExistingTextService {
	/** Where the download puts the recorded texts whose file it cannot tell. */
	public final static String UNASSIGNED_FILE = "unassigned.json";
	private final static Logger LOGGER = LoggerFactory.getLogger(UIExistingTextService.class);
	private final UIExistingTextRepository repository;
	private final IExistingBundledTextResourcesDao existingBundleDao;

	public UIExistingTextService(@Autowired(required = false) IExistingBundledTextResourcesDao existingBundleDao,
			UIExistingTextRepository repository) {
		this.repository = repository;
		this.existingBundleDao = existingBundleDao;
	}

	/**
	 * The bundled texts with the recorded ones over them, each in the file of the sources it
	 * belongs to. A recorded text goes where its component is, or else with its entity, or else with
	 * its module when a single file has it; the others are in {@link #UNASSIGNED_FILE}.
	 */
	public LinkedHashMap<String, LinkedHashMap<String, Object>> getCurrentLanguageResourcesBySource() {
		final LinkedHashMap<String, LinkedHashMap<String, Object>> files = new LinkedHashMap<>();
		if (this.existingBundleDao != null) {
			files.putAll(this.existingBundleDao.getEnglishResourcesBySource());
		}
		final LinkedHashMap<String, Object> unassigned = new LinkedHashMap<>();
		// placed on the bundled texts alone, so that the order of the recorded ones does not matter
		final List<UIExistingText> recorded = repository.findAll();
		final List<String> owners = recorded.stream().map(text -> findOwner(files, text)).toList();
		for (int i = 0; i < recorded.size(); i++) {
			UIExistingText text = recorded.get(i);
			String owner = owners.get(i);
			if (owner == null) {
				LOGGER.debug("No file known for the recorded text {}", text.getId());
			}
			Map<String, Object> component = owner == null ? unassigned : files.get(owner);
			for (String key : List.of(text.getModuleId(), text.getEntityId(), text.getComponentId())) {
				component = child(component, key);
			}
			component.put(text.getFieldId(), text.getText());
		}
		if (!unassigned.isEmpty()) {
			files.put(UNASSIGNED_FILE, unassigned);
		}
		LOGGER.debug("{} recorded texts in the files {}", recorded.size(), files.keySet());
		return files;
	}

	private static String findOwner(LinkedHashMap<String, LinkedHashMap<String, Object>> files, UIExistingText text) {
		List<String> withModule = filesWith(files, text.getModuleId());
		List<String> withEntity = filesWith(files, text.getModuleId(), text.getEntityId());
		List<String> withComponent = filesWith(files, text.getModuleId(), text.getEntityId(), text.getComponentId());
		// the last file wins on the same text, so it is the one the UI shows
		if (!withComponent.isEmpty())
			return withComponent.getLast();
		if (!withEntity.isEmpty())
			return withEntity.getLast();
		return withModule.size() == 1 ? withModule.getFirst() : null;
	}

	private static List<String> filesWith(LinkedHashMap<String, LinkedHashMap<String, Object>> files, String... path) {
		return files.entrySet().stream().filter(file -> {
			Object node = file.getValue();
			for (String key : path) {
				node = node instanceof Map<?, ?> map ? map.get(key) : null;
			}
			return node instanceof Map;
		}).map(Map.Entry::getKey).toList();
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> child(Map<String, Object> parent, String key) {
		if (!(parent.get(key) instanceof Map)) {
			parent.put(key, new LinkedHashMap<String, Object>());
		}
		return (Map<String, Object>) parent.get(key);
	}

	/** A zip with the files of {@link #getCurrentLanguageResourcesBySource()}, to unpack over the sources. */
	public InputStream getCurrentLanguageResourcesArchive() throws IOException {
		// written as the language files are: two spaces, and no space before the colon
		DefaultPrettyPrinter printer = new DefaultPrettyPrinter(
				Separators.createDefaultInstance().withObjectNameValueSpacing(Separators.Spacing.AFTER))
				.withObjectIndenter(new DefaultIndenter("  ", "\n"));
		ObjectWriter writer = new ObjectMapper().writer().with(printer);
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(bos)) {
			for (Map.Entry<String, LinkedHashMap<String, Object>> file : getCurrentLanguageResourcesBySource().entrySet()) {
				zip.putNextEntry(new ZipEntry(file.getKey()));
				zip.write((writer.writeValueAsString(file.getValue()) + "\n").getBytes(StandardCharsets.UTF_8));
				zip.closeEntry();
			}
		}
		return new ByteArrayInputStream(bos.toByteArray());
	}

	public void update(List<UIExistingText> texts) {
		repository.saveAll(texts);
	}

}
