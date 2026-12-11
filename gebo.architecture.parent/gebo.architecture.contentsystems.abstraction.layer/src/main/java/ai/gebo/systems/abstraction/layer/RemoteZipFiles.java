/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses 
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
package ai.gebo.systems.abstraction.layer;

import java.io.FilterInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ai.gebo.architecture.contenthandling.interfaces.GeboContentHandlerSystemException;
import ai.gebo.knlowledgebase.model.contents.GDocumentReference;

/**
 * The zip files a remote data source holds, opened to read the files in them: one
 * level, a zip inside a zip stays a file.
 * <p>
 * A zip has to be taken whole from the source to read any file of it. The files of
 * one are read one after the other, so the zip is kept on the disk for
 * {@link #KEPT_SECONDS} seconds after its last reading, within
 * {@link #KEPT_BYTES} for all of them, instead of being taken again for each.
 */
final class RemoteZipFiles {
	private static final Logger LOGGER = LoggerFactory.getLogger(RemoteZipFiles.class);
	/** How long a zip nobody reads is kept on the disk. */
	static final int KEPT_SECONDS = 120;
	/** How much of the zips nobody reads is kept on the disk, all together. */
	static final long KEPT_BYTES = 1L << 30;
	/** The largest zip that is taken from a source to be opened. */
	static final long LARGEST_BYTES = 4L << 30;
	/** The names of the files of a zip that says no encoding, as most programs wrote them before UTF-8. */
	private static final String NAMES_WITHOUT_ENCODING = "IBM437";

	/** A file of a zip: its path in it, as the zip writes it, and its size; -1 when the zip does not say. */
	record Entry(String path, long size) {
	}

	/** A zip that cannot be opened: damaged, too large, or no zip at all. */
	static final class NotOpenedException extends IOException {
		private static final long serialVersionUID = 1L;

		NotOpenedException(String message, Throwable cause) {
			super(message, cause);
		}
	}

	/** Takes a zip from its source. */
	@FunctionalInterface
	interface Source {
		InputStream open() throws IOException, GeboContentHandlerSystemException;
	}

	/** A zip on the disk, and who is reading it. */
	private static final class Kept {
		final Path file;
		final long size;
		int readers = 1;
		long lastRead = System.nanoTime();

		Kept(Path file, long size) {
			this.file = file;
			this.size = size;
		}
	}

