/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

/**
 * The setup area as every edition shows it: one route per setup group (ui/setup/<groupId>),
 * each a panel with the group's sections, and one entry per group under the Setup menu
 * entry. The applications import these routes and menu helpers instead of declaring
 * their own, so that the editions keep the same setup architecture.
 */
import { inject } from "@angular/core";
import { RedirectFunction, Routes } from "@angular/router";
import { catchError, map, mergeMap, of } from "rxjs";
import { adminRoleCheck } from "../infrastructure/login/admin-role.guard";
import { MegaMenuItem, MenuItem } from "@openng/optimus-ui/api";
import { UNGROUPED_SETUP_SECTIONS_GROUP_ID } from "./setup-wizard-step";
import { GeboAISetupState, SetupWizardService } from "./setup-wizard.service";
import { GEBO_AI_SETUP_GROUP_PARAM, SetupWizardGroupPageComponent } from "./setup-wizard-group-page.component";

/**
 * The path of the setup groups: ui/setup/<groupId>. ui/setup alone is the first start
 * setup of the installation (FastSetupModule), never the setup area.
 */
export const GEBO_AI_SETUP_PATH = "ui/setup";

/** The entry of the setup area: it redirects to the setup group to look at first (geboAISetupHomeRedirect). */
export const GEBO_AI_SETUP_HOME_PATH = "ui/admin-setup";

/** The routes of the setup area, children of GEBO_AI_SETUP_PATH: one per setup group. */
export const GEBO_AI_SETUP_ROUTES: Routes = [
    { path: ":" + GEBO_AI_SETUP_GROUP_PARAM, component: SetupWizardGroupPageComponent }
];

/**
 * The redirect of GEBO_AI_SETUP_HOME_PATH, keeping the query parameters: as the tabbed setup
 * page did, the first group with a mandatory step still to set, else the first group holding
 * sections; the first group registered (WIZARD_SECTION_GROUP) when the status cannot be read.
 * The administrator check comes first: a redirect route runs no guard, and the status of the
 * sections is only an administrator's to read.
 */
export const geboAISetupHomeRedirect: RedirectFunction = () => {
    const service = inject(SetupWizardService);
    const registered = service.groups.length ? service.groups[0].groupId : UNGROUPED_SETUP_SECTIONS_GROUP_ID;
    const toGroup = (groupId: string) => "/" + GEBO_AI_SETUP_PATH + "/" + groupId;
    return adminRoleCheck().pipe(mergeMap(allowed => allowed !== true ? of(allowed === false ? "/ui/login" : allowed) : service.getSetupState().pipe(
        map(state => {
            const incomplete = state.groups.find(g => g.status === "incomplete");
            const target = incomplete ? incomplete.groupId : state.groups.length ? state.groups[0].groupId : registered;
            console.debug("[setup] the setup area opens group " + target + (incomplete ? ", it has mandatory steps to set" : ""));
            return toGroup(target);
        }),
        catchError(error => {
            console.warn("[setup] the setup status could not be read, the setup area opens its first group " + registered, error);
            return of(toGroup(registered));
        })
    )));
};

/** The menu entry id of a setup group: the key of its label in the AppModule/AppComponent resources. */
export function geboAISetupGroupMenuItemId(groupId: string): string {
    return groupId + "MenuItem";
}

/** The style of a menu entry whose mandatory setup steps are missing (blinks, see the side menu styles). */
export const GEBO_AI_SETUP_INCOMPLETE_STYLE = "gebo-ai-setup-incomplete";

/**
 * The entries of the setup groups, as the items of the Setup entry of a MegaMenuItem (one
 * column, one group without a title). A group whose mandatory steps are missing carries
 * the incomplete style. A new array each call: the menu translation changes the labels in place.
 */
export function geboAISetupGroupsMenuItems(groups: { groupId: string, label: string, status?: string }[]): MenuItem[][] {
    return [[{
        id: "setupGroupsMenuGroup", items: groups.map(g => ({
            // the icons of the group's panel header: done, optional steps left, mandatory steps left
            icon: g.status === "full" ? "pi pi-check-circle gebo-menu-icon-success" : g.status === "incomplete" ? "pi pi-exclamation-circle gebo-menu-icon-danger" : "pi pi-pen-to-square gebo-menu-icon-warning",
            label: g.label,
            routerLink: GEBO_AI_SETUP_PATH + "/" + g.groupId,
            id: geboAISetupGroupMenuItemId(g.groupId),
            styleClass: g.status === "incomplete" ? GEBO_AI_SETUP_INCOMPLETE_STYLE : undefined
        }))
    }]];
}

/**
 * Makes an application menu entry the Setup entry: its sub-entries are the setup groups
 * registered, until a setup state shows the groups holding sections, each with its own
 * status, and the incomplete marker on the entry (only an incomplete setup, a mandatory
 * step missing). Every edition's menu provider calls it on its Setup entry.
 */
export function geboAIApplySetupStateToMenuItem(setupItem: MegaMenuItem, setupWizardService: SetupWizardService, state?: GeboAISetupState): void {
    setupItem.routerLink = undefined;
    setupItem.items = geboAISetupGroupsMenuItems(state ? state.groups : setupWizardService.groups);
    if (state && state.status === "incomplete") {
        setupItem.styleClass = GEBO_AI_SETUP_INCOMPLETE_STYLE;
        setupItem.title = "Setup is incomplete, please consider press here and manage it";
        setupItem.state = { incomplete: true };
    } else {
        setupItem.styleClass = undefined;
        setupItem.title = undefined;
        setupItem.state = undefined;
    }
}
