/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ConfigMonsterPipelineInfo } from "@Gebo.ai/gebo-ai-rest-api";
import { MegaMenuItem, MenuItem } from "@openng/optimus-ui/api";

/** The path of the config monster: ui/config-monster/<pipelineId>, one route per assistant. */
export const GEBO_AI_CONFIG_MONSTER_PATH = "ui/config-monster";

/** The route parameter naming the assistant (the config monster pipeline) a page is for. */
export const GEBO_AI_CONFIG_MONSTER_PIPELINE_PARAM = "pipelineId";

/** Why the Config Monster entry is disabled: the installation declares no assistant. */
export const GEBO_AI_CONFIG_MONSTER_NONE_HELP = "No configuration assistant is available in this installation";

/** The menu id of the entry of an assistant: its description is backend data, never a resource. */
export function geboAIConfigMonsterPipelineMenuItemId(pipelineId: string): string {
    return "configMonsterPipeline_" + pipelineId;
}

/**
 * The Config Monster entry of the menu for the assistants read: one sub-entry per config
 * monster pipeline, labelled with its description and routed to ui/config-monster/<pipelineId>;
 * disabled, leading nowhere, when there is none. When they could not be read (undefined) the
 * entry stays a link to the config monster page, which reports the failure.
 */
export function geboAIConfigMonsterMenuItem(entry: MegaMenuItem, pipelines?: ConfigMonsterPipelineInfo[]): MegaMenuItem {
    if (!pipelines) {
        console.debug("[config-monster] the assistants are not known, the menu entry links the config monster page");
        return { ...entry, routerLink: GEBO_AI_CONFIG_MONSTER_PATH };
    }
    if (!pipelines.length) {
        console.debug("[config-monster] no assistant is declared, the menu entry is disabled");
        return { ...entry, routerLink: undefined, items: undefined, disabled: true, title: GEBO_AI_CONFIG_MONSTER_NONE_HELP };
    }
    const links: MenuItem[] = pipelines.map(pipeline => ({
        id: geboAIConfigMonsterPipelineMenuItemId(pipeline.pipelineId),
        label: pipeline.title,
        icon: "pi pi-pen-to-square",
        routerLink: GEBO_AI_CONFIG_MONSTER_PATH + "/" + pipeline.pipelineId
    }));
    console.debug("[config-monster] the menu entry opens " + links.length + " assistants: " + pipelines.map(x => x.pipelineId).join(", "));
    return { ...entry, routerLink: undefined, disabled: false, title: undefined, items: [[{ id: "configMonsterPipelinesGroup", items: links }]] };
}
