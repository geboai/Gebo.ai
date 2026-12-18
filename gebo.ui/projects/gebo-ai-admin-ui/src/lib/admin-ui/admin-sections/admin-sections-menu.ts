/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

/**
 * The paths of the administration sections under ui/admin and the entries the
 * application menus show for them, under their "Admin" entry. The entry ids are the
 * keys of their labels in the AppModule/AppComponent multilanguage resources.
 */
import { MenuItem } from "@openng/optimus-ui/api";

/** The path of each administration section, relative to ui/admin. */
export const GEBO_AI_ADMIN_SECTION_PATHS = {
    dashboard: "dashboard",
    llms: "llms",
    usersGroups: "users-groups",
    knowledgeBases: "knowledge-bases",
    chatProfiles: "chat-profiles",
    prompts: "prompts",
    agentsNetworks: "agents-networks",
    logs: "logs",
    compliance: "compliance"
} as const;

/** The section shown when ui/admin is opened alone. */
export const GEBO_AI_ADMIN_DEFAULT_SECTION = GEBO_AI_ADMIN_SECTION_PATHS.dashboard;

const adminLink = (path: string): string => "ui/admin/" + path;

/**
 * The menu entries of the administration sections, as the items of the "Admin" entry
 * of a MegaMenuItem (one column, one group without a title). A new array each call:
 * the menu translation changes the labels in place.
 */
export function geboAIAdminSectionsMenuItems(): MenuItem[][] {
    const p = GEBO_AI_ADMIN_SECTION_PATHS;
    return [[{
        id: "adminSectionsGroup", items: [
            { icon: "pi pi-chart-bar", label: "Dashboard", routerLink: adminLink(p.dashboard), id: "adminDashboardMenuItem" },
            { icon: "pi pi-microchip-ai", label: "LLMs configurations", routerLink: adminLink(p.llms), id: "adminLlmsMenuItem" },
            { icon: "pi pi-users", label: "Users and groups", routerLink: adminLink(p.usersGroups), id: "adminUsersGroupsMenuItem" },
            { icon: "pi pi-book", label: "Knowledge bases & projects", routerLink: adminLink(p.knowledgeBases), id: "adminKnowledgeBasesMenuItem" },
            { icon: "pi pi-comment", label: "Rag chat profiles", routerLink: adminLink(p.chatProfiles), id: "adminChatProfilesMenuItem" },
            { icon: "pi pi-file-edit", label: "Prompts", routerLink: adminLink(p.prompts), id: "adminPromptsMenuItem" },
            { icon: "pi pi-sitemap", label: "Agents/Networks of agents", routerLink: adminLink(p.agentsNetworks), id: "adminAgentsNetworksMenuItem" },
            { icon: "pi pi-list", label: "Logs", routerLink: adminLink(p.logs), id: "adminLogsMenuItem" },
            { icon: "pi pi-shield", label: "Compliance", routerLink: adminLink(p.compliance), id: "adminComplianceMenuItem" }
        ]
    }]];
}
