/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

package ai.gebo.architecture.openapiclients.service.impl;

import java.util.Iterator;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;

/** What the tests of this package share. */
final class TestObjects {
	private TestObjects() {
	}

	/** A bean that is there, or is not when null. */
	static <T> ObjectProvider<T> provider(T bean) {
		return new ObjectProvider<T>() {
			@Override
			public T getObject() {
				return bean;
			}

			@Override
			public T getIfAvailable() {
				return bean;
			}

			@Override
			public Iterator<T> iterator() {
				return bean == null ? List.<T>of().iterator() : List.of(bean).iterator();
			}
		};
	}
}
