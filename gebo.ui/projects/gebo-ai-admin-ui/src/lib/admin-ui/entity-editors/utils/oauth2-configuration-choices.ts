/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */
import { AbstractControl } from "@angular/forms";
import { OAuth2AdminControllerService, Oauth2ConfigurationInfo } from "@Gebo.ai/gebo-ai-rest-api";
import { GeboAITranslationService } from "@Gebo.ai/reusable-ui";

/** An OAuth2 configuration as a select offers it: its registration id, and the text the administrator reads. */
export interface Oauth2ConfigurationChoice {
    code: string;
    description: string;
}

/**
 * The OAuth2 configurations a form offers where something gets its tokens through one whatever its
 * purpose, as the client-credentials grant of an MCP server or of a remote A2A agent does: every
 * configuration, read by its description (its registration id when it has none), its provider and
 * its purpose.
 *
 * A stored registration id that is not among them any more is offered too, by itself, and told
 * apart ({@link goneCode}): the form shows it and keeps it until the administrator chooses another
 * configuration or clears the choice, it never drops it on its own.
 */
export class Oauth2ConfigurationChoices {
    /** What the select offers. */
    public choices: Oauth2ConfigurationChoice[] = [];
    /** The stored registration id that is no configuration any more, if any. */
    public goneCode?: string;
    /** Every configuration, once the backend listed them: nothing is told gone before. */
    private configurations?: Oauth2ConfigurationInfo[];
    /**
     * The purposes, with the words, and the translations, of the OAuth2 configuration form, which
     * is where they are chosen.
     */
    private purposeTexts: { [id: string]: string } = {
        AuthenticationPurposeOption: "Authentication",
        IntegrationPurposeOption: "Integration client"
    };

    /** @param control the control holding the chosen registration id */
    public constructor(private control: AbstractControl) {
        // a choice changes the options only when it takes a gone registration id away, or brings one
        this.control.valueChanges.subscribe(value => {
            if (this.goneOf(value) !== this.goneCode) {
                this.align();
            }
        });
    }

    /** Lists the configurations and translates the purposes, then aligns the choices with the stored one. */
    public load(service: OAuth2AdminControllerService, translationService: GeboAITranslationService): void {
        const items = Object.entries(this.purposeTexts).map(([id, label]) => ({ id, label }));
        translationService.translateMenuItems("GeboAIOauth2RegistrationModule", "Oauth2ProviderRegistration", items)
            .subscribe(translated => {
                const texts = { ...this.purposeTexts };
                translated.forEach(x => {
                    if (x.id && x.label) texts[x.id] = x.label;
                });
                this.purposeTexts = texts;
                this.align();
            });
        service.getOauth2Configurations().subscribe(configurations => {
            this.configurations = configurations ?? [];
            this.align();
        });
    }

    /** Builds the choices again, for the configurations listed and the registration id stored now. */
    public align(): void {
        const choices: Oauth2ConfigurationChoice[] = (this.configurations ?? []).map(x => ({
            code: x.registrationId,
            description: this.label(x)
        }));
        this.goneCode = this.goneOf(this.control.value);
        if (this.goneCode) {
            choices.push({ code: this.goneCode, description: this.goneCode });
        }
        this.choices = choices;
    }

    /** The registration id, when it is no configuration listed; nothing before the configurations are. */
    private goneOf(stored: string | null | undefined): string | undefined {
        return this.configurations && stored && !this.configurations.find(x => x.registrationId === stored) ? stored
            : undefined;
    }

    private label(configuration: Oauth2ConfigurationInfo): string {
        const details: string[] = [];
        if (configuration.provider) {
            details.push(configuration.provider);
        }
        if (configuration.configurationType === "AUTHENTICATION") {
            details.push(this.purposeTexts["AuthenticationPurposeOption"]);
        } else if (configuration.configurationType === "INTEGRATION") {
            details.push(this.purposeTexts["IntegrationPurposeOption"]);
        }
        const name = configuration.description ? configuration.description : configuration.registrationId;
        return details.length ? name + " (" + details.join(", ") + ")" : name;
    }
}
