/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, inject, Input, OnChanges } from "@angular/core";
import { WaitingBlockView, WaitingConditionView } from "@Gebo.ai/gebo-ai-rest-api";
import { GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION, GeboAIHumanInTheLoopContext, GeboAIHumanInTheLoopExtension, GeboAIHumanInTheLoopPanel, GeboAIHumanInTheLoopSlot, GeboAIHumanInTheLoopTemplateDirective, humanInTheLoopExtensionsOf } from "./human-in-the-loop-extensions";

/**
 * A slot of the human in the loop panel: the templates given for it, then the
 * components registered for it; with none of them, what is written inside it, the
 * panel's own.
 */
@Component({
    selector: "gebo-ai-human-in-the-loop-slot",
    template: `
      @for (given of given; track given) {
        <ng-container *ngTemplateOutlet="given.template; context: context"></ng-container>
      }
      @for (extension of extensions; track extension.id) {
        <ng-container *ngComponentOutlet="extension.component; inputs: inputs"></ng-container>
      }
      @if (given.length === 0 && extensions.length === 0) {
        <ng-content></ng-content>
      }`,
    styles: [":host { display: contents; }"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIHumanInTheLoopSlotComponent implements OnChanges {
    private readonly registered: GeboAIHumanInTheLoopExtension[] = (inject(GEBO_AI_HUMAN_IN_THE_LOOP_EXTENSION, { optional: true }) ?? []).flat();
    @Input({ required: true }) slot!: GeboAIHumanInTheLoopSlot;
    @Input({ required: true }) panel!: GeboAIHumanInTheLoopPanel;
    @Input() administrator: boolean = false;
    @Input() block?: WaitingBlockView;
    @Input() condition?: WaitingConditionView;
    /** The templates the panel was given, of every slot. */
    @Input() templates?: readonly GeboAIHumanInTheLoopTemplateDirective[];
    public given: GeboAIHumanInTheLoopTemplateDirective[] = [];
    public extensions: GeboAIHumanInTheLoopExtension[] = [];
    /** Kept between a change and the next, so that what is drawn is given the same objects. */
    public context!: GeboAIHumanInTheLoopContext;
    public inputs: { context?: GeboAIHumanInTheLoopContext } = {};

    ngOnChanges(): void {
        this.context = { block: this.block, condition: this.condition, administrator: this.administrator, panel: this.panel };
        this.inputs = { context: this.context };
        this.given = (this.templates ?? []).filter(x => x.slot === this.slot);
        this.extensions = humanInTheLoopExtensionsOf(this.registered, this.slot, this.context);
    }
}
