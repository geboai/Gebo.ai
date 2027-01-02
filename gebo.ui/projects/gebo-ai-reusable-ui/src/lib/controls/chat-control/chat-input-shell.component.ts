import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild, ChangeDetectionStrategy } from '@angular/core';
import { FormControl, FormGroup } from '@angular/forms';
import { GeboChatRequest, GeboChatResponse, GeboChatUserInfo, GUserChatInfo, PipelineChatMenu, PipelineChatMenuItem } from '@gebo.ai/gebo-ai-rest-api';
import { GeboAITranslationService } from '../field-translation-container/gebo-translation.service';
import { findMatchingTranlations, UIExistingText } from '../field-translation-container/text-language-resources';
import { MenuItem } from '@openng/optimus-ui/api';

import { IGeboChatMessage } from '../../services/gebo-chat-message';
import { PipelineRoutingOption } from './pipeline-routing-option';
import { Chip } from '@openng/optimus-ui/chip';
import { timer } from 'rxjs';
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from '../field-host-component-iface/field-host-component-iface';
import { VoiceMode, VoiceUnavailableReason, VoiceWrittenOnlyReason } from '../audio-control/audio-control.component';

/** What is being done for a question spoken. */
export type VoicePhase = 'transcribing' | 'waiting' | 'answering' | 'speaking';

function sameStringsIgnoreOrder(a: string[], b: string[]): boolean {
  if (a.length !== b.length) {
    return false;
  }

  const aSorted = [...a].sort();
  const bSorted = [...b].sort();

  return aSorted.every((value, index) => value === bSorted[index]);
}
function iconByProduct(productId: string): string | undefined {
  let out: string | undefined = undefined;
  /* .pi.pi-git,
.pi.pi-sharepoint,
.pi.pi-onedrive,
.pi.pi-google-workspace,
.pi.pi-google-drive,
.pi.pi-confluence,
.pi.pi-jira  */
  if (productId) {
    switch (productId) {
      case "google-drive": {
        return "pi pi-google-drive";
      }
      case "confluence": {
        return "pi pi-confluence";
      }
      case "jira": {
        return "pi pi-jira";
      } break;
      case "sharepoint": {
        return "pi pi-sharepoint";
      };
      case "google": {
        return "pi pi-google";
      };
    }
  }
  return out;
}

const CHAT_WITH_FILES_PIPELINE_ROUTE = "CHAT_WITH_FILES";
const chatWithFilesPipelineOption: PipelineRoutingOption = {
  optionId: CHAT_WITH_FILES_PIPELINE_ROUTE,
  description: "Chat with file(s)",
  chatPipelineProcessId: CHAT_WITH_FILES_PIPELINE_ROUTE,
  icon: "pi pi-file-import",
  pipelineParams: undefined,
  defaultOption: false
};



