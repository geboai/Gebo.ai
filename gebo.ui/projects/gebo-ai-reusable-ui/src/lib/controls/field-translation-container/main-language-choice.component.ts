import { Component, EventEmitter, Input, OnChanges, OnInit, Optional, Output, SimpleChanges, ViewChild, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { GeboAITranslationService } from "./gebo-translation.service";

import { MegaMenuItem } from "@openng/optimus-ui/api";
import { UserControllerService, UserInfo } from "@Gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { GEBO_AI_LOCAL_STORAGE_LANG } from "./text-language-resources";
interface LanguageSetting {
    langCode: string;
}
@Component({
    selector: "gebo-ai-main-language-choice",
    templateUrl: "main-language-choice.component.html",
    styleUrl: "language-choice.component.css",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIMultilanguageModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIMainLanguageChoiceComponent"), multi: false }
    ]
})
export class GeboAIMainLanguageChoiceComponent implements OnInit, OnChanges {
    formGroup: FormGroup = new FormGroup({
        langCode: new FormControl()
    });
    protected currentLanguageCodeIcon: string = "pi pi-question-circle";
    protected currentLanguageCode: string = "en";
    @Input() menuItem?: MegaMenuItem;
    @Input() appendTo?: any;
    @Output() languageChange: EventEmitter<string> = new EventEmitter();
    /**
     * The signed-in user, as the server gives them; undefined while nobody is signed in.
     * The language chosen here is kept on their profile, and after they sign in the
     * language their profile keeps is the one shown, in any browser.
     */
    @Input() profile?: UserInfo;
    /** The language popover, present only while `appendTo` is set; hosts toggle it. */
    @ViewChild("languageChoice") languageChoice: any;
    /** Whether the language of this browser is known: the profile is looked at only then. */
    private ready: boolean = false;
    /** The user whose profile was looked at already. */
    private alignedWith?: string;
    /** The language the profile is known to keep. */
    private profileLanguage?: string;
    constructor(private geboTranslationService: GeboAITranslationService,
        @Optional() private userControllerService?: UserControllerService) {

    }
    ngOnChanges(changes: SimpleChanges): void {
        if (changes["profile"]) {
            this.alignWithTheProfile();
        }
        if ((this.menuItem && changes["menuItem"]) || (this.appendTo && changes["appendTo"])) {
            if (this.menuItem) {
                this.menuItem.icon = this.currentLanguageCodeIcon;
                this.menuItem.command = (evt) => {
                    this.languageChoice?.toggle(evt);
                };
            }

        }
    }

    async ngOnInit() {
        await this.geboTranslationService.tryInit();
        let actualLanguage = "en";
        let language: LanguageSetting = {
            langCode: actualLanguage
        };
        const savedValue: string | null = localStorage.getItem(GEBO_AI_LOCAL_STORAGE_LANG);
        if (savedValue) {
            language = JSON.parse(savedValue);
        } else {
            let browserLanguage = this.geboTranslationService.browserLanguage;
            if (browserLanguage && browserLanguage.length > 2) {
                browserLanguage = browserLanguage.substring(0, 2);
            }
            if (browserLanguage) {
                browserLanguage = browserLanguage.toLowerCase();
            }
            const languages = this.geboTranslationService.languagesList;
            if (languages && languages.length && browserLanguage && languages.find(x => x.langCode === browserLanguage)) {
                language = {
                    langCode: browserLanguage
                };
            }
        }
        this.currentLanguageCodeIcon = language?.langCode + '-flag';
        this.currentLanguageCode = language?.langCode;
        if (this.menuItem) {
            this.menuItem.icon = this.currentLanguageCodeIcon;
        }
        // Emit the language code, as the valueChanges branch below does: the icon
        // class name (<code>-flag) is a rendering detail, not what a host binding wants.
        this.languageChange.emit(this.currentLanguageCode);
        this.formGroup.setValue(language);
        if (language?.langCode && language?.langCode !== this.geboTranslationService.getActualLanguage()) {
            this.geboTranslationService.changeActualLanguage(language.langCode);
        }
        this.formGroup.valueChanges.subscribe({
            next: (data: LanguageSetting) => {
                const langCode = data?.langCode;
                if (langCode) {
                    this.currentLanguageCodeIcon = langCode + '-flag';
                    this.currentLanguageCode = langCode;
                    if (this.menuItem) {
                        this.menuItem.icon = this.currentLanguageCodeIcon;
                    }
                    
                    this.geboTranslationService.changeActualLanguage(langCode);
                    localStorage.setItem(GEBO_AI_LOCAL_STORAGE_LANG, JSON.stringify(data));
                    this.languageChange.emit(this.currentLanguageCode);
                    this.saveInTheProfile(langCode);
                }
            }
        });
        this.ready = true;
        this.alignWithTheProfile();
    }

    /**
     * Once a user is signed in: the language their profile keeps, when this bar offers
     * it, becomes the one shown; a profile that keeps none is given the one shown.
     */
    private alignWithTheProfile(): void {
        const username = this.profile?.username;
        if (!this.ready || !username || this.alignedWith === username) {
            return;
        }
        this.alignedWith = username;
        this.profileLanguage = undefined;
        const kept = this.profile?.langCode;
        const offered = (this.geboTranslationService.languagesList || []).some(x => x.langCode === kept);
        if (kept && offered) {
            this.profileLanguage = kept;
            if (kept !== this.currentLanguageCode) {
                // as if chosen here: shown, kept in this browser and told to the host
                this.formGroup.setValue({ langCode: kept });
            }
        } else {
            this.saveInTheProfile(this.currentLanguageCode);
        }
    }

    /** Keeps a language on the profile of the signed-in user, when it is not the one it keeps already. */
    private saveInTheProfile(langCode: string | undefined): void {
        if (!this.profile?.username || !this.userControllerService || !langCode || langCode === this.profileLanguage) {
            return;
        }
        this.profileLanguage = langCode;
        this.userControllerService.setMyLanguage({ langCode: langCode }).subscribe({
            // not kept: tried again at the next choice
            error: () => { this.profileLanguage = undefined; }
        });
    }


}