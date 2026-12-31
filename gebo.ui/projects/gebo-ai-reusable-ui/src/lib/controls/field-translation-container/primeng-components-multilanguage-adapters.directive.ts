import {
  Directive,
  Host, InjectionToken,
  isSignal,
  Optional,
  Self
} from '@angular/core';
import { SIGNAL } from '@angular/core/primitives/signals';

// Optimus UI component classes (importa solo quelli che usi davvero nel progetto)
import { Button, ButtonDirective } from '@openng/optimus-ui/button';
import { Fieldset } from '@openng/optimus-ui/fieldset';
import { Panel } from '@openng/optimus-ui/panel';
import { Dialog } from '@openng/optimus-ui/dialog';
import { Drawer } from '@openng/optimus-ui/drawer';
import { Card } from '@openng/optimus-ui/card';
import { TabPanel } from '@openng/optimus-ui/tabs';

import { AccordionPanel } from '@openng/optimus-ui/accordion';
import { Toolbar } from '@openng/optimus-ui/toolbar';
import { Chip } from '@openng/optimus-ui/chip';
import { Badge } from '@openng/optimus-ui/badge';
import { Tag } from '@openng/optimus-ui/tag';
import { Checkbox } from '@openng/optimus-ui/checkbox';
import { RadioButton } from '@openng/optimus-ui/radiobutton';
import { ToggleButton } from '@openng/optimus-ui/togglebutton';
import { InputText } from '@openng/optimus-ui/inputtext';
import { Textarea } from '@openng/optimus-ui/textarea';
import { InputNumber } from '@openng/optimus-ui/inputnumber';
import { Select } from '@openng/optimus-ui/select';
import { MultiSelect } from '@openng/optimus-ui/multiselect';
import { Listbox } from '@openng/optimus-ui/listbox';
import { DatePicker } from '@openng/optimus-ui/datepicker';
import { Slider } from '@openng/optimus-ui/slider';
import { ProgressBar } from '@openng/optimus-ui/progressbar';
import { Steps } from '@openng/optimus-ui/steps';

import { Galleria } from '@openng/optimus-ui/galleria';

export interface LabelTarget {
  set(key: string, value: string): void;
}
export const GEBO_MULILANGUAGE_TARGET = new InjectionToken<LabelTarget>('GEBO_MULILANGUAGE_TARGET');

// =========== Utilities ===========
export function safeSet(instance: any, key: string, value: any) {
  try {
    const actual = instance[key];
    if (isSignal(actual)) {
      // an input that is a signal (the header of p-dialog) takes the value as Angular gives it:
      // the string in its place would break the component, which calls it. A computed one is left
      const node = (actual as any)[SIGNAL];
      node.applyValueToInputSignal?.(node, value);
    } else {
      instance[key] = value;
    }
  } catch { }
  // best-effort change detection (molti componenti P* hanno cd o changeDetector)
  try { instance.cd?.markForCheck?.(); } catch { }
  try { instance.changeDetector?.markForCheck?.(); } catch { }
}

export class LabelTargetParent implements LabelTarget {
  constructor(private applied?: any) {

  }
  set(key: string, value: string) {
    if (!this.applied) return;
    safeSet(this.applied, key, value);
  }
}
// =========== Button ===========
@Directive({
  selector: 'p-button[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PButtonLabelTarget }],
  standalone: false
})
export class PButtonLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private btn: Button) {
    super(btn);
  }
}

// =========== Button directive: <button pButton label="..."> ===========
// pButton reads label as an input, so the translated attribute alone leaves
// the shown text in English: the translation is set on the directive itself.
@Directive({
  selector: '[pButton][gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PButtonDirectiveLabelTarget }],
  standalone: false
})
export class PButtonDirectiveLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Self() private btn: ButtonDirective) {
    super(btn);
  }
}

// =========== Fieldset ===========
@Directive({
  selector: 'p-fieldset[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PFieldSetLabelTarget }],
  standalone: false
})
export class PFieldSetLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private fs: Fieldset) {
    super(fs);

  }

}

// =========== Panel ===========
@Directive({
  selector: 'p-panel[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PPanelLabelTarget }],
  standalone: false
})
export class PPanelLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Self() private pnl: Panel) { super(pnl); }
  override set(key: string, value: string): void {
    super.set(key,value);
    if (key==="header") {
      super.set("_header",value)
    }
  }
}

// =========== Dialog ===========
@Directive({
  selector: 'p-dialog[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PDialogLabelTarget }],
  standalone: false
})
export class PDialogLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private dlg: Dialog) { super(dlg); }

}

// =========== Sidebar ===========
@Directive({
  selector: 'p-drawer[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PSidebarLabelTarget }],
  standalone: false
})
export class PSidebarLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private sb: Drawer) {
    super(sb);
  }
}

