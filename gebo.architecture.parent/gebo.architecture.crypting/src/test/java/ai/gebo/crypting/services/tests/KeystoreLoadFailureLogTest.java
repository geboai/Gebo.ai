/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.crypting.services.tests;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import ai.gebo.crypting.config.GeboCryptingConfig;
import ai.gebo.crypting.config.KeyStoreConfig;
import ai.gebo.crypting.services.impl.GeboCryptingServiceImpl;

/**
 * A custom keystore that fails to load is logged without its passwords.
 */
public class KeystoreLoadFailureLogTest {
	private static final String STORE_PASSWORD = "Wrong-Store-Secret-4711";
	private static final String KEY_PASSWORD = "Wrong-Key-Secret-0815";
	private final Logger logger = (Logger) LoggerFactory.getLogger(GeboCryptingServiceImpl.class);
	private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
	private Field keystoreField;
	private Object savedKeystore;

	@BeforeEach
	void setUp() throws Exception {
		appender.start();
		logger.addAppender(appender);
		// the service keeps the loaded keystore in a static field: start without one
		// and give back whatever another test of this JVM loaded
		keystoreField = GeboCryptingServiceImpl.class.getDeclaredField("_keystore");
		keystoreField.setAccessible(true);
		savedKeystore = keystoreField.get(null);
		keystoreField.set(null, null);
	}

	@AfterEach
	void tearDown() throws Exception {
		keystoreField.set(null, savedKeystore);
		logger.detachAppender(appender);
	}

	@Test
	public void failingCustomKeystoreLogsNoPassword(@TempDir Path tempDir) throws Exception {
		Path keystoreFile = tempDir.resolve("custom.gebo.ai.ks");
		try (InputStream is = GeboCryptingServiceImpl.class.getResourceAsStream("/keystore/bundled.gebo.ai.ks")) {
			Files.copy(is, keystoreFile);
		}
		KeyStoreConfig keystoreConfig = new KeyStoreConfig();
		keystoreConfig.setKeyStoreType("PKCS12");
		keystoreConfig.setKeyStorePath(keystoreFile.toString());
		keystoreConfig.setKeyAlgorithm("AES");
		keystoreConfig.setKeyName("gebo.ai.key");
		keystoreConfig.setKeyStorePassword(STORE_PASSWORD);
		keystoreConfig.setKeyPassword(KEY_PASSWORD);
		GeboCryptingConfig config = new GeboCryptingConfig();
		config.setKeystoreConfig(keystoreConfig);

		GeboCryptingServiceImpl service = new GeboCryptingServiceImpl(config);
		assertThrows(RuntimeException.class, () -> service.onApplicationEvent(null));

		List<String> logged = appender.list.stream().map(e -> {
			String text = e.getFormattedMessage();
			if (e.getThrowableProxy() != null) {
				text += " " + e.getThrowableProxy().getMessage();
			}
			return text;
		}).collect(Collectors.toList());
		String allLogged = String.join("\n", logged);
		assertFalse(allLogged.contains(STORE_PASSWORD), "The keystore password must not be logged");
		assertFalse(allLogged.contains(KEY_PASSWORD), "The key password must not be logged");
		assertTrue(allLogged.contains(keystoreFile.toString()), "The failing keystore path is still logged");
	}
}
