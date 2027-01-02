/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import shared from "../../../gebo-ai-reusable-ui/src/assets/i18n/en.json";
import admin from "../assets/i18n/en.json";

describe("the language files of the libraries", () => {
  it("have each component in one of them only", () => {
    const entities = (texts: object) => Object.entries(texts)
      .flatMap(([module, components]) => Object.keys(components).map(component => module + "." + component));
    const inShared = new Set(entities(shared));
    expect(entities(admin).length).toBeGreaterThan(0);
    expect(entities(admin).filter(entity => inShared.has(entity))).toEqual([]);
  });
});
