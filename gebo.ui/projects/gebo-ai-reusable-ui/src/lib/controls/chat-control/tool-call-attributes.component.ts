/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, inject, Input } from "@angular/core";
import { GeboAISuspensionTextsService, toolCallAttributeLabel, ToolCallAttributeRow } from "./chat-suspension-texts";

/**
 * What a tool call reaches and with what, a row each: attribute and value. Read before
 * allowing it, and afterwards beside what came of it.
 */
@Component({
    selector: "gebo-ai-tool-call-attributes",
    template: `
      <table class="gebo-ai-tool-call-attributes">
        <thead>
          <tr>
            <th scope="col">{{texts.ToolCallAttributeColumn}}</th>
            <th scope="col">{{texts.ToolCallValueColumn}}</th>
          </tr>
        </thead>
        <tbody>
          @for (row of rows; track $index) {
            <tr [class.gebo-ai-tool-call-attributes__parameter]="row.kind === 'PARAMETER'">
              <th scope="row">
                <span class="gebo-ai-tool-call-attributes__name">{{labelOf(row)}}</span>&ngsp;
                @if (row.description) {
                  <span class="gebo-ai-tool-call-attributes__description">{{row.description}}</span>
                }
              </th>
              <td>{{row.value}}</td>
            </tr>
          }
        </tbody>
      </table>`,
    styleUrls: ["tool-call-attributes.component.scss"],
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIToolCallAttributesComponent {
    private readonly suspensionTexts = inject(GeboAISuspensionTextsService);
    @Input() rows: ToolCallAttributeRow[] = [];

    get texts() {
        return this.suspensionTexts.texts;
    }

    labelOf(row: ToolCallAttributeRow): string {
        return toolCallAttributeLabel(row, this.texts);
    }
}
