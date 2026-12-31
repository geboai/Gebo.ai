/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */
 
 
 

import { CommonModule } from "@angular/common";
import { NgModule } from "@angular/core";
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { GeboUIModalOpenerComponent } from "./gebo-ui-modal-opener.component";
import { DialogModule } from '@openng/optimus-ui/dialog';
import { GeboUIModalOpenerWrapperComponent } from "./gebo-ui-modal-wrapper.component";
import { GeboFormGroupsService } from "./gebo-form-groups.service";
import { ButtonModule } from "@openng/optimus-ui/button";
import { StepsModule } from '@openng/optimus-ui/steps';
import { GeboUIEntityFormsLauncherComponent } from "./gebo-ui-entity-forms-launcher.component";
import { GeboUIModalComponent } from "./gebo-ui-modal.component";
import { GeboAINotificationsModule } from "../notifications/notifications.module";
import { GeboAIDesktopComponent } from "./desktop/gebo-ai-desktop.component";
import { GEBO_AI_SIDE_MENU_PANEL, GeboAISideMenuComponent } from "./desktop/gebo-ai-side-menu.component";
import { GeboAIChatsMenuPanelComponent } from "../controls/chats-menu/gebo-ai-chats-menu-panel.component";
import { MegaMenuModule } from "@openng/optimus-ui/megamenu";
import { ConfirmDialogModule } from "@openng/optimus-ui/confirmdialog";
import { RouterModule } from "@angular/router";
import { GeboAIFieldTranslationContainerModule } from "../controls/field-translation-container/field-container.module";
import { GeboAIContentsAclUpdateModule } from "../controls/contents-acl-update-component/contents-acl-update.module";


/**
 * @NgModule GeboUIArchitectureModule
 * 
 * AI generated comments
 * 
 * This module provides a comprehensive architecture for UI components focused on modals, forms, and entity management.
 * It bundles together components for opening and managing modals, launching entity forms, and handling form configurations.
 * 
 * The module imports several Angular and Optimus UI modules for form handling, dialog management, and UI components:
 * - CommonModule: Angular's common directives and pipes
 * - ReactiveFormsModule & FormsModule: Angular's form handling modules
 * - DialogModule: Optimus UI's dialog component for modal windows
 * - ButtonModule: Optimus UI's button components
 * - StepsModule: Optimus UI's multi-step component
 * 
 * It provides services for:
 * - Action routing (GeboUIActionRoutingService)
 * - Form group management (GeboFormGroupsService)
 * 
 * And exports components for:
 * - Modal opening and management
 * - Entity form launching
 * - Modal display
 */
@NgModule({
    imports:[CommonModule,ReactiveFormsModule,FormsModule,DialogModule,ButtonModule,StepsModule,GeboAINotificationsModule, MegaMenuModule, ConfirmDialogModule, RouterModule, GeboAIFieldTranslationContainerModule, GeboAIContentsAclUpdateModule],
    providers:[GeboFormGroupsService,
        // the user's chats, the last used first, under the Chat entry of the side menu of every
        // application built on this shell (its menu item id is chatMenuItem); an application can
        // provide more panels with the same token
        { provide: GEBO_AI_SIDE_MENU_PANEL, multi: true, useValue: { menuItemId: "chatMenuItem", component: GeboAIChatsMenuPanelComponent } }],
    declarations:[GeboUIModalOpenerComponent,GeboUIModalOpenerWrapperComponent,GeboUIEntityFormsLauncherComponent,GeboUIModalComponent, GeboAIDesktopComponent, GeboAISideMenuComponent],
    exports:[GeboUIModalOpenerComponent,GeboUIEntityFormsLauncherComponent,GeboUIModalComponent, GeboAIDesktopComponent, GeboAISideMenuComponent]

})
export class GeboUIArchitectureModule {}