// =========== Card ===========
@Directive({
  selector: 'p-card[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PCardLabelTarget }],
  standalone: false
})
export class PCardLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private card: Card) {
    super(card);
  }
}

// =========== TabView / TabPanel ===========
@Directive({
  selector: 'p-tabpanel[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PTabPanelLabelTarget }],
  standalone: false
})
export class PTabPanelLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Self() private tp: TabPanel) {
    super(tp);
  }

}

// =========== Accordion / AccordionTab ===========
@Directive({
  selector: 'p-accordion-panel[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PAccordionTabLabelTarget }],
  standalone: false
})
export class PAccordionTabLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private tab: AccordionPanel) {
    super(tab);
  }

}

// =========== Toolbar ===========
@Directive({
  selector: 'p-toolbar[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PToolbarLabelTarget }],
  standalone: false
})
export class PToolbarLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private tb: Toolbar) {
    super(tb);
  }

}

// =========== Badge / Tag / Chip ===========
@Directive({
  selector: 'p-badge[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PBadgeLabelTarget }],
  standalone: false
})
export class PBadgeLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private b: Badge) {
    super(b);
  }

}

@Directive({
  selector: 'p-tag[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PTagLabelTarget }],
  standalone: false
})
export class PTagLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private t: Tag) {
    super(t);
  }

}

@Directive({
  selector: 'p-chip[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PChipLabelTarget }],
  standalone: false
})
export class PChipLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private c: Chip) {
    super(c);
  }
}

// =========== Checkbox / Radio / Toggle ===========
@Directive({
  selector: 'p-checkbox[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PCheckboxLabelTarget }],
  standalone: false
})
export class PCheckboxLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private ckb: Checkbox) {
    super(ckb);
  }

}

@Directive({
  selector: 'p-radiobutton[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PRadioLabelTarget }],
  standalone: false
})
export class PRadioLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private rb: RadioButton) {
    super(rb);
  }

}

@Directive({
  selector: 'p-togglebutton[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PToggleLabelTarget }],
  standalone: false
})
export class PToggleLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private tb: ToggleButton) {
    super(tb);
  }
}

// =========== Input* & Selectors ===========
@Directive({
  selector: 'p-inputtext[gebo-ai-label], input[pInputText][gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PInputTextLabelTarget }],
  standalone: false
})
export class PInputTextLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private it: InputText) {
    super(it);
  }

}

@Directive({
  selector: 'textarea[pTextarea][gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PInputTextareaLabelTarget }],
  standalone: false
})
export class PInputTextareaLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private ta: Textarea) {
    super(ta);
  }

}

@Directive({
  selector: 'p-inputnumber[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PInputNumberLabelTarget }],
  standalone: false
})
export class PInputNumberLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private inn: InputNumber) {
    super(inn);
  }

}

@Directive({
  selector: 'p-select[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PDropdownLabelTarget }],
  standalone: false
})
export class PDropdownLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private dd: Select) {
    super(dd);
  }

}

@Directive({
  selector: 'p-multiselect[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PMultiSelectLabelTarget }],
  standalone: false
})
export class PMultiSelectLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private ms: MultiSelect) {
    super(ms);
  }

}

@Directive({
  selector: 'p-listbox[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PListboxLabelTarget }],
  standalone: false
})
export class PListboxLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private lb: Listbox) {
    super(lb);
  }

}

// =========== Calendar ===========
@Directive({
  selector: 'p-datepicker[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PCalendarLabelTarget }],
  standalone: false
})
export class PCalendarLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private cal: DatePicker) {
    super(cal);
  }

}

// =========== Slider / Progress ===========
@Directive({
  selector: 'p-slider[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PSliderLabelTarget }],
  standalone: false
})
export class PSliderLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private sl: Slider) {
    super(sl);
  }

}

@Directive({
  selector: 'p-progressbar[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PProgressBarLabelTarget }],
  standalone: false
})
export class PProgressBarLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private pb: ProgressBar) {
    super(pb);
  }

}

// =========== Steps / BreadCrumb / Galleria (model-based) ===========
@Directive({
  selector: 'p-steps[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PStepsLabelTarget }],
  standalone: false
})
export class PStepsLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private st: Steps) {
    super(st);
  }

}


@Directive({
  selector: 'p-galleria[gebo-ai-label]',
  providers: [{ provide: GEBO_MULILANGUAGE_TARGET, useExisting: PGalleriaLabelTarget }],
  standalone: false
})
export class PGalleriaLabelTarget extends LabelTargetParent {
  constructor(@Optional() @Host() private gal: Galleria) {
    super(gal);
  }

}


