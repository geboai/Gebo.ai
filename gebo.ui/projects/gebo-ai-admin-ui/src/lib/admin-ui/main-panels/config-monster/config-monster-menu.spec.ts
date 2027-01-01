/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { MegaMenuItem, MenuItem } from "@openng/optimus-ui/api";
import { geboAIConfigMonsterMenuItem, GEBO_AI_CONFIG_MONSTER_NONE_HELP } from "./config-monster-menu";

describe("the Config Monster menu entry", () => {
    const entry: MegaMenuItem = { id: "configMonsterMenuItem", label: "AI Solution Architects", routerLink: "ui/config-monster" };

    it("opens one assistant per sub-entry, labelled with its description", () => {
        const item = geboAIConfigMonsterMenuItem(entry, [{ pipelineId: "models", title: "Set up the models" }, { pipelineId: "kb", title: "Build a knowledge base" }]);
        const links = (item.items as MenuItem[][])[0][0].items as MenuItem[];
        expect(item.routerLink).toBeUndefined();
        expect(item.disabled).toBeFalse();
        expect(links.map(x => [x.label, x.routerLink])).toEqual([["Set up the models", "ui/config-monster/models"], ["Build a knowledge base", "ui/config-monster/kb"]]);
    });

    it("is disabled, leading nowhere, when no assistant is declared", () => {
        const item = geboAIConfigMonsterMenuItem(entry, []);
        expect(item.disabled).toBeTrue();
        expect(item.routerLink).toBeUndefined();
        expect(item.items).toBeUndefined();
        expect(item.title).toBe(GEBO_AI_CONFIG_MONSTER_NONE_HELP);
    });

    it("links the config monster page when the assistants could not be read", () => {
        const item = geboAIConfigMonsterMenuItem(entry, undefined);
        expect(item.disabled).toBeFalsy();
        expect(item.routerLink).toBe("ui/config-monster");
    });
});
