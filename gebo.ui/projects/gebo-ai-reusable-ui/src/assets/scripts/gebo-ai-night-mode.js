/*
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
/* Loaded by the head of index.html, before the application: the night mode chosen in this
   browser is there from the first paint, without a flash of the light theme. The key, the
   class and the attribute are those of gebo-ai-night-mode.service.ts. */
(function () {
  try {
    if (localStorage.getItem("gebo-ai-night-mode") === "true") {
      document.documentElement.classList.add("gebo-night-mode");
      document.documentElement.setAttribute("data-theme", "dark");
    }
  } catch (e) {
    console.debug("[night mode] the choice of this browser cannot be read", e);
  }
})();
