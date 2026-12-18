import { Injectable, Optional } from "@angular/core";
import { DEFAULT_LANGUAGE, GEBO_AI_LOCAL_STORAGE_LANG, UIExistingText, UILanguageResources } from "./text-language-resources";
import { Observable, of, Subject, concat, filter, map, timeout } from "rxjs";
import { UiTextResourcesControllerService, UIExistingText as LibraryUIExistingText, GUserMessage } from "@Gebo.ai/gebo-ai-rest-api";
import { InterpolatableTranslationObject, Language, TranslateService } from "@ngx-translate/core";
import { Confirmation, MegaMenuItem, MenuItem, ToastMessageOptions, Translation } from "@openng/optimus-ui/api";
import { Optimus } from "@openng/optimus-ui/config";
import { findMatchingTranlations, findMatchingTranslation } from "./text-language-resources";

import { HttpClient } from "@angular/common/http";
import { GeboLanguage } from "./language-choice.component";

export interface ExtendedConfirmation extends Confirmation {
    id: string;
}
/**
 * Texts Optimus UI components render on their own, taken from Optimus UI's translation (keyed by the
 * componentId here): the password strength meter of the setup and user pages, the empty messages
 * of lists and tables, the confirmation and file upload buttons. They are set on
 * Optimus UI at each language change, falling back to these English texts (Optimus UI's defaults) when
 * the language has no resource for them.
 */
const optimusTexts: UIExistingText[] = [
    { moduleId: "GeboAIMultilanguageModule", entityId: "PrimeNGTranslation", componentId: "weak", fieldId: "label", key: "label", text: "Weak" },
    { moduleId: "GeboAIMultilanguageModule", entityId: "PrimeNGTranslation", componentId: "medium", fieldId: "label", key: "label", text: "Medium" },
    { moduleId: "GeboAIMultilanguageModule", entityId: "PrimeNGTranslation", componentId: "strong", fieldId: "label", key: "label", text: "Strong" },
    { moduleId: "GeboAIMultilanguageModule", entityId: "PrimeNGTranslation", componentId: "passwordPrompt", fieldId: "label", key: "label", text: "Enter a password" },
    // empty lists and tables, selections, confirmation buttons and file upload buttons
    ...([
        ["emptyMessage", "No results found"], ["emptyFilterMessage", "No results found"], ["emptySearchMessage", "No results found"],
        ["emptySelectionMessage", "No selected item"], ["selectionMessage", "{0} items selected"], ["searchMessage", "{0} results are available"],
        ["accept", "Yes"], ["reject", "No"], ["choose", "Choose"], ["upload", "Upload"], ["cancel", "Cancel"], ["clear", "Clear"], ["apply", "Apply"]
    ].map(([componentId, text]) => ({ moduleId: "GeboAIMultilanguageModule", entityId: "PrimeNGTranslation", componentId, fieldId: "label", key: "label", text })))
];
/** The items of a menu with the ones under them: the groups of a column, and their entries. */
function withNestedMenuItems(items: readonly (MegaMenuItem | MenuItem)[] | undefined): (MegaMenuItem | MenuItem)[] {
    return (items ?? []).flatMap(x => [x, ...withNestedMenuItems(((x.items ?? []) as any[]).flat())]);
}

/*******************************************************************************
 * The actual UI resources are all written in english, used as a default language
 * resources source, once the language is changed this service will publish all
 * the translations and respond to immediate text resources lookups (translateOnActualLanguage)
 */