@Component({
  selector: 'gebo-ai-chat-input-shell',
  templateUrl: './chat-input-shell.component.html',
  styleUrls: ['./chat-input-shell.component.scss'],
  standalone: false,
  changeDetection: ChangeDetectionStrategy.Eager,
  providers: [
    { provide: GEBO_AI_MODULE, useValue: "GeboAIChatControlModule", multi: false },
    { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIChatInputShellComponent"), multi: false }
  ]
})
export class GeboAIChatInputShellComponent implements OnInit, OnChanges {


  @Input() interactions: any[] | null = null;
  @Input() formGroup!: FormGroup;

  @Input() ragsystem!: boolean;
  /**
   * When true the company/userspace file browsers are unavailable: the
   * choose-documents panel is not rendered and the "Browse/search company
   * file(s)" menu entry is hidden.
   */
  @Input() disableFilesBrowsers: boolean = false;
  /**
   * True when the host holds selected external-search results to chat with. These
   * are not part of the form, so they must be signalled explicitly to keep the
   * "chat with documents" modality active.
   */
  @Input() hasExternalChatWithDocs: boolean = false;
  @Input() chatUserInfos?: GeboChatUserInfo;
  @Input() knowledgeBaseCodes?: string[] = undefined;

  @Input() chatInfo?: GUserChatInfo;
  @Input() userChatContextCode?: string;

  @Input() capabilities: any;
  @Input() currentAudioTrack: any;
  /** The voice mode of the last question spoken. */
  @Input() voiceMode?: VoiceMode;
  /** What is being done for the question spoken; undefined when nothing is. */
  @Input() voicePhase?: VoicePhase;
  /** An answer is being read aloud live. */
  @Input() liveAnswering: boolean = false;
  /** A live conversation is going on. */
  @Input() voiceConversation: boolean = false;
  /** The live conversation is ready for the next question. */
  @Input() voiceListening: boolean = false;
  @Output() voiceConversationEnded = new EventEmitter<void>();
  @Input() loading = false;
  @Input() streaming: boolean = false;
  @Input() routingChoiceSelector?: string;
  @Output() loadingChange: EventEmitter<boolean> = new EventEmitter();
  // flags per le dialog
  @Input() openSelectDocumentsWindow = false;
  @Output() openSelectDocumentsWindowChange = new EventEmitter<boolean>();

  @Input() openedUploadDocumentsWindow = false;
  @Input() pipelineChatMenu: PipelineChatMenu[] = [];
  protected runningPipelineRouting?: PipelineRoutingOption;
  protected choosedPipelineRoutingChip?: PipelineRoutingOption;
  protected defaultPipelineRouting?: PipelineRoutingOption;
  @Output() openedUploadDocumentsWindowChange = new EventEmitter<boolean>();
  // Eventi verso il parent
  @Output() newSessionCreatedOnUpload = new EventEmitter<any>();
  @Output() speechEvent = new EventEmitter<{ data: any; url: string; mode: VoiceMode; last: boolean }>();
  /** The person starts to speak: emitted from their click. */
  @Output() voiceStarted = new EventEmitter<VoiceMode>();
  @Output() silenceVoice = new EventEmitter<void>();
  @Output() messageSubmit = new EventEmitter<void>();
  @Output() messageSend = new EventEmitter<void>();
  @Output() deepSearchChatRequest: EventEmitter<GeboChatRequest> = new EventEmitter();
  @Output() deepsearchChatResponse: EventEmitter<GeboChatResponse> = new EventEmitter();
  @Output() nextRoutingChoice: EventEmitter<PipelineRoutingOption> = new EventEmitter();
  @Output() stopReactiveChat: EventEmitter<string | undefined> = new EventEmitter();
  // the route the running answer goes through, shown by the stream events in the answer
  @Output() runningPipelineRoutingChange: EventEmitter<PipelineRoutingOption | undefined> = new EventEmitter();
  @ViewChild("actualRoutingChoiceChip") chip!: Chip;
  /**
   * A message the user sent while the chat was busy (loading, or still answering):
   * it is kept and sent as soon as the chat is ready, instead of being dropped.
   */
  protected pendingSend: boolean = false;
  private staticBehaviorsMenuItems: MenuItem[] = [{
    id: "UploadFileMenuItem",
    icon: "pi pi-cloud-upload",
    label: "Upload file(s)",
    command: (event) => {
      this.openUploadDialog();


    }
  }, {
    id: "ChatWithDocsMenuItem",
    icon: "pi pi-search",
    label: "Browse/search company file(s)",
    disabled: true,
    command: (event) => {
      this.openSelectDocsDialog();
    }
  }];
  protected addBehaviorsMenu: MenuItem[] = this.enabledStaticBehaviorsMenuItems();

  /**
   * The static menu entries that are actually offered: the company files browser
   * entry is dropped altogether when the file browsers are disabled.
   */
  private enabledStaticBehaviorsMenuItems(): MenuItem[] {
    return this.staticBehaviorsMenuItems.filter(x => !(this.disableFilesBrowsers && x.id === "ChatWithDocsMenuItem"));
  }

  private allPipelineRoutingOptions: PipelineRoutingOption[] = [];
  protected nextRequestMode: "standard-chat" | "deep-search" = "standard-chat";
  protected requestTypeOptions: UIExistingText[] = [{ moduleId: "GeboAIReusableChatModel", entityId: "GeboAIChatInputShellComponent", componentId: "standard-chat", key: "label", fieldId: "label", text: "Chat", translation: "Chat" }, { moduleId: "GeboAIReusableChatModel", entityId: "GeboAIChatInputShellComponent", componentId: "deep-search", key: "label", fieldId: "label", text: "Deep search", translation: "Deep search" }];

  protected pendingDeepSearchRoutingOption?: PipelineRoutingOption;
  protected showDeepSearchSourcesChoice: boolean = false;

  protected clearNextPipelineRoute(): void {
    this.choosedPipelineRoutingChip = undefined;

  }
  protected setNextPipelineRoute(option: PipelineRoutingOption): void {
    if (option.chatPipelineProcessId === 'DEEP_SEARCH_RESPONSE' &&
      (!option.pipelineParams || Object.keys(option.pipelineParams).length === 0)) {
      this.pendingDeepSearchRoutingOption = option;
      this.showDeepSearchSourcesChoice = true;
      return;
    }

    this.choosedPipelineRoutingChip = option;
    this.nextRoutingChoice.emit(option);
  }
  public switchToChatWithDocuments(): void {
    this.setNextPipelineRoute(chatWithFilesPipelineOption);
  }
  public clearToDefaultMode(): void {
    if (this.defaultPipelineRouting) {
      this.setNextPipelineRoute(this.defaultPipelineRouting);
      if (this.chip) {
        this.chip.visible = true;
      }
    }

  }
  protected onDeepSearchSourcesChoosed(sources: any): void {
    if (this.pendingDeepSearchRoutingOption) {
      const newOption = { ...this.pendingDeepSearchRoutingOption };
      newOption.pipelineParams = {
        deepSearchedSystems: sources.deepSearchDataSources,
        knowledgeBases: sources.knowledgeBases
      };
      this.choosedPipelineRoutingChip = newOption;
      this.nextRoutingChoice.emit(newOption);
      this.pendingDeepSearchRoutingOption = undefined;
    }
    this.showDeepSearchSourcesChoice = false;
  }

  protected onDeepSearchSourcesSkipped(): void {
    this.pendingDeepSearchRoutingOption = undefined;
    this.showDeepSearchSourcesChoice = false;
  }
  protected removeRouteOption(option: PipelineRoutingOption): void {
    if (this.defaultPipelineRouting) {

      this.setNextPipelineRoute(this.defaultPipelineRouting);
      if (this.chip) {
        this.chip.visible = true;
      }
    }
  }
  get submitIcon(): string {
    if (this.loading) {
      return 'pi pi-spin pi-spinner';
    }

    return this.nextRequestMode === 'standard-chat'
      ? 'pi pi-search'
      : 'pi pi-deep-search';
  }
  protected chooseModeFormGroup: FormGroup = new FormGroup({
    nextRequestMode: new FormControl()
  });
  constructor(private translationService: GeboAITranslationService) {
    this.chooseModeFormGroup.controls["nextRequestMode"].valueChanges.subscribe(data => { this.nextRequestMode = data; });
    this.setStandardChatMode();
  }

  private setStandardChatMode(): void {
    this.setChatMode("standard-chat");
  }
  private setChatMode(mode: "standard-chat" | "deep-search"): void {
    this.nextRequestMode = mode;
    this.chooseModeFormGroup.controls["nextRequestMode"].setValue(mode);
  }


  ngOnInit(): void {
    this.translationService.translateOnActualLanguage(this.requestTypeOptions).subscribe({
      next: (resources) => {
        if (resources) {
          const matching = findMatchingTranlations(this.requestTypeOptions, resources);
          if (matching && matching.length === this.requestTypeOptions.length) {
            this.requestTypeOptions = matching;
          }
        }
      }
    });
  }
  private recreateMenuAndRouteOptions(): void {
    const newMenu: MenuItem[] = [...this.enabledStaticBehaviorsMenuItems()];
    const allPipelineRoutingOptions: PipelineRoutingOption[] = [chatWithFilesPipelineOption];
    this.pipelineChatMenu.forEach(menuItem => {
      if (menuItem.items && menuItem.items.length === 1) {
        //if single line menu ==> let's flat it directly as menu item with connected action
        const option: PipelineRoutingOption = this.createRoutingOption(menuItem.items[0]);
        allPipelineRoutingOptions.push(option);
        newMenu.push(this.createMenuLeaf(menuItem.items[0], option));
      } else {
        newMenu.push(this.createSubMenu(menuItem, allPipelineRoutingOptions, menuItem.description));
      }

    });
    this.allPipelineRoutingOptions = allPipelineRoutingOptions;
    this.defaultPipelineRouting = allPipelineRoutingOptions.find(x => x.defaultOption === true);
    if (this.defaultPipelineRouting) {
      this.setNextPipelineRoute(this.defaultPipelineRouting);
    }
    this.translationService.translateMenuItems("GeboAIChatControlModule", "ChatPipelinesMenu", newMenu).subscribe(items => {
      this.addBehaviorsMenu = items;
    });
    const textResources: UIExistingText[] = [];
    this.allPipelineRoutingOptions.forEach(x => {
      if (x.description) {
        const entry: UIExistingText = {
          moduleId: "GeboAIChatControlModule",
          entityId: "ChatPipelinesMenu",
          componentId: x.optionId,
          fieldId: "label",
          key: "label",
          text: x.description
        };
        textResources.push(entry);
      }
    });
    this.translationService.translateOnActualLanguage(textResources).subscribe(rcs => {
      if (rcs) {
        const data = findMatchingTranlations(textResources, rcs);
        data?.forEach(x => {
          const toBeLabelled = this.allPipelineRoutingOptions.find(y => y.optionId === x.componentId && x.fieldId === 'label');
          if (toBeLabelled) {
            // the translation, not the English source text the lookup was made with
            toBeLabelled.description = x.translation || x.text;
          }
        });
      }

    });

  }
  ngOnChanges(changes: SimpleChanges): void {
    if ((changes["loading"] || changes["streaming"]) && this.pendingSend && !this.loading && !this.streaming) {
      // after the change detection that ended the busy state, with the text the input holds then
      timer(0).subscribe(() => {
        if (this.pendingSend && !this.loading && !this.streaming) {
          this.onSendClick();
        }
      });
    }
    if (this.formGroup && changes["formGroup"]) {
      this.formGroup.valueChanges.subscribe({
        next: (req: GeboChatRequest) => {
          //if the actual chosen option is chat with documents and the user removes all the uploaded or selected files the 
          //default modality goest to agentic chat or default mode
          if (this.choosedPipelineRoutingChip && this.choosedPipelineRoutingChip.chatPipelineProcessId === CHAT_WITH_FILES_PIPELINE_ROUTE) {
            let hasDocuments: boolean = false;
            if (req.forcedRequestDocuments && req.forcedRequestDocuments.length) {
              hasDocuments = true;
            }
            if (req.userUploadedContents && req.userUploadedContents.length) {
              hasDocuments = true;
            }
            // Selected external-search results are "chat with" documents too, but they
            // live outside the form (they cannot be addressed by a code), so factor
            // their presence in explicitly to avoid reverting the modality.
            if (this.hasExternalChatWithDocs) {
              hasDocuments = true;
            }
            if (!hasDocuments && this.defaultPipelineRouting) {
              this.setNextPipelineRoute(this.defaultPipelineRouting);
            }
          }
        }
      });
    }
    if (changes["pipelineChatMenu"] && this.pipelineChatMenu) {
      this.recreateMenuAndRouteOptions();
    }
    if (changes["streaming"]) {
      if (this.streaming === false) {
        this.setChatMode("standard-chat");
      }
    }
    if (changes["disableFilesBrowsers"]) {
      if (this.disableFilesBrowsers) {
        this.closeSelectDocsDialog();
      }
      this.addBehaviorsMenu = this.addBehaviorsMenu.filter(x => !(this.disableFilesBrowsers && x.id === "ChatWithDocsMenuItem"));
    }
    if (changes["ragsystem"] || changes["disableFilesBrowsers"]) {
      const item = this.addBehaviorsMenu.find(x => x.id === "ChatWithDocsMenuItem");
      if (item) {
        item.disabled = !this.ragsystem || this.disableFilesBrowsers;
      }
      this.addBehaviorsMenu = [...this.addBehaviorsMenu];
    }
  }
  createRoutingOption(item: PipelineChatMenuItem, descriptionPrefix?: string): PipelineRoutingOption {
    const out: PipelineRoutingOption = {
      chatPipelineProcessId: item.routeOption,
      defaultOption: item.defaultOption === true,
      description: (descriptionPrefix && descriptionPrefix?.length ? descriptionPrefix + "/" : "") + item.description,
      optionId: item.optionId,
      icon: item?.icon ? item.icon : item?.productId ? iconByProduct(item.productId) : undefined,
      pipelineParams: undefined
    };
    if (item?.parameters && item.parameters.length) {
      const routingParams: any = {

      };
      item.parameters.forEach(par => {
        routingParams[par.parameterName] = par.parameterValue;
      });
      out.pipelineParams = routingParams;
    }
    return out;
  }
  createSubMenu(menuItem: PipelineChatMenu, options: PipelineRoutingOption[], descriptionPrefix?: string): MenuItem {
    const item: MenuItem = {
      id: menuItem.menuId,
      label: menuItem.description,
      icon: menuItem?.icon,
      items: []
    };
    menuItem.items.forEach(node => {
      const option: PipelineRoutingOption = this.createRoutingOption(node, descriptionPrefix);
      const menuItem: MenuItem = this.createMenuLeaf(node, option);
      options.push(option);
      item.items?.push(menuItem);
    });
    return item;
  }
  createMenuLeaf(leaf: PipelineChatMenuItem, option: PipelineRoutingOption): MenuItem {
    const item: MenuItem = {
      id: leaf.optionId,
      label: leaf.description,
      icon: leaf?.icon ? leaf.icon : leaf?.productId ? iconByProduct(leaf.productId) : undefined,
      command: () => {
        this.setNextPipelineRoute(option);
      }
    };

    return item;
  }
  onChoosedDocument(e: boolean): void {
    this.setNextPipelineRoute(chatWithFilesPipelineOption);
  }
  onSuccessfullUpload(e: boolean): void {
    this.setNextPipelineRoute(chatWithFilesPipelineOption);
  }
  onSubmit() {
    this.onSendClick();
  }

  /** Enter sends the message, Shift+Enter writes a new line. */
  onEnterKey(event: Event) {
    const keyboardEvent = event as KeyboardEvent;
    if (keyboardEvent.shiftKey || keyboardEvent.isComposing) {
      return;
    }
    // the new line of the key must not land in the input the sending clears
    event.preventDefault();
    this.onSubmit();
  }

  onSendClick() {
    if (this.formGroup?.invalid) {
      this.pendingSend = false;
      return;
    }
    if (this.loading || this.streaming) {
      // sent as soon as the chat is ready (see ngOnChanges)
      this.pendingSend = true;
      return;
    }
    this.pendingSend = false;
    //set the pipeline route visualizzation that will be runned
    this.runningPipelineRouting = this.choosedPipelineRoutingChip;
    this.runningPipelineRoutingChange.emit(this.runningPipelineRouting);
    this.messageSubmit.emit();
    //set a timer, and in 3 seconds go back to agenti chat
    timer(3000).subscribe({
      next: (v) => {
        if (this.defaultPipelineRouting) {

          this.setNextPipelineRoute(this.defaultPipelineRouting);

        }
      }
    });

  }
  onStreamError(error: any) {
    //this.streamNotificationsComponent.onError(error);
  }

  onStreamMessage(recvd: IGeboChatMessage) {
    if (recvd.contentObjectType === "PipelineRoutingInfos") {
      const pipelineRouterDecisionCode: string = recvd.content?.pipelineRouterDecisionCode;
      const parameters: any = recvd.content?.parameters;
      console.log("current chat pipeline type: " + pipelineRouterDecisionCode);
      //Check if the pipeline routing choosed is different from the one displayed
      if (pipelineRouterDecisionCode !== "WAITING" && pipelineRouterDecisionCode !== this.runningPipelineRouting?.chatPipelineProcessId) {
        this.runningPipelineRouting = this.findMatchingRoutingOption(pipelineRouterDecisionCode, parameters);
        this.runningPipelineRoutingChange.emit(this.runningPipelineRouting);
      }
    }
  }

  onNewSessionCreatedOnUploadInternal(evt: any) {
    this.newSessionCreatedOnUpload.emit(evt);
  }

  /** What speaking misses here: the browsers give the microphone to secure pages only. */
  protected get recordUnavailable(): VoiceUnavailableReason | undefined {
    if (window.isSecureContext === false) return 'insecure-context';
    return this.capabilities && this.capabilities.supportsTranscript !== true ? 'no-transcript-model' : undefined;
  }

  /** What the live voice misses here: as speaking, its answers being written when no model reads them. */
  protected get liveUnavailable(): VoiceUnavailableReason | undefined {
    return this.recordUnavailable;
  }

  /** Why the answers of the live voice are written only. */
  protected get liveWrittenOnly(): VoiceWrittenOnlyReason | undefined {
    if (!this.capabilities || this.capabilities.supportsSpeech === true) return undefined;
    // a voice that is configured and does not speak failed its last test
    return this.capabilities.speakingModel ? 'speech-model-failed' : 'no-speech-model';
  }

  onSpeechEventInternal(data: any, mode: VoiceMode = 'walkie-talkie', last: boolean = true) {
    this.speechEvent.emit({ data, url: 'noUrl', mode, last });
  }

  openUploadDialog() {
    this.nextRequestMode = "standard-chat";
    this.openedUploadDocumentsWindow = true;
    this.openedUploadDocumentsWindowChange.emit(true);
  }

  openSelectDocsDialog() {
    if (this.disableFilesBrowsers) {
      return;
    }
    this.nextRequestMode = "standard-chat";
    this.openSelectDocumentsWindow = true;
    this.openSelectDocumentsWindowChange.emit(true);
  }

  private closeSelectDocsDialog(): void {
    if (this.openSelectDocumentsWindow) {
      this.openSelectDocumentsWindow = false;
      this.openSelectDocumentsWindowChange.emit(false);
    }
  }

  onSkipDeepSearchEvent(_event: any): void {
    this.setStandardChatMode();
  }
  private findMatchingRoutingOption(pipelineRouterDecisionCode: string, parameters: any): PipelineRoutingOption | undefined {
    let runningRoutingChoice = this.allPipelineRoutingOptions.find(x => pipelineRouterDecisionCode === x?.chatPipelineProcessId);

    const detailedMatch = this.allPipelineRoutingOptions.find(x => {
      if (pipelineRouterDecisionCode !== x?.chatPipelineProcessId) {
        return false;
      }

      const hasParams1 = parameters && Object.keys(parameters).length > 0;
      const hasParams2 = x.pipelineParams && Object.keys(x.pipelineParams).length > 0;

      if (!hasParams1 && !hasParams2) {
        return true;
      }

      if (hasParams1 !== hasParams2) {
        return false;
      }

      const keys1 = Object.keys(parameters);
      const keys2 = Object.keys(x.pipelineParams);

      if (keys1.length !== keys2.length) {
        return false;
      }

      let matches = true;
      for (const key of keys1) {
        const ref1 = parameters[key];
        const ref2 = x.pipelineParams[key];
        if (Array.isArray(ref1) && Array.isArray(ref2)) {
          const arr1 = Array.from(ref1) as string[];
          const arr2 = Array.from(ref2) as string[];
          if (!sameStringsIgnoreOrder(arr1, arr2)) {
            matches = false;
            break;
          }
        } else if (ref1 !== ref2) {
          matches = false;
          break;
        }
      }
      return matches;
    });

    return detailedMatch ? detailedMatch : runningRoutingChoice;
  }
}
