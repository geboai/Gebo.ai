import { CommonModule } from "@angular/common";
import { ModuleWithProviders, NgModule } from "@angular/core";
import { FormsModule, ReactiveFormsModule } from "@angular/forms";
import { GeboAIFieldContainerComponent } from "./field-container.component";
import { GeboAIFieldContainerDirective } from "./field-container.directive";
import { GeboAILabelDirective } from "./label.directive";
import { GeboAITranslationService } from "./gebo-translation.service";
import { GeboAITextDirective } from "./text.directive";
import { GeboAILanguageResourcesDownloadComponent } from "./language-resources-download.component";
import { ButtonModule } from "@openng/optimus-ui/button";
import { GeboAILanguageChoiceComponent } from "./language-choice.component";
import { SelectModule } from '@openng/optimus-ui/select';
import { GeboAIMainLanguageChoiceComponent } from "./main-language-choice.component";
import { GeboAIMainMicroLanguageComponent } from "./main-micro-language.component";
import {
    PButtonLabelTarget, PButtonDirectiveLabelTarget, PFieldSetLabelTarget, PPanelLabelTarget, PDialogLabelTarget, PSidebarLabelTarget,
    PCardLabelTarget, PTabPanelLabelTarget, PAccordionTabLabelTarget, PToolbarLabelTarget,
    PBadgeLabelTarget, PTagLabelTarget, PChipLabelTarget,
    PCheckboxLabelTarget, PRadioLabelTarget, PToggleLabelTarget,
    PInputTextLabelTarget, PInputTextareaLabelTarget, PInputNumberLabelTarget,
    PDropdownLabelTarget, PMultiSelectLabelTarget, PListboxLabelTarget,
    PCalendarLabelTarget, PSliderLabelTarget, PProgressBarLabelTarget,
    PStepsLabelTarget, PGalleriaLabelTarget
} from "./primeng-components-multilanguage-adapters.directive";
import { PopoverModule } from '@openng/optimus-ui/popover';
import { POldTabPanelLabelTarget } from "./primeng-components-obsolete-multilanguage-adapters.directive";
import { GeboAIDateComponent } from "./gebo-ai-date.component";
@NgModule({
    imports: [CommonModule, ReactiveFormsModule,FormsModule, ButtonModule, SelectModule,PopoverModule, GeboAIDateComponent],
    declarations: [GeboAIFieldContainerComponent, GeboAIFieldContainerDirective, GeboAILabelDirective, GeboAITextDirective, GeboAILanguageResourcesDownloadComponent, GeboAILanguageChoiceComponent, GeboAIMainLanguageChoiceComponent, GeboAIMainMicroLanguageComponent, PButtonLabelTarget, PButtonDirectiveLabelTarget, PFieldSetLabelTarget, PPanelLabelTarget, PDialogLabelTarget, PSidebarLabelTarget,
        PCardLabelTarget, PTabPanelLabelTarget, PAccordionTabLabelTarget, PToolbarLabelTarget,
        PBadgeLabelTarget, PTagLabelTarget, PChipLabelTarget,
        PCheckboxLabelTarget, PRadioLabelTarget, PToggleLabelTarget,
        PInputTextLabelTarget, PInputTextareaLabelTarget, PInputNumberLabelTarget,
        PDropdownLabelTarget, PMultiSelectLabelTarget, PListboxLabelTarget,
        PCalendarLabelTarget, PSliderLabelTarget, PProgressBarLabelTarget,
        PStepsLabelTarget, PGalleriaLabelTarget, POldTabPanelLabelTarget],
    exports: [GeboAIDateComponent, GeboAIFieldContainerComponent, GeboAIFieldContainerDirective, GeboAILabelDirective, GeboAITextDirective, GeboAILanguageResourcesDownloadComponent, GeboAILanguageChoiceComponent, GeboAIMainLanguageChoiceComponent, GeboAIMainMicroLanguageComponent, PButtonLabelTarget, PButtonDirectiveLabelTarget, PFieldSetLabelTarget, PPanelLabelTarget, PDialogLabelTarget, PSidebarLabelTarget,
        PCardLabelTarget, PTabPanelLabelTarget, PAccordionTabLabelTarget, PToolbarLabelTarget,
        PBadgeLabelTarget, PTagLabelTarget, PChipLabelTarget,
        PCheckboxLabelTarget, PRadioLabelTarget, PToggleLabelTarget,
        PInputTextLabelTarget, PInputTextareaLabelTarget, PInputNumberLabelTarget,
        PDropdownLabelTarget, PMultiSelectLabelTarget, PListboxLabelTarget,
        PCalendarLabelTarget, PSliderLabelTarget, PProgressBarLabelTarget,
        PStepsLabelTarget, PGalleriaLabelTarget, POldTabPanelLabelTarget]
})
export class GeboAIFieldTranslationContainerModule {
    static forRoot(): ModuleWithProviders<GeboAIFieldTranslationContainerModule> {
        return {
            ngModule: GeboAIFieldTranslationContainerModule,
            providers: [GeboAITranslationService]
        };
    }
}