@Injectable({
    providedIn: "platform"
})
export class GeboAITranslationService {
    private static actualLanguage: string = DEFAULT_LANGUAGE;
    public static recordingOn: boolean = false;
    private static initialized: boolean = false;
    private static currentTextResources: UILanguageResources | undefined;
    private static languageChoices: GeboLanguage[] = [];
    constructor(private uiTextResourcesService: UiTextResourcesControllerService,
        private translateService: TranslateService,
        private httpClient: HttpClient,
        @Optional() private optimus?: Optimus) {
        this.translateService.addLangs(["ar", "cs", "de", "en", "es", "fi", "fr", "he", "hi", "it", "js", "ko", "nl", "no", "pt", "ro", "ru", "sv", "th", "tr", "vi", "zh"]);
    }
    /**
     * Base URL of the bundled assets, resolved against the document base URI rather than
     * the origin root. A host is not necessarily served from "/": an office plugin lives
     * under /sdkjs-plugins/<plugin>/ inside the document server, where a root-absolute
     * "/assets/" 404s and the language list silently stays empty.
     */
    protected get assetsUrl(): string {
        return new URL("assets/", document.baseURI).href;
    }
    private loadLanguagesResource(fileName: string): Observable<GeboLanguage[]> {
        const url = this.assetsUrl + fileName;
        return this.httpClient.get<GeboLanguage[]>(url).pipe(map(data => data as GeboLanguage[]));
    }
    public get browserLanguage(): Language | undefined {
        return this.translateService.getBrowserLang();
    }
    /**
     * The language the UI is currently showing, which is what locale aware rendering (Intl based
     * day names, clock times, dates) has to follow: the browser language is not it, since the user
     * can pick another one from the language chooser.
     */
    public get actualLanguageCode(): string {
        return GeboAITranslationService.actualLanguage;
    }
    /**
     * The language the UI is currently showing, for what writes it without being injected the
     * service (<gebo-ai-date> and geboDateText).
     */
    public static get currentLanguageCode(): string {
        return GeboAITranslationService.actualLanguage;
    }
    private static readonly languageCodeSubject: Subject<string> = new Subject();
    /** The code of each language chosen, as soon as it is chosen, before its texts are loaded. */
    public static get languageCodeChanges(): Observable<string> {
        return GeboAITranslationService.languageCodeSubject.asObservable();
    }
    public async tryInit() {
        if (GeboAITranslationService.initialized !== true) {
            try {
                const moduleConfiguration = await this.uiTextResourcesService.getUiTextResourcesModule().toPromise();
                GeboAITranslationService.recordingOn = moduleConfiguration?.enabled === true;
            } catch (e) {

            }
            // The choosable languages come from a static asset, so they must be loaded even
            // when the backend call above failed (it does, for instance, while an office
            // plugin is still unauthenticated): keeping it inside that try left the language
            // list permanently empty, since `initialized` is latched right after.
            try {
                const langs = await this.loadLanguagesResource("languages-choice.json").toPromise();
                if (langs && langs.length) {
                    GeboAITranslationService.languageChoices = langs;
                    this.translateService.addLangs(langs.map(x => x.langCode));
                }
            } catch (w) {

            } finally {
                GeboAITranslationService.initialized = true;
            }
        }
    }
    public languageChanges: Subject<UILanguageResources | undefined> = new Subject();
    public get languagesList(): GeboLanguage[] {
        return GeboAITranslationService.languageChoices;
    }
    public translateOnActualLanguage(textResources: UIExistingText[]): Observable<UILanguageResources | undefined> {
        if (GeboAITranslationService.recordingOn === true && textResources && textResources.length) {
            const filtered: UIExistingText[] = textResources.filter(x => x.moduleId && x.entityId && x.componentId && x.fieldId);
            if (filtered && filtered.length) {
                this.uiTextResourcesService.updateUIExistingTexts(filtered as LibraryUIExistingText[]).subscribe({
                    next: (data) => {

                    }
                });
            }
        }


        return concat(of(GeboAITranslationService.currentTextResources), this.languageChanges);
    }
    public translateConfirmation(moduleId: string, entityId: string, confirmation: ExtendedConfirmation): Observable<ExtendedConfirmation | undefined> {
        const data: UIExistingText[] = [];
        if (confirmation.message) {
            data.push({
                moduleId: moduleId,
                entityId: entityId,
                componentId: confirmation.id,
                fieldId: "message",
                key: "message",
                text: confirmation.message
            });
        }
        if (confirmation.header) {
            data.push({
                moduleId: moduleId,
                entityId: entityId,
                componentId: confirmation.id,
                fieldId: "header",
                key: "header",
                text: confirmation.header
            });
        }
        if (confirmation.acceptLabel) {
            data.push({
                moduleId: moduleId,
                entityId: entityId,
                componentId: confirmation.id,
                fieldId: "acceptLabel",
                key: "acceptLabel",
                text: confirmation.acceptLabel
            });
        }
        if (confirmation.rejectLabel) {
            data.push({
                moduleId: moduleId,
                entityId: entityId,
                componentId: confirmation.id,
                fieldId: "rejectLabel",
                key: "rejectLabel",
                text: confirmation.rejectLabel
            });
        }
        return this.translateOnActualLanguage(data).pipe(map(resources => {
            if (resources) {
                const translations = findMatchingTranlations(data, resources);
                if (translations) {
                    translations.forEach(entry => {
                        (confirmation as any)[entry.fieldId] = entry.translation;
                    });
                }
                return confirmation;
            } else return undefined;

        }));

    }
    public translateText(moduleId: string, entityId: string, componentId: string, resources: { fieldId: string, text: string }[]): Observable<{ fieldId: string, translation: string }[] | undefined> {
        const data: UIExistingText[] = [];
        if (resources && resources.length) {
            resources.forEach(x => {
                data.push({
                    moduleId: moduleId,
                    entityId: entityId,
                    componentId: componentId,
                    fieldId: x.fieldId,
                    key: x.fieldId,
                    text: x.text
                });
            });
        }
        if (data && data.length) {
            return of(undefined);
        } else {
            return this.translateOnActualLanguage(data).pipe(map(rc => {
                const outData: { fieldId: string, translation: string }[] = [];
                if (rc) {
                    const translations = findMatchingTranlations(data, rc);
                    if (translations && translations.length) {
                        translations.forEach(x => {
                            if (x.translation) {
                                outData.push({
                                    fieldId: x.fieldId,
                                    translation: x.translation
                                });
                            }
                        });
                    }
                }
                return outData;
            }));
        }
    }
    public translateBackendMessage(message: GUserMessage): Observable<GUserMessage | undefined> {
        return this.translateBackendMessages([message]).pipe(map(x => x && x.length ? x[0] : undefined));
    }
    private declareBackendMessage(componentId: string, fieldId: string, text: string): UIExistingText {
        const data: UIExistingText = {
            moduleId: "BackendMSGSModule",
            entityId: "GUserMessage",
            componentId: componentId,
            fieldId: fieldId,
            key: fieldId,
            text: text
        };
        return data;
    }
    public translateBackendMessages(messages: GUserMessage[]): Observable<GUserMessage[] | undefined> {
        const textResource: UIExistingText[] = [];
        if (messages && messages.length) {
            messages.forEach(msg => {
                if (msg.summary) {
                    textResource.push(this.declareBackendMessage(msg.id, "summary", msg.summary));
                }
                if (msg.detail) {
                    textResource.push(this.declareBackendMessage(msg.id, "detail", msg.detail));
                }
            });
        }
        if (textResource && textResource.length) {
            return this.translateOnActualLanguage(textResource).pipe(map(resources => {
                if (resources) {
                    const matching = findMatchingTranlations(textResource, resources);
                    const clonedMessages: GUserMessage[] = [...messages];
                    if (matching && matching.length) {
                        matching.forEach(match => {
                            const found: any = clonedMessages.find(x => x.id === match.componentId);
                            if (found) {
                                found[match.fieldId] = match.translation;
                            }
                        });
                    }
                    return clonedMessages;
                } else { return undefined; }
            }));
        } else {
            return of(undefined);
        }

    }
    public translateMessage(moduleId: string, entityId: string, componentId: string, option: ToastMessageOptions): Observable<ToastMessageOptions | undefined> {
        const textResource: UIExistingText[] = [];
        if (option.summary) {
            const summary: UIExistingText = {
                moduleId: moduleId,
                componentId: componentId,
                entityId: entityId,
                fieldId: "summary",
                key: "summary",
                text: option.summary
            };
            textResource.push(summary);
        }
        if (option.detail) {
            const detail: UIExistingText = {
                moduleId: moduleId,
                componentId: componentId,
                entityId: entityId,
                fieldId: "detail",
                key: "detail",
                text: option.detail
            };
            textResource.push(detail);
        }
        if (textResource && textResource.length) {
            const observable = this.translateOnActualLanguage(textResource);
            return observable.pipe(
                // A message raised while the page is still loading arrives before the
                // language file does. Translated against nothing, it came out as written,
                // in English, and the notifications keep the first answer they get, so it
                // stayed that way even once the page was in Italian. So it waits for the
                // file, but only in a language other than the one the texts are written
                // in: the default language has nothing to wait for, and its resources are
                // not always loaded through this service at all.
                filter(data => data !== undefined || !GeboAITranslationService.awaitsTranslation()),
                map(data => {
                    if (data) {
                        const matchings = findMatchingTranlations(textResource, data);
                        if (matchings && matchings.length) {
                            const outOption: ToastMessageOptions = {
                                ...option
                            };
                            matchings.filter(d => d.translation).forEach(t => {
                                (outOption as any)[t.key] = t.translation;
                            });
                            return outOption;
                        }
                    }
                    return option;
                }),
                // and a file that never arrives must not swallow the message
                timeout({ first: 3000, with: () => of(option) }));
        } else return of(undefined);
    }
    /**
     * Whether the page is in a language other than the one the texts are written in,
     * and so has a translation to wait for. Both places the answer can come from are
     * asked, because either may be set first while a page loads: the language this
     * service was switched to, and the one the person chose on a previous visit.
     */
    private static awaitsTranslation(): boolean {
        if (GeboAITranslationService.actualLanguage && GeboAITranslationService.actualLanguage !== DEFAULT_LANGUAGE) {
            return true;
        }
        try {
            const stored = JSON.parse(localStorage.getItem(GEBO_AI_LOCAL_STORAGE_LANG) ?? "null");
            return !!stored?.langCode && stored.langCode !== DEFAULT_LANGUAGE;
        } catch (e) {
            return false;
        }
    }