	/** By what identifies the zip and its version, the one read longest ago first. */
	private static final Map<String, Kept> KEPT = new LinkedHashMap<String, Kept>(16, 0.75f, true);
	/** One zip is taken once, however many ask for it at the same time. */
	private static final Object[] TAKING = new Object[32];
	static {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			synchronized (KEPT) {
				KEPT.values().forEach(kept -> kept.file.toFile().delete());
			}
		}, "gebo-remote-zips-cleanup"));
		for (int i = 0; i < TAKING.length; i++) {
			TAKING[i] = new Object();
		}
	}
	private static final Executor LATER = CompletableFuture.delayedExecutor(KEPT_SECONDS + 1, TimeUnit.SECONDS);
	private static final AtomicBoolean SWEEP_AWAITED = new AtomicBoolean(false);

	private RemoteZipFiles() {
	}

	/** Whether a document of a source is a zip. */
	static boolean isZip(GDocumentReference document) {
		final String name = document.getName() != null ? document.getName().toLowerCase(Locale.ROOT) : "";
		final String type = document.getContentType() != null ? document.getContentType().toLowerCase(Locale.ROOT) : "";
		return name.endsWith(".zip") || type.startsWith("application/zip") || type.startsWith("application/x-zip");
	}

	/**
	 * What identifies a zip as it is now: its code and when it was changed. Null when
	 * the source does not say when: nothing of it is kept then.
	 */
	static String versionOf(String zipCode, Date changed) {
		return zipCode != null && changed != null ? zipCode + "|" + changed.getTime() : null;
	}

	/**
	 * The files of a zip, in their order in it, the folders left out.
	 *
	 * @param version what {@link #versionOf} gives
	 * @throws NotOpenedException when it cannot be opened
	 */
	static List<Entry> entriesOf(String version, Source source)
			throws IOException, GeboContentHandlerSystemException {
		final Kept kept = take(version, source);
		try (ZipFile zip = open(kept.file)) {
			final Map<String, Entry> files = new LinkedHashMap<String, Entry>();
			final Enumeration<? extends ZipEntry> entries = zip.entries();
			while (entries.hasMoreElements()) {
				final ZipEntry entry = entries.nextElement();
				if (!entry.isDirectory()) {
					files.putIfAbsent(entry.getName(), new Entry(entry.getName(), entry.getSize()));
				}
			}
			return List.copyOf(files.values());
		} finally {
			release(version, kept);
		}
	}

	/** The content of a file of a zip, by its path in it; who reads it closes it. */
	static InputStream contentOf(String version, String path, Source source)
			throws IOException, GeboContentHandlerSystemException {
		final Kept kept = take(version, source);
		ZipFile opened = null;
		try {
			opened = open(kept.file);
			final ZipFile zip = opened;
			final ZipEntry entry = zip.getEntry(path);
			if (entry == null) {
				throw new IOException("The zip has no file " + path + " any more");
			}
			return new FilterInputStream(zip.getInputStream(entry)) {
				private boolean closed = false;

				@Override
				public void close() throws IOException {
					if (closed) {
						return;
					}
					closed = true;
					try {
						super.close();
						zip.close();
					} finally {
						release(version, kept);
					}
				}
			};
		} catch (IOException | RuntimeException notRead) {
			if (opened != null) {
				opened.close();
			}
			release(version, kept);
			throw notRead;
		}
	}

	private static ZipFile open(Path file) throws NotOpenedException {
		try {
			return new ZipFile(file.toFile());
		} catch (IOException | IllegalArgumentException notOpened) {
			if (Charset.isSupported(NAMES_WITHOUT_ENCODING)) {
				try {
					return new ZipFile(file.toFile(), Charset.forName(NAMES_WITHOUT_ENCODING));
				} catch (IOException | IllegalArgumentException neither) {
					LOGGER.debug("Not opened with the names in {} either", NAMES_WITHOUT_ENCODING, neither);
				}
			}
			throw new NotOpenedException("It cannot be read as a zip: " + notOpened.getMessage(), notOpened);
		}
	}

	// ------------------------------------------------- the zips on the disk

	private static Kept take(String version, Source source) throws IOException, GeboContentHandlerSystemException {
		if (version == null) {
			return taken(source);
		}
		synchronized (TAKING[Math.floorMod(version.hashCode(), TAKING.length)]) {
			synchronized (KEPT) {
				final Kept kept = KEPT.get(version);
				if (kept != null) {
					kept.readers++;
					return kept;
				}
			}
			final Kept taken = taken(source);
			synchronized (KEPT) {
				KEPT.put(version, taken);
			}
			return taken;
		}
	}

	private static Kept taken(Source source) throws IOException, GeboContentHandlerSystemException {
		final Path file = Files.createTempFile("gebo-remote-zip-", ".zip");
		boolean whole = false;
		try (InputStream content = source.open()) {
			if (content == null) {
				throw new IOException("The source gives no content of it");
			}
			final Kept taken = new Kept(file, copy(content, file));
			whole = true;
			return taken;
		} finally {
			if (!whole) {
				delete(file);
			}
		}
	}

	private static long copy(InputStream content, Path file) throws IOException {
		long size = 0;
		try (OutputStream out = Files.newOutputStream(file)) {
			final byte[] buffer = new byte[64 * 1024];
			int read;
			while ((read = content.read(buffer)) >= 0) {
				size += read;
				if (size > LARGEST_BYTES) {
					throw tooLarge();
				}
				out.write(buffer, 0, read);
			}
		}
		return size;
	}

	/** What tells that a zip is larger than what is taken to be opened. */
	static NotOpenedException tooLarge() {
		return new NotOpenedException("It is larger than " + (LARGEST_BYTES >> 30) + " GB", null);
	}

	private static void release(String version, Kept kept) {
		if (version == null) {
			delete(kept.file);
			return;
		}
		synchronized (KEPT) {
			kept.readers--;
			kept.lastRead = System.nanoTime();
		}
		sweep();
		sweepLater();
	}

	private static void sweepLater() {
		if (SWEEP_AWAITED.compareAndSet(false, true)) {
			LATER.execute(() -> {
				SWEEP_AWAITED.set(false);
				if (sweep()) {
					sweepLater();
				}
			});
		}
	}

	/**
	 * Deletes what nobody reads: what was read long ago, and the oldest of what is too
	 * much.
	 *
	 * @return whether something is still kept
	 */
	private static boolean sweep() {
		final List<Path> leaving = new ArrayList<Path>();
		final boolean kept;
		synchronized (KEPT) {
			long unread = KEPT.values().stream().filter(x -> x.readers == 0).mapToLong(x -> x.size).sum();
			final Iterator<Kept> each = KEPT.values().iterator();
			while (each.hasNext()) {
				final Kept zip = each.next();
				if (zip.readers == 0 && (unread > KEPT_BYTES
						|| System.nanoTime() - zip.lastRead >= TimeUnit.SECONDS.toNanos(KEPT_SECONDS))) {
					unread -= zip.size;
					leaving.add(zip.file);
					each.remove();
				}
			}
			kept = !KEPT.isEmpty();
		}
		leaving.forEach(RemoteZipFiles::delete);
		return kept;
	}

	private static void delete(Path file) {
		try {
			Files.deleteIfExists(file);
		} catch (IOException notDeleted) {
			LOGGER.warn("The temporary file " + file + " could not be deleted", notDeleted);
		}
	}
}
