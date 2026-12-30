/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component } from "@angular/core";
import { GEBO_AI_MODULE, GeboUIEntityFormConfig, SetupWizardComunicationService } from "@gebo.ai/reusable-ui";
import { GeboAIFastSystemEntityFormComponent } from "../admin-ui/entity-editors/gebo-ai-fast-system-forms/gebo-ai-fast-system-entity-forms.component";

/** The name the form of the web search provider is opened by. */
export const WEB_SEARCH_PROVIDER_ENTITY_NAME = "WebSearchProvider";

/**
 * The choice of the web search provider (Setup > External search > Configure web
 * search) as an entity form: what opens the entity forms by their name (an agent asking
 * the administrator to activate a provider) opens it through this one, in its dialog.
 *
 * It hosts the section of the setup, opened on the choice of the provider, which keeps
 * checking the settings with one search and saving them by itself with the key the
 * administrator writes in it, and tells what was done as an entity form does: the
 * provider activated, named by the code of its settings. It opens with the fields of
 * the entity given, its draft: the provider proposed, the address of a SearXNG
 * instance, the id of a Google Programmable Search Engine. The key is the
 * administrator's.
 */
@Component({
    selector: "gebo-ai-web-search-provider-entity-form-component",
    template: `<gebo-ai-web-search-wizard-component #fastForm [asEntityForm]="true" [proposedProvider]="entity?.['provider']" (cancelAction)="closed()" (providerActivated)="systemInserted($event)"></gebo-ai-web-search-wizard-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    // the section is made for the panel of the setup pages: here it has no panel to close, and keeps the texts it has there
    providers: [SetupWizardComunicationService, { provide: GEBO_AI_MODULE, useValue: "SetupWizardPanelModule", multi: false }]
})
export class GeboAIWebSearchProviderEntityFormComponent extends GeboAIFastSystemEntityFormComponent {
    protected override entityName: string = WEB_SEARCH_PROVIDER_ENTITY_NAME;
}

/** The form of the web search provider, as the entity forms are registered. */
export const GEBO_AI_WEB_SEARCH_PROVIDER_ENTITY_FORM: GeboUIEntityFormConfig = {
    entityName: WEB_SEARCH_PROVIDER_ENTITY_NAME,
    entityUI: GeboAIWebSearchProviderEntityFormComponent
};