    public changeActualLanguage(language: string): void {
        GeboAITranslationService.actualLanguage = language;
        GeboAITranslationService.languageCodeSubject.next(language);
        this.translateService.use(language).subscribe({
            next: (interpolationTranslateObject: InterpolatableTranslationObject) => {

                GeboAITranslationService.currentTextResources = interpolationTranslateObject as (UILanguageResources | undefined);
                this.applyOptimusTranslation(GeboAITranslationService.currentTextResources);
                if (GeboAITranslationService.currentTextResources)
                    this.languageChanges.next(GeboAITranslationService.currentTextResources);
            }
        })

    }
    /**
     * Sets Optimus UI's own texts (see optimusTexts) from the resources of the actual language
     */
    private applyOptimusTranslation(resources: UILanguageResources | undefined): void {
        if (!this.optimus || !resources) return;
        const translation: Translation = {};
        optimusTexts.forEach(text => {
            const found = findMatchingTranslation(text, resources);
            (translation as { [key: string]: string })[text.componentId as string] = found?.translation ? found.translation : text.text;
        });
        this.optimus.setTranslation(translation);
    }
    public translateMegaMenuItems(moduleId: string, entityId: string, menuItems: MegaMenuItem[]): Observable<MegaMenuItem[]> {
        const resources: UIExistingText[] = [];
        // the entries of the groups too, at any depth
        const entries: (MegaMenuItem | MenuItem)[] = withNestedMenuItems(menuItems);
        if (menuItems) {
            entries.forEach(x => {
                if (x.label && x.id) {
                    resources.push({
                        moduleId: moduleId,
                        entityId: entityId,
                        componentId: x.id,
                        fieldId: "label",
                        key: "label",
                        text: x.label
                    });
                }
                if (x.title && x.id) {
                    resources.push({
                        moduleId: moduleId,
                        entityId: entityId,
                        componentId: x.id,
                        fieldId: "help",
                        key: "help",
                        text: x.title
                    });
                }

            });
        }
        return this.translateOnActualLanguage(resources).pipe(map(languageResource => {
            if (languageResource) {
                const translations = findMatchingTranlations(resources, languageResource);
                if (translations && translations.length) {
                    entries.forEach(menuEntry => {

                        const found = translations.filter(translation => menuEntry.id === translation.componentId);
                        if (found) {
                            found.forEach(fieldTranslation => {
                                if (fieldTranslation.translation)
                                    (menuEntry as any)[fieldTranslation.fieldId] = fieldTranslation.translation;
                            });
                        }

                    });
                }
            }
            return menuItems;
        }));
    }
    public translateMenuItems(moduleId: string, entityId: string, menuItems: MenuItem[]): Observable<MenuItem[]> {
        const resources: UIExistingText[] = [];
        if (menuItems) {
            menuItems.forEach(x => {
                if (x.label && x.id) {
                    resources.push({
                        moduleId: moduleId,
                        entityId: entityId,
                        componentId: x.id,
                        fieldId: "label",
                        key: "label",
                        text: x.label
                    });
                }
                if (x.title && x.id) {
                    resources.push({
                        moduleId: moduleId,
                        entityId: entityId,
                        componentId: x.id,
                        fieldId: "help",
                        key: "help",
                        text: x.title
                    });
                }
                if (x.tooltip && x.id) {
                    resources.push({
                        moduleId: moduleId,
                        entityId: entityId,
                        componentId: x.id,
                        fieldId: "tooltip",
                        key: "tooltip",
                        text: x.tooltip
                    });
                }
            });
        }
        return this.translateOnActualLanguage(resources).pipe(map(languageResource => {
            if (languageResource) {
                const translations = findMatchingTranlations(resources, languageResource);
                if (translations && translations.length) {
                    menuItems.forEach(menuEntry => {

                        const found = translations.filter(translation => menuEntry.id === translation.componentId);
                        if (found) {
                            found.forEach(fieldTranslation => {
                                if (fieldTranslation.translation)
                                    (menuEntry as any)[fieldTranslation.fieldId] = fieldTranslation.translation;
                            });
                        }
                        if (menuEntry.items && menuEntry.items.length) {
                            this.translateMenuItems(moduleId, entityId, menuEntry.items).subscribe(outitems => {
                                menuEntry.items = outitems;
                            });
                        }
                    });
                }
            }
            return menuItems;
        }));
    }
    public getActualLanguage(): string {
        return this.translateService.getCurrentLang() ?? "en";
    }
    public download(): Observable<Blob> {
        return this.uiTextResourcesService.getI18n();
    }
    public getLanguages(): readonly string[] {
        const langs = this.translateService.getLangs();
        return langs;
    }
}