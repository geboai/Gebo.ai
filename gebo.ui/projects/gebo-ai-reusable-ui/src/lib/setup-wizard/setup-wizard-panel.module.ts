/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */




/**
 * AI generated comments
 * This module provides the setup wizard functionality for the application, allowing users
 * to navigate through a guided setup process. It bundles all necessary components, services,
 * and UI elements required for the setup wizard experience.
 */
import { CommonModule } from "@angular/common";
import { NgModule } from "@angular/core";
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { SetupWizardPanelComponent } from "./setup-wizard-panel.component";
import { RouterModule, Routes } from "@angular/router";
import { AlwaysTrueStatusService, WizardSectionWithNoUI } from "./setup-wizard-step";
import { PanelModule } from "@openng/optimus-ui/panel";
import { SetupWizardGroupPageComponent } from "./setup-wizard-group-page.component";
import { BlockUIModule } from "@openng/optimus-ui/blockui";
import { ButtonModule } from "@openng/optimus-ui/button";
import { SetupWizardService } from "./setup-wizard.service";
import { BreadcrumbModule } from '@openng/optimus-ui/breadcrumb';
import { GeboAIFieldTranslationContainerModule } from "../controls/field-translation-container/field-container.module";
import { DialogModule } from "@openng/optimus-ui/dialog";
import { TabsModule } from "@openng/optimus-ui/tabs";
import { AccordionModule } from "@openng/optimus-ui/accordion";
import { GeboAINotificationsModule } from "../notifications/notifications.module";

/**
 * Route configuration for the setup wizard, mapping the 'setup-wizard' path to the
 * SetupWizardPanelComponent.
 */
const routes: Routes = [{ path: "setup-wizard", component: SetupWizardPanelComponent }];

/**
 * The SetupWizardPanelModule encapsulates all required elements for the setup wizard
 * functionality in the application.
 * 
 * Imports:
 * - CommonModule: For common Angular directives
 * - ReactiveFormsModule/FormsModule: For form handling
 * - RouterModule: For navigation within the wizard
 * - PrimNG modules: For UI components (panels, buttons, messages, etc.)
 * 
 * Components:
 * - SetupWizardPanelComponent: Main panel for the wizard
 * - WizardSectionWithNoUI: Support component for wizard sections without UI
 * 
 * Services:
 * - AlwaysTrueStatusService: Service that always returns true for status checks
 * - SetupWizardService: Main service managing the wizard workflow
 */
@NgModule({
    imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterModule.forChild(routes), PanelModule, BlockUIModule, ButtonModule, GeboAINotificationsModule, BreadcrumbModule, GeboAIFieldTranslationContainerModule, DialogModule, TabsModule, AccordionModule],
    declarations: [SetupWizardPanelComponent, SetupWizardGroupPageComponent, WizardSectionWithNoUI],
    exports: [SetupWizardPanelComponent, SetupWizardGroupPageComponent, WizardSectionWithNoUI],
    providers: [AlwaysTrueStatusService, SetupWizardService]
})
export class SetupWizardPanelModule { }