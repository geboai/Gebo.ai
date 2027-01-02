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
 * 
 * This module implements a reusable chat component for the Gebo.ai system. It provides a flexible
 * chat interface that can work with both regular and RAG (Retrieval Augmented Generation) enabled
 * chat models. The component supports various features like streaming responses, speech-to-text,
 * text-to-speech, and chat history management.
 */

import { HttpClient, HttpErrorResponse } from "@angular/common/http";
import { AfterViewInit, Component, ContentChild, ElementRef, EventEmitter, forwardRef, HostListener, inject, Inject, Input, NgZone, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, TemplateRef, ViewChild, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { AdditionalContent, AnswerFeedbackRequest, BASE_PATH, CalledFunction, ChatWrittenFile, GConversationFile, GeboChatLibrariesControllerService, GBaseChatModelChoice, GChatAnswerFeedback, GeboChatControllerService, GeboChatPipelinesControllerService, GeboChatRequest, GeboChatResponse, GeboChatUserInfo, GeboRagChatControllerService, GeboTextToSpeechControllerService, GeboTranscriptControllerService, GeboUserChatsControllerService, GResponseDocumentRef, GUserChatInfo, GUserMessage, LLMGeneratedResource, ModelProviderCapabilities, PipelineChatMenu, SpeechRequest, TranscriptResponse, NetworkOfAgentsSuspendedState, WaitingConditionsControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { SuspensionAnswer } from "./chat-suspension-answer.component";
import { GeboAISuspensionTextsService, localizedSuspendedAnswer, SuspensionTexts } from "./chat-suspension-texts";
import { unansweredMessages } from "./unanswered-messages";
import { MermaidAPI } from "ngx-markdown";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { forkJoin, map, Observable, of, Subject } from "rxjs";
import { v4 as uuidv4 } from 'uuid';
import { AgenticChatRequestBody, ReactiveRagChatService } from "./reactive-chat.service";
import { GEBO_AI_FIELD_HOST, GEBO_AI_MODULE, GeboAIFieldHost } from "../field-host-component-iface/field-host-component-iface";
import { GeboAIChatsListService } from "../chats-menu/gebo-ai-chats-list.service";

import { IGeboChatMessage } from "../../services/gebo-chat-message";
import { GeboAIRootNotificationService } from "../../notifications/root-notification.service";
import { ExtendedConfirmation, GeboAITranslationService } from "../field-translation-container/gebo-translation.service";
import { GeboAIChatInputShellComponent, VoicePhase } from "./chat-input-shell.component";
import { VoiceMode } from "../audio-control/audio-control.component";
import { AudioElementPlayer, SpokenAnswer } from "../audio-control/spoken-answer";
import { recordingToWav } from "../audio-control/recording-wav";
import { GeboAIChatStreamEventsDisplayComponent } from "./chat-stream-events-display.component";
import { ConversationOpeningChoice, englishLanguageName } from "./conversation-opening.component";
import { PipelineRoutingOption } from "./pipeline-routing-option";
const loading_vocal_answer: ToastMessageOptions = { id: "LOADING_VOCAL_ANSWER", severity: "info", summary: "Loading vocal answer" };
const loading_vocal_answer_received: ToastMessageOptions = { id: "LOADING_VOCAL_ANSWER_RECEIVED", severity: "info", summary: "Vocal answer received" };
const your_speech_is_uploading: ToastMessageOptions = { id: "YOUR_SPEECH_IS_UPLOADING", severity: "info", summary: "Your speech is uploading" };
const no_speech_recognized: ToastMessageOptions = { id: "NO_SPEECH_RECOGNIZED", severity: "warn", summary: "No words were recognized in the recording" };
/** A question spoken: its phrases not yet in the input, in their order, and the words that are. */
interface SpokenQuestion {
    phrases: { text?: string }[];
    words: string;
    /** Nothing more is said: how it was spoken. */
    ended?: VoiceMode;
}

const speech_not_written: ToastMessageOptions = { id: "SPEECH_NOT_WRITTEN", severity: "error", summary: "Your recording could not be written down", detail: "The question was not sent: record it again or write it" };
const answer_not_read: ToastMessageOptions = { id: "ANSWER_NOT_READ", severity: "error", summary: "The answer could not be read aloud", detail: "You can read it in the chat" };
const chat_history_loaded: ToastMessageOptions = { id: "CHAT_HISTORY_LOADED", summary: "Chat history loaded", detail: "Chat history loaded successfully", severity: "success" };
const clean_chat_loaded: ToastMessageOptions = { id: "NEW_CHAT_LOADED", summary: "New chat loaded", detail: "New chat loaded successfully", severity: "success" };
const chat_branched: ToastMessageOptions = { id: "CHAT_BRANCHED", summary: "Chat branched", detail: "The conversation continues in a new chat, starting from the chosen answer", severity: "success" };
const fileExportLoaded: ToastMessageOptions = { id: "fileExportLoaded", summary: "File exported", detail: "Go to browser downloads section", severity: "succcess" };
/**
 * Interface representing a single chat interaction between the user and the AI,
 * containing both the request and potential response.
 */
/** A tool call the model is writing, as it streams: its arguments fill in until it is complete. */
interface StreamingToolCall {
    key: string;
    name?: string;
    arguments: string;
    complete: boolean;
};
interface GeboChatInteraction {
    request: GeboChatRequest;
    response?: GeboChatTemplatedResponse;
    loading?: boolean;
    pipelineRouterDecisionCode?: string;
    streamingModelName?: string;
    // The reasoning the model writes before its answer, as it streams: accumulated and shown in
    // the answer's place until the answer starts, never part of the answer.
    streamingThinking?: string;
    // The tool calls the model writes while answering, as they stream (GToolCallProgress): shown
    // under the reasoning until the answer ends, never part of the answer.
    streamingToolCalls?: StreamingToolCall[];
    // How many answers the stream of this answer delivered so far, as GeboChatResponse messages:
    // an agent working in cycles sends one per cycle, the final one included; the closing
    // envelope of the pipeline (lastMessage) repeats the final one and is not counted.
    // Undefined for an answer loaded from the history.
    receivedResponses?: number;
    // The answer stopped before its end: its text is what was streamed until then.
    interrupted?: boolean;
};

/**
 * Interface representing the structured response from the Gebo chat system,
 * including the model information, response content, and any referenced documents.
 */
interface GeboChatTemplatedResponse {
    id?: string;
    // the network of agents this answer suspended, waiting for the user's reaction
    networkOfAgentsSuspendedState?: NetworkOfAgentsSuspendedState;
    userChatContextCode?: string;
    usedChatModelCode?: string;
    usedChatModelProvider?: string;
    queryResponse?: any;
    query?: string;
    backendMessages?: Array<GUserMessage>;
    documentsRef?: Array<GResponseDocumentRef>;
    calledFunctions?: Array<CalledFunction>;
    generatedResources?: LLMGeneratedResource[];
    // the files the tools wrote while answering
    writtenFiles?: Array<GConversationFile>;
};
/**
 * What the custom areas of the chat (left, right, above the message box) receive
 * as the context of their template: the chat they are shown with and its state.
 * <ng-template #chatLeftArea let-chatInfo let-streaming="streaming" let-responses="responses">...</ng-template>
 */
export interface GeboAIReusableChatAreaContext {
    $implicit?: GUserChatInfo;
    chatInfo?: GUserChatInfo;
    userChatContextCode?: string;
    interactions: ReadonlyArray<any>;
    streaming: boolean;
    loading: boolean;
    /**
     * The last request the chat sent
     */
    request?: GeboChatRequest;
    /**
     * The last whole answer the chat received
     */
    response?: GeboChatResponse;
    /**
     * Every request the chat sends, when it sends it
     */
    requests: Observable<GeboChatRequest>;
    /**
     * Every answer the chat receives, once whole: one for each request, at the end of its
     * stream (an agent working in cycles gives only its final answer here)
     */
    responses: Observable<GeboChatResponse>;
}
const moduleId: string = "GeboAIChatControlModule";
const entityId: string = "GeboAIReusableChatComponent";
const scrollStart: number = 350;
/**
 * Pixels scrolled for a single wheel "line" when the mouse reports line based deltas
 */
const wheelLineHeight: number = 40;
/**
 * How long the resolved scrolling container stays valid before being looked up again
 */
const scrollHostCacheMillis: number = 250;
/**
 * Attribute by which an element that holds the chat declares itself the scroller of the
 * conversation (a panel beside a page, for instance): the chat scrolls that element from
 * the first message on, also while the conversation is still shorter than it, and never
 * the page around it.
 */
export const GEBO_AI_CHAT_SCROLL_HOST_ATTRIBUTE: string = "data-gebo-ai-chat-scroll-host";
/**
 * The streamed text of an answer is added to it at most once in this time: every
 * addition re-renders the whole markdown answer (highlighting, diagrams) and scrolls,
 * which done for every chunk freezes the page on long answers
 */
const streamedTextBatchMillis: number = 100;
/**
 * How long the chat keeps following an answer after it ended, so its final rendering
 * (markdown, diagrams, the found documents) is brought into view as well
 */
const followAnswerGraceMillis: number = 1500;
/**
 * Pixels from the bottom of the chat still counted as being at its end
 */
const followAnswerSlackPx: number = 24;
/**
 * Component that provides a reusable chat interface for Gebo.ai models.
 * Supports both standard chat and RAG-enabled conversations, with features like
 * streaming responses, speech recognition, and voice output. Manages chat history
 * and document references.
 */
@Component({
    selector: "gebo-ai-reusable-chat-component",
    templateUrl: "gebo-ai-reusable-chat.component.html",
    styleUrls: ["gebo-ai-reusable-chat.component.scss"],
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIChatControlModule", multi: false },
        {
            provide: GEBO_AI_FIELD_HOST, useExisting: forwardRef(() => GeboAIReusableChatComponent),
            multi: false
        }
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false
})
export class GeboAIReusableChatComponent implements OnInit, OnChanges, AfterViewInit, OnDestroy, GeboAIFieldHost {




    /**
     * Stores the capabilities of the current model provider
     */
    capabilities?: ModelProviderCapabilities;

    /**
     * List of knowledge base codes available for this chat
     */
    public knowledgeBaseCodes: string[] = [];
    protected userChatContextCode: string | undefined;
    protected currentPipelineRouterDecisionCode?: string;
    protected chatPipelinesMenu: PipelineChatMenu[] = [];

    /**
     * Determines if any loading operation is currently in progress
     */
    public get loading(): boolean {
        return this.loadingChatHistory === true || this.loadingChatResponse === true || this.loadingModelMetaInfo === true || this.waitingForTranscript === true || this.loadingChatMenu === true;
    }

    /**
     * Flag indicating if chat loading
     */
    public loadingSearchResult: boolean = false;

    /**
     * Flag indicating if chat history is being loaded
     */
    private loadingChatHistory: boolean = false;

    /**
     * Flag indicating if a chat response is being loaded
     */
    protected loadingChatResponse: boolean = false;

    /**
     * Flag indicating if model metadata is being loaded
     */
    private loadingModelMetaInfo: boolean = false;

    private loadingChatMenu: boolean = false;
    /**
     * Flag indicating if waiting for speech-to-text transcript
     */
    private waitingForTranscript: boolean = false;

    /** A spoken message waits for the answer streaming now: once sent, its answer is spoken too. */
    private spokenMessageWaiting?: VoiceMode;

    /** How the last question was spoken; undefined when it was written. */
    protected voiceMode?: VoiceMode;
    /** The answer read aloud while it is written. */
    protected liveVoice?: SpokenAnswer;
    private readonly speechPlayer = new AudioElementPlayer();
    /** A live conversation is going on: after each answer the next question is listened to. */
    protected voiceConversation: boolean = false;
    /** The voice failed in this conversation: it goes on with its answers written. */
    private voiceFailed: boolean = false;
    /** The question being spoken, or written down. */
    private spokenQuestion?: SpokenQuestion;
    /** The recordings without words, one after the other, of this conversation. */
    private wordless: number = 0;

    /** Whether the conversation is ready for the next question: nothing is being done, read or asked to the person. */
    protected get voiceListening(): boolean {
        return this.voiceConversation && !this.loading && !this.chatStreaming && !this.pendingSuspension
            && !this.spokenMessageWaiting && !this.waitingForAudiocontent && this.liveVoice?.active !== true;
    }

    /** The live conversation ends: the answer being written goes on, no longer read. */
    protected endVoiceConversation(): void {
        this.voiceConversation = false;
        this.liveVoice?.stop();
    }

    /** What is being done for the question spoken. */
    protected get voicePhase(): VoicePhase | undefined {
        if (!this.voiceMode) return undefined;
        if (this.waitingForTranscript) return "transcribing";
        if (this.spokenMessageWaiting && this.formGroup.value.query) return "waiting";
        if (this.voiceMode === "live" && this.liveVoice?.speaking) return "speaking";
        const answering = this.loadingChatResponse || this.chatStreaming || this.waitingForAudiocontent
            || (this.voiceMode === "live" && this.liveVoice?.active);
        return answering ? "answering" : undefined;
    }

    /** The person starts to speak: the answer being read is silenced. */
    onVoiceStarted(mode: VoiceMode): void {
        this.liveVoice?.stop();
        if (mode === "live" && !this.voiceConversation) {
            this.speechPlayer.allow();
            this.voiceFailed = false;
            this.wordless = 0;
        }
        this.voiceConversation = mode === "live";
    }

    /**
     * Flag indicating if waiting for audio content to load
     */
    private waitingForAudiocontent: boolean = false;

    /**
     * Maximum number of documents to display inline for an interaction before requiring a toggle
     */
    @Input() maxDisplayedDocs: number = 3;

    /**
     * Map tracking which interactions have their full document list expanded
     */
    public expandedInteractionsDocs: Map<string, boolean> = new Map();
    /** The called functions whose parameters are shown, as "<request id>#<function index>". */
    public expandedCalledFunctions: Set<string> = new Set();
    /** The interactions whose list of called functions is open, by request id: closed at first. */
    public expandedCalledFunctionLists: Set<string> = new Set();
    /** The parameters of each called function, parsed once. */
    private calledFunctionParamsCache: WeakMap<CalledFunction, { name: string, value: string }[]> = new WeakMap();

    /**
     * Flag indicating if a chat response is currently streaming
     */
    public chatStreaming: boolean = false;

    /**
     * The model named in the header of an interaction: the one its response says it
     * used, else the one its run announced while streaming; the component's model
     * name only while the last interaction is still streaming and no run announced
     * one yet. A completed reply no model ran for (answers recorded on a suspended
     * network, for example) names none, rather than the last model seen.
     */
    public headerModelNameOf(interaction: GeboChatInteraction, last: boolean): string {
        if (interaction?.response?.usedChatModelCode) {
            return interaction.response.usedChatModelCode;
        }
        if (interaction?.streamingModelName) {
            return interaction.streamingModelName;
        }
        return last && this.chatStreaming && !interaction?.response?.queryResponse ? this.modelName : "";
    }

    /**
     * Timestamp of the last update received during chat streaming
     */
    private chatStreamingUpdatedTime?: number;

    /**
     * Flag indicating if an error occurred during chat streaming
     */
    private chatStreamingErrorOccurred: boolean = false;
    protected openSelectDocumentsWindow: boolean = false;
    protected openedUploadDocumentsWindow: boolean = false;
    /**
     * Determines if the chat streaming might be failing based on timeout
     */
    public get isChatStreamingProbabilyFailing(): boolean {
        if (this.chatStreamingErrorOccurred === true) return true;
        if (this.chatStreaming !== true || this.chatStreamingUpdatedTime === undefined) return false;
        const actualTime: number = new Date().getTime();
        const chatUpdateTime: number = this.chatStreamingUpdatedTime;
        return actualTime >= chatUpdateTime + this.streamingTimeout;
    }

    /**
     * Array of chat interactions (request-response pairs)
     */
    public interactions: GeboChatInteraction[] = [];

    /**
     * Toast messages from the last interaction
     */
    public lastInteractionMessages: ToastMessageOptions[] = [];

    /**
     * Current audio file being played
     */
    public currentAudioTrack?: Blob;

    /**
     * Time in milliseconds after which streaming is considered failed
     */
    @Input() streamingTimeout: number = 10 * 60 * 1000;

    /**
     * Flag to use only REST API calls (no WebSockets)
     */
    @Input() useRestOnly: boolean = false;

    /**
     * Information about the current chat
     */
    @Input() chatInfo?: GUserChatInfo;

    /**
     * Title displayed for the chat
     */
    @Input() title?: string = "Chat";

    /**
     * Subtitle displayed for the chat
     */
    @Input() subtitle?: string = "";

    /**
     * Name of the model being used
     */
    @Input() modelName: string = "Chat model";

    /**
     * Flag indicating if RAG system should be used
     */
    @Input() ragsystem: boolean = false;

    /**
     * When true the user cannot browse or select company/userspace files: the
     * choose-documents panel (and the userspace files browser it hosts) is not
     * rendered and the chat menu entry that opens it is hidden/disabled.
     */
    @Input() disableFilesBrowsers: boolean = false;

    /**
     * Additional content (e.g. the document fragment(s) the user is editing) to
     * attach to every outgoing chat request as GeboChatRequest.additionalContents.
     * Driven by the host; when it changes it is copied into the request form group.
     */
    @Input() additionalContents: AdditionalContent[] = [];

    /**
     * Optional pipeline code to run for the agentic (RAG) chat path. When set it is
     * passed to the backend as the pipelineCode query parameter of the chat pipeline
     * stream, selecting a specific pipeline (e.g. "office-assistant"). When unset the
     * backend uses its default pipeline.
     */
    @Input() pipelineId?: string;

    /**
     * Emits the additionalContent produced by the backend when a chat stream ends:
     * the last GeboChatResponse of the stream carrying a non-empty additionalContent
     * list (e.g. the office assistant's document part to insert into the document).
     */
    @Output() outputAdditionalContents: EventEmitter<AdditionalContent[]> = new EventEmitter<AdditionalContent[]>();

    /**
     * Event emitted when a cancel action is triggered
     */
    @Output() cancelAction: EventEmitter<boolean> = new EventEmitter();

    /**
     * Event emitted when a chat is deleted
     */
    @Output() deleteChatAction: EventEmitter<GUserChatInfo> = new EventEmitter();

    /**
     * Event emitted when a new chat is added
     */
    @Output() addedChatAction: EventEmitter<GUserChatInfo> = new EventEmitter();
    @Output() updatedChatAction: EventEmitter<GUserChatInfo> = new EventEmitter();
    /**
     * Emitted with the new chat created by branching this one from one of its answers
     */
    @Output() branchedChatAction: EventEmitter<GUserChatInfo> = new EventEmitter();
    /**
     * A page of the application the answer being written asks to show (the stream's
     * GUserInterfaceNavigation), by its route as ui/admin/users-groups: whoever hosts the
     * chat moves to it. The chat itself moves nowhere.
     */
    @Output() userInterfaceNavigationAction: EventEmitter<string> = new EventEmitter();

    /**
     * The custom areas of the chat, empty and not even laid out unless the page reusing it
     * fills them: on the left of the chat, on its right, and between the message box and the
     * controls over it. Filled by a template inside the component's tag
     * (<ng-template #chatLeftArea>, #chatRightArea, #chatAboveInputArea) or given
     * through the inputs, which win over the inner templates.
     */
    @Input() leftAreaTemplate?: TemplateRef<GeboAIReusableChatAreaContext>;
    @Input() rightAreaTemplate?: TemplateRef<GeboAIReusableChatAreaContext>;
    @Input() aboveInputAreaTemplate?: TemplateRef<GeboAIReusableChatAreaContext>;
    @ContentChild("chatLeftArea") projectedLeftAreaTemplate?: TemplateRef<GeboAIReusableChatAreaContext>;
    @ContentChild("chatRightArea") projectedRightAreaTemplate?: TemplateRef<GeboAIReusableChatAreaContext>;
    @ContentChild("chatAboveInputArea") projectedAboveInputAreaTemplate?: TemplateRef<GeboAIReusableChatAreaContext>;

    protected get leftArea(): TemplateRef<GeboAIReusableChatAreaContext> | undefined {
        return this.leftAreaTemplate || this.projectedLeftAreaTemplate;
    }

    protected get rightArea(): TemplateRef<GeboAIReusableChatAreaContext> | undefined {
        return this.rightAreaTemplate || this.projectedRightAreaTemplate;
    }

    protected get aboveInputArea(): TemplateRef<GeboAIReusableChatAreaContext> | undefined {
        return this.aboveInputAreaTemplate || this.projectedAboveInputAreaTemplate;
    }

    private readonly chatRequestsSubject: Subject<GeboChatRequest> = new Subject<GeboChatRequest>();
    private readonly chatResponsesSubject: Subject<GeboChatResponse> = new Subject<GeboChatResponse>();
    /**
     * Every request the chat sends, when it sends it
     */
    public readonly chatRequests$: Observable<GeboChatRequest> = this.chatRequestsSubject.asObservable();
    /**
     * Every answer the chat receives, once whole (see GeboAIReusableChatAreaContext.responses)
     */
    public readonly chatResponses$: Observable<GeboChatResponse> = this.chatResponsesSubject.asObservable();
    public lastChatRequest?: GeboChatRequest;
    public lastChatResponse?: GeboChatResponse;
    /**
     * The suspended network of agents the conversation waits for: set by the answer that
     * suspended it and when the conversation is opened again, cleared when answered or
     * skipped. While a mandatory one is pending only the answer can be sent.
     */
    public pendingSuspension?: NetworkOfAgentsSuspendedState;
    private readonly suspensionTexts = inject(GeboAISuspensionTextsService);
    /** The answers shown with their questions in the user's language, by response: computed once per text and language. */
    private readonly localizedAnswers = new WeakMap<object, { answer: string, texts: SuspensionTexts, localized: string }>();

    /**
     * The answer as the chat shows it: a run that suspended has the questions it asks,
     * which the backend appends in English, in the language the UI shows
     * (see localizedSuspendedAnswer); any other answer as it is.
     */
    public localizedAnswer(response: GeboChatResponse | undefined | null, answer: string | undefined | null): string | undefined | null {
        const state = response?.networkOfAgentsSuspendedState;
        if (!response || !answer || !state?.conditions?.length) {
            return answer;
        }
        const texts = this.suspensionTexts.texts;
        const cached = this.localizedAnswers.get(response);
        if (cached && cached.answer === answer && cached.texts === texts) {
            return cached.localized;
        }
        const localized = localizedSuspendedAnswer(answer, state, texts) ?? answer;
        this.localizedAnswers.set(response, { answer, texts, localized });
        return localized;
    }

    /** Why a question has no answer, shown in its place. */
    protected readonly unansweredMessages = unansweredMessages;

    protected get areaContext(): GeboAIReusableChatAreaContext {
        return {
            $implicit: this.chatInfo,
            chatInfo: this.chatInfo,
            userChatContextCode: this.userChatContextCode,
            interactions: this.interactions,
            streaming: this.chatStreaming,
            loading: this.loading,
            request: this.lastChatRequest,
            response: this.lastChatResponse,
            requests: this.chatRequests$,
            responses: this.chatResponses$
        };
    }

    private notifyChatRequest(request: GeboChatRequest): void {
        this.lastChatRequest = request;
        this.chatRequestsSubject.next(request);
    }

    private notifyChatResponse(response: GeboChatResponse): void {
        this.lastChatResponse = response;
        this.chatResponsesSubject.next(response);
    }

    @ViewChild(GeboAIChatInputShellComponent) chatInputShell!: GeboAIChatInputShellComponent;
    // shown in the last answer, between its reasoning and its text, while it streams
    @ViewChild(GeboAIChatStreamEventsDisplayComponent) streamEventsDisplay?: GeboAIChatStreamEventsDisplayComponent;
    /**
     * Configuration options for Mermaid diagrams
     */
    public options: MermaidAPI.MermaidConfig = {
        fontFamily: '"trebuchet ms", verdana, arial, sans-serif',
        logLevel: "info",
        theme: "dark"
    };

    /**
     * Form group for chat input and configuration
     */
    formGroup: FormGroup = new FormGroup({
        chatProfileCode: new FormControl(),
        userChatContextCode: new FormControl(),
        chatModelCode: new FormControl(),
        forcedRequestDocuments: new FormControl(),
        query: new FormControl(),
        userUploadedContents: new FormControl(),
        deepSearchDataSources: new FormControl(),
        additionalContents: new FormControl([])
    });
    protected currentPipelineRoutingOption?: PipelineRoutingOption;
    protected runningPipelineRouting?: PipelineRoutingOption;
    /**
     * Form group for chat information
     */
    chatInfoFormGroup: FormGroup = new FormGroup(
        {
            code: new FormControl(),
            description: new FormControl(),
            username: new FormControl(),
            chatProfileCode: new FormControl(),
            chatModelCode: new FormControl(),
            ragChat: new FormControl(),
            chatCreationDateTime: new FormControl()
        }
    );
    /**
     * Scroll buttons
     */
    public showTopButton: boolean = false;
    public showBottomButton: boolean = false;

    /**
     * Host element, used to find the container the chat scrolls into
     */
    private readonly elementRef: ElementRef<HTMLElement> = inject(ElementRef);

    /**
     * Short lived cache of the scrolling container, wheel and scroll events are frequent
     */
    private scrollHost?: HTMLElement;
    private scrollHostResolvedAt: number = 0;
    /**
     * From the question sent until shortly after its answer ended, the chat keeps its end
     * in view while the reasoning, the stream events and the answer grow. Scrolling up
     * away from the end pauses it, scrolling back down to the end resumes it.
     */
    private followAnswer: boolean = false;
    private scrolledAwayFromAnswer: boolean = false;
    private lastChatScrollTop: number = 0;
    private followAnswerEndTimer?: ReturnType<typeof setTimeout>;
    private chatBodyResizeObserver?: ResizeObserver;
    private readonly chatScrollListener = (event: Event) => this.onChatScroll(event);
    @ViewChild("chatBody") chatBody?: ElementRef<HTMLElement>;
    private readonly ngZone: NgZone = inject(NgZone);
    /** Tells the lists of the user's chats that this chat changed: they show the last used first. */
    private readonly chatsList: GeboAIChatsListService = inject(GeboAIChatsListService);
    /**
     * Metadata about the current chat model
     */
    public modelMetaInfos?: GBaseChatModelChoice;

    /**
     * User info relevant to the chat
     */
    public chatUserInfos?: GeboChatUserInfo;

    /**
     * Flag to control visibility of user info overlay
     */
    public userInfoOverlayVisible: boolean = false;

    /**
     * Map tracking which documents are selected
     */
    private docSelectedMap: Map<string, boolean> = new Map();

    /**
     * When true, the user may "chat with" external-search results (a retrieved
     * GResponseDocumentRef carrying a nestedSearchResult) as if they were internal
     * documents. Fed from the backend ai.gebo.chatui.chatWithExternalFiles option.
     */
    @Input() chatWithExternalFiles: boolean = true;

    /**
     * When true the conversation is only read: its history is loaded and shown,
     * and nothing in it can be written or changed from here. No message box, no
     * upload, no answer to a suspended network of agents, no renaming or deleting,
     * no new chat branched from an answer; the feedbacks given are shown and cannot
     * be changed. For a page that shows a conversation to who is let read it and
     * not write in it.
     */
    @Input() readOnly: boolean = false;

    /**
     * True when the conversation that was loaded is closed: whatever opened it for
     * a work that has an end closed it when the work was over. It is told by the
     * history of the conversation, and the chat is then shown as when it is only read.
     */
    public closed: boolean = false;

    /** Nothing is written from here: the page asked so, or the conversation is closed. */
    public get nothingToWrite(): boolean {
        return this.readOnly === true || this.closed === true;
    }

    /**
     * External-search results the user picked to "chat with". Unlike internal
     * documents (tracked as plain codes in the forcedRequestDocuments control) these
     * cannot be addressed by a code, so their whole GResponseDocumentRef - including
     * its nestedSearchResult - is carried here and merged into the request's
     * forcedDocumentsRef at submit time.
     */
    private selectedExternalRefs: GResponseDocumentRef[] = [];

    /**
     * Flag to control visibility of the description change dialog
     */
    protected changeDescriptionDialogOpened: boolean = false;
    // The user's rating of each answer, by request id
    protected answerFeedbacks: Map<string, GChatAnswerFeedback> = new Map<string, GChatAnswerFeedback>();
    /** Every file the tools of the conversation wrote, as it holds them now: says which an answer's files can be downloaded. */
    public conversationWrittenFiles: ChatWrittenFile[] = [];
    protected feedbackDialogOpened: boolean = false;
    protected feedbackRequestId?: string;
    protected feedbackFormGroup: FormGroup = new FormGroup({ comment: new FormControl<string | null>(null) });
    protected savingFeedback: boolean = false;
    protected branching: boolean = false;

    /**
     * Constructor - injects all required services
     */

    public constructor(
        private geboUserChatsControllerService: GeboUserChatsControllerService,
        private confirmService: ConfirmationService,
        private chatService: GeboChatControllerService,
        private messageService: GeboAIRootNotificationService,
        private ragChatService: GeboRagChatControllerService,
        private reactiveChatService: ReactiveRagChatService,
        private geboAiTranslationService: GeboAITranslationService,
        private geboChatPipelineService: GeboChatPipelinesControllerService,
        private userChatControllerService: GeboUserChatsControllerService,
        private textToSpeechService: GeboTextToSpeechControllerService,
        private transcriptService: GeboTranscriptControllerService,
        private waitingConditionsService: WaitingConditionsControllerService,
        private chatLibrariesService: GeboChatLibrariesControllerService,
        private httpClient: HttpClient,
        @Inject(BASE_PATH) private basePath: string) {
        this.formGroup.controls["userChatContextCode"].valueChanges.subscribe({
            next: (userChatContextCode: string | undefined) => {
                this.userChatContextCode = userChatContextCode;
            }
        });
    }

    ngAfterViewInit(): void {
        this.ngZone.runOutsideAngular(() => {
            // scroll events do not bubble: the capture phase sees the chat's container too
            window.document.addEventListener("scroll", this.chatScrollListener, { capture: true, passive: true });
            if (this.chatBody && typeof ResizeObserver !== "undefined") {
                // the body grows once rendered, so its end is measured after the new content is laid out
                this.chatBodyResizeObserver = new ResizeObserver(() => {
                    if (this.followAnswer && !this.scrolledAwayFromAnswer) {
                        this.ngZone.run(() => this.scrollToBottom());
                    }
                    // a shrinking body pulls the view up by itself, its scroll event arriving
                    // after more content may have been added: that is not the user leaving the end
                    this.lastChatScrollTop = this.scrollPosition().position;
                });
                this.chatBodyResizeObserver.observe(this.chatBody.nativeElement);
            }
        });
    }

    ngOnDestroy(): void {
        window.document.removeEventListener("scroll", this.chatScrollListener, { capture: true });
        this.liveVoice?.stop();
        this.chatBodyResizeObserver?.disconnect();
        this.chatRequestsSubject.complete();
        this.chatResponsesSubject.complete();
        if (this.followAnswerEndTimer !== undefined) {
            clearTimeout(this.followAnswerEndTimer);
        }
    }

    private startFollowingAnswer(): void {
        if (this.followAnswerEndTimer !== undefined) {
            clearTimeout(this.followAnswerEndTimer);
            this.followAnswerEndTimer = undefined;
        }
        this.followAnswer = true;
        this.scrolledAwayFromAnswer = false;
        this.lastChatScrollTop = this.scrollPosition().position;
    }

    private stopFollowingAnswer(): void {
        if (this.followAnswerEndTimer !== undefined) {
            clearTimeout(this.followAnswerEndTimer);
        }
        this.followAnswerEndTimer = setTimeout(() => {
            this.followAnswerEndTimer = undefined;
            this.followAnswer = false;
        }, followAnswerGraceMillis);
    }

    /**
     * Pauses following when the user scrolls up away from the end (keys, scrollbar), resumes
     * it back at the end. Following only scrolls down, and the view pulled up by a shrinking
     * answer is taken as the new starting point (see ngAfterViewInit), so neither reads as
     * the user leaving.
     */
    private onChatScroll(event: Event): void {
        if (!this.followAnswer) {
            return;
        }
        const scrollHost: HTMLElement | undefined = this.resolveScrollHost();
        const target: EventTarget | null = event.target;
        const fromChatScroller: boolean = scrollHost
            ? target === scrollHost
            : (target === window.document || target === window.document.documentElement || target === window.document.body);
        if (!fromChatScroller) {
            return;
        }
        const { position, maxPosition } = this.scrollPosition();
        const atEnd: boolean = (maxPosition - position) <= followAnswerSlackPx;
        if (atEnd) {
            this.scrolledAwayFromAnswer = false;
        } else if (position < this.lastChatScrollTop) {
            this.scrolledAwayFromAnswer = true;
        }
        this.lastChatScrollTop = position;
    }

    @HostListener('window:scroll')
    onWindowScroll() {
        this.updateScrollButtons();
    }

    /**
     * Moves the chat up/down with the mouse wheel, on the same scrolling container
     * used by the up/down buttons. Wheel events aimed at an inner scrollable element
     * (the input textarea, a code block, a dropdown panel) are left to the browser.
     */
    @HostListener('wheel', ['$event'])
    public onWheel(event: WheelEvent): void {
        if (event.defaultPrevented || event.ctrlKey) {
            return;
        }
        if (Math.abs(event.deltaX) > Math.abs(event.deltaY)) {
            return;
        }
        const delta: number = this.normalizedWheelDelta(event);
        if (!delta) {
            return;
        }
        if (this.hasInnerScrollableTarget(event.target, delta)) {
            return;
        }
        const scrollHost: HTMLElement | undefined = this.resolveScrollHost();
        if (scrollHost) {
            scrollHost.scrollTop = scrollHost.scrollTop + delta;
        } else {
            window.scrollBy(0, delta);
        }
        event.preventDefault();
        if (delta < 0 && this.followAnswer) {
            // going back up to read: an answer still growing must not pull the view down again
            this.scrolledAwayFromAnswer = true;
        }
        this.updateScrollButtons();
    }

    public scrollToTop(): void {
        const scrollHost: HTMLElement | undefined = this.resolveScrollHost();
        if (scrollHost) {
            scrollHost.scrollTo({ top: 0, behavior: 'smooth' });
        } else {
            window.scrollTo({ top: 0, behavior: 'smooth' });
        }
        this.updateScrollButtons();
    }

    public scrollToBottom(): void {
        const scrollHost: HTMLElement | undefined = this.resolveScrollHost();
        if (scrollHost) {
            scrollHost.scrollTop = scrollHost.scrollHeight - scrollHost.clientHeight;
        } else {
            window.scrollTo(0, (window.document.body.scrollHeight - window.innerHeight));
        }
        this.updateScrollButtons();
    }

    /**
     * Refreshes the visibility of the up/down buttons against the current scroll position
     */
    private updateScrollButtons(): void {
        const { position, maxPosition } = this.scrollPosition();
        this.showTopButton = position > scrollStart;
        this.showBottomButton = (maxPosition - position) > scrollStart;
    }

    /**
     * Where the chat is scrolled to, and how far it can be scrolled
     */
    private scrollPosition(): { position: number, maxPosition: number } {
        const scrollHost: HTMLElement | undefined = this.resolveScrollHost();
        const position: number = scrollHost ? scrollHost.scrollTop : window.scrollY;
        const maxPosition: number = scrollHost
            ? (scrollHost.scrollHeight - scrollHost.clientHeight)
            : (window.document.body.scrollHeight - window.innerHeight);
        return { position, maxPosition };
    }

    /**
     * The element that actually scrolls the chat: the closest ancestor that declares itself
     * its scroller (GEBO_AI_CHAT_SCROLL_HOST_ATTRIBUTE) or is scrollable (a dialog body, for
     * instance), or undefined when the page itself is the scroller.
     */
    private resolveScrollHost(): HTMLElement | undefined {
        const now: number = Date.now();
        if ((now - this.scrollHostResolvedAt) < scrollHostCacheMillis) {
            return this.scrollHost;
        }
        this.scrollHost = undefined;
        this.scrollHostResolvedAt = now;
        let candidate: HTMLElement | null = this.elementRef?.nativeElement?.parentElement || null;
        while (candidate && candidate !== window.document.body && candidate !== window.document.documentElement) {
            if (candidate.hasAttribute(GEBO_AI_CHAT_SCROLL_HOST_ATTRIBUTE) || this.isScrollableElement(candidate)) {
                this.scrollHost = candidate;
                break;
            }
            candidate = candidate.parentElement;
        }
        return this.scrollHost;
    }

    /**
     * True when the wheel event started inside an element able to consume the scroll on its own
     */
    private hasInnerScrollableTarget(target: EventTarget | null, delta: number): boolean {
        const host: HTMLElement | undefined = this.elementRef?.nativeElement;
        let candidate: HTMLElement | null = (target instanceof HTMLElement) ? target : null;
        while (candidate && candidate !== host) {
            if (this.isScrollableElement(candidate) && this.canConsumeDelta(candidate, delta)) {
                return true;
            }
            candidate = candidate.parentElement;
        }
        return false;
    }

    private isScrollableElement(element: HTMLElement): boolean {
        if (element.scrollHeight <= element.clientHeight) {
            return false;
        }
        const overflowY: string = window.getComputedStyle(element).overflowY;
        return overflowY === "auto" || overflowY === "scroll" || overflowY === "overlay";
    }

    private canConsumeDelta(element: HTMLElement, delta: number): boolean {
        if (delta < 0) {
            return element.scrollTop > 0;
        }
        return element.scrollTop < (element.scrollHeight - element.clientHeight - 1);
    }

    /**
     * Converts the wheel delta to pixels, whatever unit the device reports
     */
    private normalizedWheelDelta(event: WheelEvent): number {
        if (event.deltaMode === WheelEvent.DOM_DELTA_LINE) {
            return event.deltaY * wheelLineHeight;
        }
        if (event.deltaMode === WheelEvent.DOM_DELTA_PAGE) {
            const host: HTMLElement | undefined = this.resolveScrollHost();
            return event.deltaY * (host ? host.clientHeight : window.innerHeight);
        }
        return event.deltaY;
    }

    public getEntityName(): string {
        return entityId;
    }

    /**
     * Checks if a document reference is chosen/selected
     * 
     * @param dr Document reference to check
     * @returns True if the document is selected
     */
    public isChoosed(dr: GResponseDocumentRef): boolean {
        if (dr.nestedSearchResult) {
            return this.isExternalRefChosen(dr);
        }
        if (!dr.documentCode) return false;
        return this.docSelectedMap.get(dr.documentCode) === true;
    }

    /**
     * Identity of an external ref: its uuid when present, else its document code.
     */
    private externalRefKey(dr: GResponseDocumentRef): string | undefined {
        return dr.uuid ? dr.uuid : dr.documentCode;
    }

    private isExternalRefChosen(dr: GResponseDocumentRef): boolean {
        const key = this.externalRefKey(dr);
        if (!key) return false;
        return this.selectedExternalRefs.some(x => this.externalRefKey(x) === key);
    }

    /**
     * The external-search results the user picked to chat with, shown as removable
     * chips distinct from the internal knowledge-base documents (which live in the
     * document picker panel, tracked as codes).
     */
    public get chosenExternalRefs(): GResponseDocumentRef[] {
        return this.selectedExternalRefs;
    }

    /**
     * Display label for an external ref chip.
     */
    public externalRefLabel(dr: GResponseDocumentRef): string {
        return dr.name ? dr.name : dr.shortCode ? dr.shortCode : dr.documentCode ? dr.documentCode : "";
    }

    /**
     * Removes a previously-selected external-search result from the chat-with list.
     */
    public removeExternalRef(dr: GResponseDocumentRef): void {
        const key = this.externalRefKey(dr);
        if (!key) {
            return;
        }
        this.selectedExternalRefs = this.selectedExternalRefs.filter(x => this.externalRefKey(x) !== key);
    }

    /**
     * Knowledge-base refs resolved from the picker's forcedRequestDocuments codes, kept
     * in sync so the unified "documents to chat with" control can show knowledge-base and
     * external documents together as GResponseDocumentRef.
     */
    private internalChatDocs: GResponseDocumentRef[] = [];

    /**
     * The unified list of documents chosen to chat with: knowledge-base documents
     * (resolved from the picker codes) plus external-search results. Rendered by the
     * gebo-ai-selected-chat-documents control - the choose-documents-panel keeps only the
     * knowledge-base selection role.
     */
    public get selectedChatDocuments(): GResponseDocumentRef[] {
        return [...this.internalChatDocs, ...this.selectedExternalRefs];
    }

    /**
     * Removes one document from the chat-with list, routing to the right store: an
     * external result leaves selectedExternalRefs; a knowledge-base document leaves the
     * forcedRequestDocuments codes (whose valueChanges re-resolves internalChatDocs).
     */
    public onRemoveChatDocument(dr: GResponseDocumentRef): void {
        if (dr.nestedSearchResult) {
            this.removeExternalRef(dr);
            return;
        }
        const codes: string[] = this.formGroup.controls["forcedRequestDocuments"].value || [];
        this.formGroup.controls["forcedRequestDocuments"].setValue(codes.filter(c => c !== dr.documentCode));
    }

    /** Clears every document chosen to chat with (knowledge-base and external). */
    public onClearChatDocuments(): void {
        this.selectedExternalRefs = [];
        this.formGroup.controls["forcedRequestDocuments"].setValue([]);
    }

    /** Resolves the picker's document codes into refs for the unified display. */
    private refreshInternalChatDocs(codes?: string[] | null): void {
        if (!codes || codes.length === 0) {
            this.internalChatDocs = [];
            return;
        }
        this.ragChatService.resolveForcedDocumentsRef(codes).subscribe({
            next: (refs) => { this.internalChatDocs = refs ?? []; },
            error: () => { this.internalChatDocs = []; }
        });
    }

    /**
     * Adds a document to the selected documents list
     * 
     * @param dr Document reference to add
     */
    public addToChoosed(dr: GResponseDocumentRef): void {
        if (dr.nestedSearchResult) {
            // External search result: carry the whole ref - a document code cannot
            // address it - and only when the feature is enabled (the backend enforces
            // the same gate, this just keeps the UI honest).
            if (!this.chatWithExternalFiles) {
                return;
            }
            if (!this.isExternalRefChosen(dr)) {
                this.selectedExternalRefs.push(dr);
                this.chatInputShell?.switchToChatWithDocuments();
            }
            return;
        }
        let actualChoosed: string[] = this.formGroup.controls["forcedRequestDocuments"].value;
        if (!actualChoosed) {
            actualChoosed = [];
        }
        if (dr.documentCode) {
            actualChoosed.push(dr.documentCode);
            this.formGroup.controls["forcedRequestDocuments"].setValue(actualChoosed);
            this.chatInputShell?.switchToChatWithDocuments();
        }
    }
    private loadAnswerFeedbacks(userChatContextCode: string): void {
        this.userChatControllerService.getAnswerFeedbacks(userChatContextCode).subscribe({
            next: (feedbacks) => {
                // The auth interceptor turns http errors into values: only arrays are feedbacks
                this.answerFeedbacks.clear();
                if (Array.isArray(feedbacks)) {
                    feedbacks.forEach(f => this.answerFeedbacks.set(f.requestId, f));
                }
            }
        });
    }

    /**
     * The rating the user gave to the answer of this interaction, if any
     */
    public ratingOf(interaction: GeboChatInteraction): GChatAnswerFeedback.RatingEnum | undefined {
        const requestId = interaction?.request?.id;
        return requestId ? this.answerFeedbacks.get(requestId)?.rating : undefined;
    }

    /**
     * Thumbs up / down: clicking the current rating again removes it; a negative
     * rating asks for an optional comment first.
     */
    public rateAnswer(interaction: GeboChatInteraction, rating: GChatAnswerFeedback.RatingEnum): void {
        if (this.nothingToWrite) {
            return;
        }
        const requestId = interaction?.request?.id;
        const chatCode = this.userChatContextCode;
        if (!requestId || !chatCode || this.savingFeedback) {
            return;
        }
        if (this.ratingOf(interaction) === rating) {
            this.savingFeedback = true;
            this.userChatControllerService.removeAnswerFeedback(chatCode, requestId).subscribe({
                next: (result: any) => {
                    if (!(result instanceof HttpErrorResponse)) {
                        this.answerFeedbacks.delete(requestId);
                    }
                },
                complete: () => this.savingFeedback = false,
                error: () => this.savingFeedback = false
            });
            return;
        }
        if (rating === GChatAnswerFeedback.RatingEnum.NEGATIVE) {
            this.feedbackRequestId = requestId;
            this.feedbackFormGroup.controls["comment"].setValue(this.answerFeedbacks.get(requestId)?.comment ?? null);
            this.feedbackDialogOpened = true;
            return;
        }
        this.saveFeedback(chatCode, requestId, rating, undefined);
    }

    public saveNegativeFeedback(): void {
        if (this.userChatContextCode && this.feedbackRequestId) {
            const comment: string | null = this.feedbackFormGroup.controls["comment"].value;
            this.saveFeedback(this.userChatContextCode, this.feedbackRequestId, GChatAnswerFeedback.RatingEnum.NEGATIVE,
                comment && comment.trim().length > 0 ? comment.trim() : undefined);
        }
        this.closeFeedbackDialog();
    }

    public closeFeedbackDialog(): void {
        this.feedbackDialogOpened = false;
        this.feedbackRequestId = undefined;
    }

    private saveFeedback(chatCode: string, requestId: string, rating: GChatAnswerFeedback.RatingEnum, comment: string | undefined): void {
        const request: AnswerFeedbackRequest = { userChatContextCode: chatCode, requestId: requestId, rating: rating, comment: comment };
        this.savingFeedback = true;
        this.userChatControllerService.setAnswerFeedback(request).subscribe({
            next: (saved) => {
                if (saved?.requestId) {
                    this.answerFeedbacks.set(saved.requestId, saved);
                }
            },
            complete: () => this.savingFeedback = false,
            error: () => this.savingFeedback = false
        });
    }

    /**
     * Creates a new chat holding this chat up to and including this answer, and hands it to the host
     */
    public branchFrom(interaction: GeboChatInteraction): void {
        if (this.nothingToWrite) {
            return;
        }
        const requestId = interaction?.request?.id;
        const chatCode = this.userChatContextCode;
        if (!requestId || !chatCode || this.branching) {
            return;
        }
        this.branching = true;
        this.userChatControllerService.branchChat(chatCode, requestId).subscribe({
            next: (branch) => {
                if (branch?.code) {
                    // straight to the root service: the host navigates to the branch and may
                    // destroy this component before its notifications input is processed
                    this.messageService.addMessage("GeboAIChatControlModule", entityId, chat_branched);
                    this.branchedChatAction.emit(branch);
                }
            },
            complete: () => this.branching = false,
            error: () => this.branching = false
        });
    }

    public exportResponse(userContextCode: string | undefined, responseId: string | undefined, format: string) {
        if (!userContextCode || !responseId) {
            console.error("Cannot export response: userContextCode or responseId is missing", { userContextCode, responseId });
            return;
        }
        const url = `${this.basePath}/api/users/GeboUserChatsController/exportResponse2file`;
        const params = {
            userContextCode: userContextCode,
            responseId: responseId,
            format: format
        };
        this.httpClient.get(url, {
            params: params,
            responseType: 'blob',
            withCredentials: true
        }).subscribe({
            next: (blob: Blob) => {
                const subscription = this.geboAiTranslationService.translateBackendMessage(fileExportLoaded as GUserMessage).subscribe({
                    next: (msg) => {
                        this.lastInteractionMessages = [msg as ToastMessageOptions];
                    },
                    complete: () => {
                        try {
                            subscription.unsubscribe();
                        } catch (e) { }
                    }
                });
                const filename = format === 'PDF' ? 'export.pdf' : 'export.docx';
                const fileURL = URL.createObjectURL(blob);
                const a = document.createElement('a');
                a.href = fileURL;
                a.download = filename;
                a.style.display = 'none';
                document.body.appendChild(a);
                a.click();
                a.remove();
                URL.revokeObjectURL(fileURL);
            },
            error: (err) => {
                console.error("Error exporting response:", err);
            }
        });
    }
    /**
     * Handles changes to input properties
     * Loads model info and chat history when chatInfo changes
     */
    ngOnChanges(changes: SimpleChanges): void {
        if (changes["additionalContents"]) {
            this.formGroup.controls["additionalContents"].setValue(this.additionalContents ?? []);
        }
        let menu2BeReloaded: boolean = false;
        if (changes["pipelineId"]) {
            menu2BeReloaded = true;
        }
        if (changes["chatInfo"] && this.chatInfo?.code !== this.userChatContextCode) {
            // another conversation: the answer of the one left is not read in it
            this.dropVoiceConversation();
        }
        if (this.chatInfo && changes["chatInfo"]) {
            this.formGroup.patchValue(this.chatInfo);
            this.chatInfoFormGroup.patchValue(this.chatInfo);
            let observables: [Observable<GBaseChatModelChoice>, Observable<GeboChatUserInfo>] | null = null;

            if (this.chatInfo.chatProfileCode) {
                menu2BeReloaded = true;
                observables = [this.ragChatService.getChatProfileModelMetaInfos(this.chatInfo.chatProfileCode), this.ragChatService.getChatModelUserInfoByChatProfileCode(this.chatInfo.chatProfileCode, this.pipelineId)];
            } else
                if (this.chatInfo.chatModelCode) {
                    observables = [this.chatService.getChatModelMetaInfos(this.chatInfo.chatModelCode), this.chatService.getChatModelUserInfo(this.chatInfo.chatModelCode, this.pipelineId)];
                }
            if (observables) {
                this.loadingModelMetaInfo = true;
                forkJoin(observables).subscribe({
                    next: (value) => {
                        this.modelMetaInfos = value[0];
                        this.knowledgeBaseCodes = value[1].knowledgeBases?.map(x => x.code).filter(y => y ? true : false) as string[];
                        this.chatUserInfos = value[1];

                    },
                    complete: () => {
                        this.loadingModelMetaInfo = false;
                    }
                });

            }
            if (this.chatInfo.chatModelCode) {
                this.chatService.getProviderCapabilities(this.chatInfo.chatModelCode, this.pipelineId).subscribe({
                    next: (capabilities) => {
                        this.capabilities = capabilities;
                    }

                });
            } else if (this.chatInfo.chatProfileCode && this.ragsystem === true) {
                this.ragChatService.getProfileProviderModelCapabilities(this.chatInfo.chatProfileCode, this.pipelineId).subscribe({
                    next: (capabilities) => {
                        this.capabilities = capabilities;
                    }

                });
            }
            this.loadChatHistory();

        }
        //here we load the proper menu for the actual chat pipeline. A pipeline-only
        //chat (a pipelineId with no chat profile - profiles are a RAG concept) still
        //has a menu to load, so the presence of a pipelineId is enough on its own.
        if (menu2BeReloaded === true && (this.chatInfo?.chatProfileCode || this.pipelineId)) {
            this.loadingChatMenu = true;
            this.geboChatPipelineService.getPersonalPipelinesChatMenu(this.chatInfo?.chatProfileCode, this.pipelineId).subscribe({
                next: (menu) => {
                    this.chatPipelinesMenu = menu;
                    this.loadingChatMenu = false;
                },
                error: () => {
                    // Reset on error too, or a failed menu load leaves loading stuck true.
                    this.loadingChatMenu = false;
                },
                complete: () => {
                    this.loadingChatMenu = false;
                }
            });

        }
    }

    /**
     * Loads chat history for the current chat
     */
    public loadChatHistory(): void {
        if (this.chatInfo?.code) {

            this.formGroup.controls["userChatContextCode"].setValue(this.chatInfo?.code);
            this.loadingChatHistory = true;
            this.loadingSearchResult = true;
            this.chatStreaming = false;
            this.chatStreamingErrorOccurred = false;
            this.chatStreamingUpdatedTime = undefined;
            this.geboUserChatsControllerService.getChatHistory(this.chatInfo?.code).subscribe({
                next: (value) => {
                    this.interactions = value?.interactions ? value.interactions as GeboChatInteraction[] : [];
                    this.closed = value?.closed === true;
                    this.loadingSearchResult = false;
                    this.chatInfoFormGroup.patchValue({ code: value.code, description: value.description });
                    this.lastInteractionMessages = this.interactions && this.interactions?.length > 0 ? [chat_history_loaded] : [clean_chat_loaded];
                    this.loadPendingSuspension(value?.code);
                    this.scrollToBottom();
                    if (value?.code && this.interactions.length > 0) {
                        this.loadAnswerFeedbacks(value.code);
                    } else {
                        this.answerFeedbacks.clear();
                    }
                    this.loadConversationWrittenFiles(value?.code);

                },
                complete: () => {
                    this.loadingChatHistory = false;
                }
            });
        } else {
            this.interactions = [];
            this.pendingSuspension = undefined;
            this.conversationWrittenFiles = [];
        }

    }

    /** The files the tools of the conversation wrote, read again once a run may have written some. */
    public loadConversationWrittenFiles(userChatContextCode?: string): void {
        if (!userChatContextCode) {
            this.conversationWrittenFiles = [];
            return;
        }
        this.chatLibrariesService.getChatWrittenFiles(userChatContextCode).subscribe({
            next: (written) => {
                this.conversationWrittenFiles = written || [];
                console.debug("[chat-written-files] conversation " + userChatContextCode + " has " + this.conversationWrittenFiles.length + " file(s) written by its tools");
            },
            error: (e) => {
                console.debug("[chat-written-files] the files written in conversation " + userChatContextCode + " could not be read", e);
                this.conversationWrittenFiles = [];
            }
        });
    }

    /** The suspended network of agents the conversation still waits for, shown again to be answered. */
    private loadPendingSuspension(userChatContextCode?: string): void {
        this.pendingSuspension = undefined;
        if (!userChatContextCode) return;
        this.geboChatPipelineService.pendingNetworkOfAgentsSuspension(userChatContextCode).subscribe({
            next: (state) => {
                this.pendingSuspension = state?.networkOfAgentsBlockId ? state : undefined;
            },
            error: (err) => {
                console.error("Cannot read the pending suspension of the conversation", err);
            }
        });
    }

    /** Whether a condition of the pending suspension is mandatory: only the answer can be sent. */
    public isMandatorySuspension(state?: NetworkOfAgentsSuspendedState): boolean {
        return !!state?.conditions?.some(c => c.attributes?.["mandatory"] !== false);
    }

    /**
     * The user answered the suspended network: the reaction respawns it, the answer shown
     * as the user's message of a new interaction.
     */
    public answerSuspension(answer: SuspensionAnswer): void {
        if (this.chatStreaming) return;
        const qry: GeboChatRequest = { ...this.formGroup.value };
        qry.id = uuidv4();
        qry.streamResponse = true;
        qry.query = answer.text;
        qry.userUploadedContents = [];
        qry.networkOfAgentsSuspendedStateReaction = answer.reaction;
        this.pendingSuspension = undefined;
        this.startFollowingAnswer();
        this.notifyChatRequest(qry);
        this.callReactiveChat(qry, false, true, this.voiceConversation);
    }

    /** The user leaves an optional question unanswered: the conversation goes on, the run is dropped. */
    public skipSuspension(): void {
        if (!this.isMandatorySuspension(this.pendingSuspension)) {
            this.pendingSuspension = undefined;
        }
    }

    /**
     * The user abandons the suspended run: asked to confirm, the block is dropped where
     * it stands, never to be resumed, and the conversation is free.
     */
    public abandonSuspension(blockId: string): void {
        if (this.chatStreaming || !blockId) return;
        const confirmation: ExtendedConfirmation = {
            id: "ABANDON_SUSPENSION_ACTION",
            header: "Abandon the waiting run",
            message: "The agents' run will be abandoned, its questions never answered, and the conversation will be free. Abandon it?",
            accept: () => {
                this.waitingConditionsService.abandon(blockId).subscribe({
                    next: (ack) => {
                        if (ack?.outcome === "DONE" || ack?.outcome === "NOT_FOUND") {
                            this.pendingSuspension = undefined;
                            this.lastInteractionMessages = [{ severity: "info", summary: "The run was abandoned", detail: "The conversation is free." }];
                        } else {
                            this.lastInteractionMessages = [{ severity: "warn", summary: "The run was not abandoned", detail: ack?.reason ?? "" }];
                        }
                    },
                    error: (error) => {
                        console.error("Cannot abandon the waiting run " + blockId, error);
                        this.lastInteractionMessages = [{ severity: "error", summary: "The run was not abandoned", detail: String(error?.message ?? error) }];
                    }
                });
            }
        };
        const translateSubscription = this.geboAiTranslationService.translateConfirmation(moduleId, entityId, confirmation).subscribe({
            next: (trconfirmation) => {
                this.confirmService.confirm(trconfirmation ? trconfirmation : confirmation);
                try {
                    translateSubscription.unsubscribe();
                } catch (e) {
                    // already closed
                }
            }
        });
    }

    /**
     * Initializes the component by setting up form value change subscriptions
     */
    ngOnInit(): void {
        this.formGroup.controls["additionalContents"].setValue(this.additionalContents ?? []);
        this.formGroup.controls["forcedRequestDocuments"].valueChanges.subscribe((selectedDocuments: string[]) => {
            this.docSelectedMap.clear();
            if (selectedDocuments) {
                selectedDocuments.forEach(x => {
                    this.docSelectedMap.set(x, true);
                });
            }
            // Keep the unified "documents to chat with" display in sync with the picker.
            this.refreshInternalChatDocs(selectedDocuments);
        });
    }

    /**
     * Gets document references from an interaction
     * 
     * @param interaction Chat interaction to extract documents from
     * @returns Array of document references
     */
    getDocs(interaction: GeboChatInteraction): GResponseDocumentRef[] {
        return interaction?.response?.documentsRef ? interaction.response.documentsRef : [];
    }

    /**
     * Toggles the document list expansion for a specific interaction
     * @param interactionId The ID of the interaction request
     */
    public toggleInteractionDocs(interactionId?: string): void {
        if (!interactionId) return;
        const current = this.expandedInteractionsDocs.get(interactionId) || false;
        this.expandedInteractionsDocs.set(interactionId, !current);
    }

    /**
     * Checks if the document list for a specific interaction is expanded
     * @param interactionId The ID of the interaction request
     * @returns True if expanded, false otherwise
     */
    public isInteractionDocsExpanded(interactionId?: string): boolean {
        if (!interactionId) return false;
        return this.expandedInteractionsDocs.get(interactionId) || false;
    }

    /**
     * Opens or closes the list of the functions called while answering an interaction
     * @param interactionId The ID of the interaction request
     */
    public toggleCalledFunctionsList(interactionId: string | undefined): void {
        if (!interactionId) return;
        if (this.expandedCalledFunctionLists.has(interactionId)) {
            this.expandedCalledFunctionLists.delete(interactionId);
        } else {
            this.expandedCalledFunctionLists.add(interactionId);
        }
    }

    /**
     * Checks if the list of the functions called while answering an interaction is open
     * @param interactionId The ID of the interaction request
     */
    public isCalledFunctionsListExpanded(interactionId: string | undefined): boolean {
        return !!interactionId && this.expandedCalledFunctionLists.has(interactionId);
    }

    /**
     * Shows or hides the parameters of a function called while answering an interaction
     * @param interactionId The ID of the interaction request
     * @param index The position of the called function in the response
     */
    public toggleCalledFunctionParams(interactionId: string | undefined, index: number): void {
        if (!interactionId) return;
        const key = interactionId + "#" + index;
        if (this.expandedCalledFunctions.has(key)) {
            this.expandedCalledFunctions.delete(key);
        } else {
            this.expandedCalledFunctions.add(key);
        }
    }

    /**
     * Checks if the parameters of a called function are shown
     * @param interactionId The ID of the interaction request
     * @param index The position of the called function in the response
     */
    public isCalledFunctionParamsExpanded(interactionId: string | undefined, index: number): boolean {
        return !!interactionId && this.expandedCalledFunctions.has(interactionId + "#" + index);
    }

    /**
     * The parameters a function was called with, attribute by attribute: the call input
     * is the JSON object the model wrote; anything else is shown as it is.
     */
    public calledFunctionParams(calledFunction: CalledFunction): { name: string, value: string }[] {
        const cached = this.calledFunctionParamsCache.get(calledFunction);
        if (cached) return cached;
        const params: { name: string, value: string }[] = [];
        for (const raw of calledFunction?.paramsDescription || []) {
            let parsed: any = undefined;
            try {
                parsed = JSON.parse(raw);
            } catch {
                parsed = undefined;
            }
            if (parsed && typeof parsed === "object" && !Array.isArray(parsed)) {
                for (const [name, value] of Object.entries(parsed)) {
                    params.push({ name: name, value: this.calledFunctionParamText(value) });
                }
            } else {
                params.push({ name: "", value: raw });
            }
        }
        this.calledFunctionParamsCache.set(calledFunction, params);
        return params;
    }

    private calledFunctionParamText(value: any): string {
        if (value === null || value === undefined) return "";
        if (typeof value === "string") return value;
        if (Array.isArray(value) && value.every(item => item === null || typeof item !== "object")) {
            return value.join(", ");
        }
        if (typeof value === "object") return JSON.stringify(value, null, 2);
        return String(value);
    }

    /**
     * Opens the dialog to change chat description
     */
    doChangeDescription(): void {
        this.changeDescriptionDialogOpened = true;
    }

    /**
     * Saves the changed chat description
     */
    doSaveChangedDescription() {
        this.loadingChatHistory = true;
        this.geboUserChatsControllerService.changeChatDescription(this.chatInfoFormGroup.value).subscribe({
            next: (value) => {
                if (this.chatInfo) {
                    this.chatInfo.description = value.description;

                } else {
                    this.chatInfo = value;
                }
                this.chatsList.changed("chat renamed");
            },
            complete: () => {
                this.loadingChatHistory = false;
                this.changeDescriptionDialogOpened = false;
            }
        });
    }

    /**
     * Handles chat deletion with confirmation
     */
    doDeleteChat(): void {
        const actualChat = this.chatInfoFormGroup.value;
        this.loadingChatHistory = true;
        const confirmation: ExtendedConfirmation = {
            id: "DELETE_CHAT_ACTION",
            header: "Delete chat action",
            message: "Are you sure you whant to delete this chat?",
            accept: () => {
                this.geboUserChatsControllerService.deleteChat(actualChat.code).subscribe({
                    next: (value) => {
                        this.deleteChatAction.emit(actualChat);
                        this.chatsList.changed("chat deleted");
                    },
                    complete: () => {
                        this.loadingChatHistory = false
                    }
                })
            }

        };
        const translateSubscription = this.geboAiTranslationService.translateConfirmation(moduleId, entityId, confirmation).subscribe({
            next: (trconfirmation) => {

                this.confirmService.confirm(trconfirmation ? trconfirmation : confirmation);
                try {
                    translateSubscription.unsubscribe();
                } catch (e) {

                }

            }
        })

    }

    /**
     * Performs a chat request using REST API
     * 
     * @param r Chat request to send
     * @param doSpeach Flag to trigger speech playback of response
     */
    private callRestChat(r: GeboChatRequest, doSpeach: boolean): void {
        const suggestChatDescription: boolean = !this.interactions || this.interactions.length === 0;

        const interaction: GeboChatInteraction = {

            request: r
        };
        this.interactions.push(interaction);
        let responseObservable: Observable<GeboChatTemplatedResponse> | null = null;
        if (this.ragsystem === true) {

            responseObservable = this.ragChatService.ragChat(r);

        } else {

            responseObservable = this.chatService.chat(r);


        }

        if (responseObservable) {
            this.loadingChatResponse = true;
            responseObservable.subscribe(
                {
                    next: (response) => {
                        interaction.response = response;

                        if (r.userChatContextCode !== response.userChatContextCode) {
                            if (!this.chatInfo) {
                                this.chatInfo = {
                                    code: response.userChatContextCode,
                                    chatProfileCode: r.chatProfileCode,
                                    ragChat: this.ragsystem
                                };
                            } else {
                                this.chatInfo.code = response.userChatContextCode;
                            }
                            r.userChatContextCode = response.userChatContextCode;
                            this.userChatContextCode = response.userChatContextCode;

                            const newContext: GUserChatInfo = { ...this.chatInfo };
                            newContext.code = response.userChatContextCode;
                            newContext.chatProfileCode = r.chatProfileCode;
                            newContext.ragChat = this.ragsystem;
                            this.addedChatAction.emit(newContext);
                        }
                        if (suggestChatDescription === true) {
                            if (response.userChatContextCode) {
                                const newChatInfoObservable: Observable<GUserChatInfo> = this.userChatControllerService.suggestChatDescription(response.userChatContextCode);
                                newChatInfoObservable.subscribe({
                                    next: (value: GUserChatInfo) => {
                                        if (this.chatInfo && value?.description) {
                                            this.chatInfo.description = value?.description;
                                        }
                                        this.updatedChatAction.emit(value);
                                        this.chatsList.changed("chat title");
                                    },
                                    error: () => {

                                    }
                                });
                            }
                        }
                        this.lastInteractionMessages = response?.backendMessages ? response.backendMessages as ToastMessageOptions[] : [];
                        this.chatsList.changed("answer saved");

                        // the query is not reset here: sendMessage cleared it, and what the user
                        // typed while waiting is the next message
                        const dataUpdate: any = {
                            chatProfileCode: r.chatProfileCode,
                            chatModelCode: r.chatModelCode,
                            userChatContextCode: response.userChatContextCode
                        };
                        this.formGroup.patchValue(dataUpdate);
                        this.stopFollowingAnswer();
                        this.loadingChatResponse = false;
                        if (doSpeach === true) {
                            this.speechPlay(response.queryResponse);
                        }
                        this.notifyChatResponse(response as GeboChatResponse);
                    },
                    error: (error) => {
                        this.stopFollowingAnswer();
                        this.loadingChatResponse = false;
                    },
                    complete: () => {

                    }
                }
            );
        }
        // this.scrollDown();
    }

    /**
     * A piece of a tool call's arguments, or the call complete: the pieces of a call are added
     * to it, the complete call replaces them; a call is told apart by its id, else by its place
     * in the model's message.
     */
    private onToolCallProgress(interaction: GeboChatInteraction, progress: any): void {
        if (!progress) {
            return;
        }
        const calls = [...(interaction.streamingToolCalls ?? [])];
        const key: string = progress.id ?? ("#" + (progress.index ?? calls.length));
        let call = [...calls].reverse().find(c => c.key === key && !c.complete);
        if (!call) {
            call = { key: key, name: progress.name, arguments: "", complete: false };
            calls.push(call);
        }
        if (progress.name) {
            call.name = progress.name;
        }
        if (progress.complete) {
            call.arguments = progress.arguments ?? call.arguments;
            call.complete = true;
        } else {
            call.arguments += progress.arguments ?? "";
        }
        interaction.streamingToolCalls = calls;
    }

    /**
     * Performs a chat request using reactive/streaming API
     * 
     * @param r Chat request to send
     * @param doSpeach Flag to trigger speech playback of response
     */    private handleGeboChatResponse(
        interaction: GeboChatInteraction,
        response: GeboChatResponse,
        r: GeboChatRequest,
        suggestChatDescription: boolean,
        doSpeach: boolean,
        lastMessage?: boolean
    ): void {
        const oldQueryResponse = interaction.response?.queryResponse;
        if (lastMessage !== true) {
            // the closing envelope of the pipeline carries the answer already counted: not an answer of its own
            interaction.receivedResponses = (interaction.receivedResponses ?? 0) + 1;
        }
        interaction.response = response;
        // a response without text keeps what was streamed until now; when it is the closing one the
        // answer stopped there, and the reason it gives is shown under the text
        const keepsStreamedText = !!(response && oldQueryResponse && !response.queryResponse);
        interaction.interrupted = keepsStreamedText && lastMessage === true;
        if (keepsStreamedText) {
            response.queryResponse = oldQueryResponse;
        }

        if (interaction.response) {
            if (r.userChatContextCode !== response.userChatContextCode) {
                if (!this.chatInfo) {
                    this.chatInfo = {
                        code: response.userChatContextCode,
                        chatProfileCode: r.chatProfileCode,
                        ragChat: this.ragsystem
                    };
                } else {
                    this.chatInfo.code = response.userChatContextCode;
                }
                r.userChatContextCode = response.userChatContextCode;
                this.userChatContextCode = response.userChatContextCode;

                const newContext: GUserChatInfo = { ...this.chatInfo };
                newContext.code = response.userChatContextCode;
                newContext.chatProfileCode = r.chatProfileCode;
                newContext.ragChat = this.ragsystem;
                this.addedChatAction.emit(newContext);
            }
            if (lastMessage === true) {
                this.currentPipelineRouterDecisionCode = undefined;
                interaction.pipelineRouterDecisionCode = undefined;
                if (suggestChatDescription === true) {
                    if (response.userChatContextCode) {
                        const newChatInfoObservable: Observable<GUserChatInfo> = this.userChatControllerService.suggestChatDescription(response.userChatContextCode);
                        newChatInfoObservable.subscribe({
                            next: (value: GUserChatInfo) => {
                                if (this.chatInfo && value?.description) {
                                    this.chatInfo.description = value?.description;
                                }
                                this.updatedChatAction.emit(value);
                                this.chatsList.changed("chat title");
                            },
                            error: () => {

                            }
                        });
                    }
                }
                this.lastInteractionMessages = response?.backendMessages ? response.backendMessages as ToastMessageOptions[] : [];
                this.chatsList.changed("answer saved");
                // On stream end, always surface the additionalContent produced by the backend
                // (e.g. the office assistant's document part) to the host: the actual array
                // when present, or an empty array when nothing was produced, so the host can
                // react to both cases (show/hide a suggestion).
                this.outputAdditionalContents.emit(response.additionalContents ?? []);
                // the query is not reset here: sendMessage cleared it, and what the user
                // typed while the answer streamed is the next message
                const dataUpdate: any = {
                    chatProfileCode: r.chatProfileCode,
                    chatModelCode: r.chatModelCode,
                    userChatContextCode: response.userChatContextCode,
                    chatPipelineProcessId: null,
                    forcedRequestDocuments: []
                };
                this.formGroup.patchValue(dataUpdate);
                // The chat-with selection is per-request: reset the external refs too,
                // mirroring the forcedRequestDocuments reset above.
                this.selectedExternalRefs = [];
                if (doSpeach === true && lastMessage === true && response.queryResponse) {
                    this.speechPlay(response.queryResponse);
                }
                // the answer kept the text of the previous messages when the closing one has none
                this.notifyChatResponse(response);
            }
        }
    }

    private callReactiveChat(r: GeboChatRequest, doSpeach: boolean, respawn: boolean = false, live: boolean = false): void {
        this.loadingChatResponse = true;
        this.liveVoice?.stop();
        const read = live && this.capabilities?.supportsSpeech === true && !this.voiceFailed;
        const liveVoice = read ? new SpokenAnswer(text => this.textToSpeechService.speechText({ text }), this.speechPlayer, () => {
            this.voiceFailed = true;
            this.messageService.addMessage(moduleId, entityId, answer_not_read);
        }) : undefined;
        this.liveVoice = liveVoice;
        this.currentPipelineRouterDecisionCode = (this.ragsystem === true ? "WAITING" : undefined);
        const suggestChatDescription: boolean = !this.interactions || this.interactions.length === 0;
        const interaction: GeboChatInteraction = {
            loading: true,
            request: r,
            response: {
                queryResponse: ""
            },
            pipelineRouterDecisionCode: this.currentPipelineRouterDecisionCode
        };
        this.interactions.push(interaction);
        // the streamed text waiting to be added to the answer (see streamedTextBatchMillis)
        let pendingText: string = "";
        let flushTimer: ReturnType<typeof setTimeout> | undefined = undefined;
        const flushText = () => {
            if (flushTimer !== undefined) {
                clearTimeout(flushTimer);
                flushTimer = undefined;
            }
            if (!pendingText) return;
            if (interaction.response) {
                interaction.response.queryResponse = (interaction.response.queryResponse || "") + pendingText;
                liveVoice?.update(interaction.response.queryResponse);
            }
            pendingText = "";
        };
        const answerEnded = () => liveVoice?.update(interaction.response?.queryResponse || "", true);
        const appendText = (text: string) => {
            pendingText += text;
            if (flushTimer === undefined) {
                flushTimer = setTimeout(flushText, streamedTextBatchMillis);
            }
        };
        const messageCallback = (msg: IGeboChatMessage | string) => {
            if (!msg) return;
            this.loadingChatResponse = false;
            this.chatStreamingUpdatedTime = new Date().getTime();
            try {
                let recvd: IGeboChatMessage;
                if (typeof msg === "string") {
                    try {
                        const parsed = JSON.parse(msg);
                        if (parsed && (parsed.content !== undefined || parsed.contentObjectType !== undefined)) {
                            recvd = parsed as IGeboChatMessage;
                        } else {
                            recvd = {
                                content: msg,
                                contentObjectType: "String",
                                lastMessage: false
                            };
                        }
                    } catch (e) {
                        recvd = {
                            content: msg,
                            contentObjectType: "String",
                            lastMessage: false
                        };
                    }
                } else {
                    recvd = msg as IGeboChatMessage;
                }

                this.chatInputShell?.onStreamMessage(recvd);
                this.streamEventsDisplay?.onMessage(recvd);
                if (recvd && recvd.contentObjectType) {
                    switch (recvd.contentObjectType) {
                        case "GUserMessage": {
                            const message = recvd.content as ToastMessageOptions;
                            this.lastInteractionMessages = [message];

                        } break;
                        case "GUserInterfaceNavigation": {
                            const route = recvd.content?.route;
                            if (typeof route === "string" && route.trim()) {
                                console.debug("[chat] the answer asks to show the page " + route);
                                this.userInterfaceNavigationAction.emit(route.trim());
                            }
                        } break;
                        case "PipelineRoutingInfos": {
                            const pipelineRouterDecisionCode: string = recvd.content?.pipelineRouterDecisionCode;
                            interaction.pipelineRouterDecisionCode = pipelineRouterDecisionCode;
                            this.currentPipelineRouterDecisionCode = pipelineRouterDecisionCode;
                            if (recvd.content?.chatModel) {
                                interaction.streamingModelName = recvd.content?.chatModel;
                            }
                            console.log("current chat pipeline type: " + pipelineRouterDecisionCode);
                        } break;
                        case "String": {
                            if (interaction.response) {
                                if (!interaction.response.queryResponse) {
                                    interaction.response.queryResponse = "";
                                }

                                let isJson = false;
                                if (typeof recvd.content === "string" && recvd.content.trim().startsWith("{")) {
                                    try {
                                        const parsed = JSON.parse(recvd.content);
                                        if (parsed && (parsed.queryResponse !== undefined || parsed.userChatContextCode !== undefined || parsed.usedChatModelCode !== undefined)) {
                                            flushText();
                                            this.handleGeboChatResponse(interaction, parsed, r, suggestChatDescription, doSpeach, recvd.lastMessage);
                                            isJson = true;
                                        }
                                    } catch (e) {
                                        // Ignore, treat as plain string
                                    }
                                }

                                if (!isJson) {
                                    appendText(recvd.content);
                                }
                            }
                        } break;
                        case "GeboChatResponse": {
                            flushText();
                            this.handleGeboChatResponse(interaction, recvd.content, r, suggestChatDescription, doSpeach, recvd.lastMessage);
                        } break;
                        case "GAnswerCycleEvent": {
                            // an agent working in cycles starts a new one: the answer of the previous
                            // cycle (given whole just before, as a GeboChatResponse) is written again,
                            // improved, in its place; the shown text makes room for the new one
                            flushText();
                            if (interaction.response) {
                                interaction.response.queryResponse = "";
                            }
                            liveVoice?.restart();
                            console.log("answer cycle " + recvd.content?.cycle + " of at most " + recvd.content?.maxCycles + " starts");
                        } break;
                        case "GToolCallProgress": {
                            this.onToolCallProgress(interaction, recvd.content);
                        } break;
                        case "GThinkingEvent": {
                            if (recvd.content?.completed) {
                                // the reasoning ended: the answer takes its place
                                interaction.streamingThinking = undefined;
                            } else if (recvd.content?.text) {
                                interaction.streamingThinking = (interaction.streamingThinking ?? "") + recvd.content.text;
                            }
                        } break;
                    }
                }
                if (recvd.lastMessage === true) {
                    // the network suspended, waiting for the user: the question is asked here
                    const suspended: NetworkOfAgentsSuspendedState | undefined = (recvd.content as any)?.networkOfAgentsSuspendedState;
                    this.pendingSuspension = suspended?.networkOfAgentsBlockId ? suspended : undefined;
                    if (interaction.response) {
                        interaction.response.networkOfAgentsSuspendedState = this.pendingSuspension;
                    }
                    interaction.streamingThinking = undefined;
                    interaction.streamingToolCalls = undefined;
                    flushText();
                    answerEnded();
                    interaction.loading = false;
                    this.chatStreaming = false;
                    this.stopFollowingAnswer();
                }
            } catch (e) {
                console.error("Exception :", e);
            }
        };
        const errorCallBack = (error: any) => {
            flushText();
            answerEnded();
            this.chatStreaming = false;
            this.stopFollowingAnswer();
            this.chatStreamingErrorOccurred = true;
            this.endVoiceConversation();
            console.error("Exception in receiving data", error);
            if (error?.status === 409 && error?.body?.networkOfAgentsBlockId) {
                // the conversation waits for the answer to a suspended network of agents
                this.pendingSuspension = error.body as NetworkOfAgentsSuspendedState;
                this.lastInteractionMessages = [{ severity: "warn", summary: "The agents are waiting for your answer", detail: "Answer the question before going on" }];
            }

            this.chatInputShell?.onStreamError(error);
            // a run that failed may still have written files
            this.loadConversationWrittenFiles(this.userChatContextCode);

        }
        this.chatStreaming = true;
        this.chatStreamingErrorOccurred = false;

        const onCompleteCallback = () => {
            flushText();
            answerEnded();
            this.chatStreaming = false;
            this.stopFollowingAnswer();
            this.loadingChatResponse = false;
            if (interaction) {
                interaction.loading = false;
            }
            this.loadConversationWrittenFiles(this.userChatContextCode);
        };

        if (this.ragsystem === true) {
            const agenticChatRequest: AgenticChatRequestBody = {
                request: r,
                environment: undefined
            }
            if (this.currentPipelineRoutingOption) {
                agenticChatRequest.request.chatPipelineProcessId = this.currentPipelineRoutingOption.chatPipelineProcessId;
                agenticChatRequest.environment = this.currentPipelineRoutingOption.pipelineParams;
            }
            if (respawn === true) {
                this.reactiveChatService.streamRespawnAgenticChat(agenticChatRequest, this.pipelineId, messageCallback, errorCallBack, onCompleteCallback);
            } else {
                this.reactiveChatService.streamAgenticChat(agenticChatRequest, this.pipelineId, messageCallback, errorCallBack, onCompleteCallback);
            }
        } else {
            this.reactiveChatService.streamChat(r, messageCallback, errorCallBack, onCompleteCallback);
        }



    }
    onSumbit(): void {
        if (this.formGroup.valid && !this.chatStreaming) {
            const spoken = this.spokenMessageWaiting;
            this.spokenMessageWaiting = undefined;
            this.sendMessage(spoken);
        }
    }

    stopReactiveChat(userChatContextCode?: string) {
        this.liveVoice?.stop();
        const codeToStop = userChatContextCode || this.userChatContextCode;
        if (codeToStop) {
            this.geboChatPipelineService.stopChatPipeline(codeToStop).subscribe({
                next: () => {
                    console.log("Reactive chat stopped");
                },
                error: (err) => {
                    console.error("Error stopping reactive chat", err);
                }
            });
        }
    }
    /**
     * Sends a message to the chat system
     * 
     * @param voice How the message was spoken, its answer being then spoken too; undefined for a written one
     */
    sendMessage(voice: VoiceMode | undefined = this.voiceConversation ? "live" : undefined) {
        this.voiceMode = voice;
        // sent before its end: what is still being written down is no longer waited for
        this.spokenQuestion = undefined;
        if (this.pendingSuspension && this.isMandatorySuspension(this.pendingSuspension)) {
            this.voiceMode = undefined;
            this.lastInteractionMessages = [{ severity: "warn", summary: "The agents are waiting for your answer", detail: "Answer the question above before going on" }];
            return;
        }
        const qry: GeboChatRequest = this.formGroup.value;
        const uuid: string = uuidv4();
        qry.id = uuid;
        qry.streamResponse = true;
        if (this.firstMessageLanguage) {
            // a suggestion of the opening: taken as written in the language of the interface
            qry.userLanguage = this.firstMessageLanguage;
        }
        // this.loadingSearchResult = true;
        this.formGroup.controls["query"].setValue(null);
        this.formGroup.controls["userUploadedContents"].setValue([]);
        // Resolve the picker's internal document codes into rich refs on the backend
        // and merge the externally-selected search-result refs, so the request carries
        // a uniform forcedDocumentsRef. The pickers themselves keep working with codes.
        this.resolveForcedDocumentsRef(qry.forcedRequestDocuments).subscribe({
            next: (refs) => {
                qry.forcedDocumentsRef = refs;
                this.dispatchMessage(qry, voice);
            },
            error: () => {
                // On lookup failure, still send the external refs; the backend falls
                // back to forcedRequestDocuments (codes) for the internal documents.
                qry.forcedDocumentsRef = [...this.selectedExternalRefs];
                this.dispatchMessage(qry, voice);
            }
        });
    }

    /**
     * The language of the interface, named in English, while a suggested first
     * question is being sent: the answer comes in it whatever the detection of the
     * language of a short question would tell.
     */
    private firstMessageLanguage?: string;

    /** A first question the opening of the conversation suggested is sent as the person's own message. */
    onConversationOpeningChoice(choice: ConversationOpeningChoice): void {
        if (this.loading || this.chatStreaming || this.nothingToWrite || !choice?.question) {
            return;
        }
        this.formGroup.controls["query"].setValue(choice.question);
        this.firstMessageLanguage = englishLanguageName(choice.languageCode);
        try {
            this.sendMessage();
        } finally {
            this.firstMessageLanguage = undefined;
        }
    }

    private dispatchMessage(qry: GeboChatRequest, voice?: VoiceMode): void {
        this.startFollowingAnswer();
        this.notifyChatRequest(qry);
        if (this.useRestOnly === true) {
            this.callRestChat(qry, voice !== undefined);
        } else {
            this.callReactiveChat(qry, voice === "walkie-talkie", false, voice === "live");
        }
    }

    /**
     * Builds the request's forcedDocumentsRef: the picker's internal document codes
     * resolved to GResponseDocumentRef via the backend, plus the whole external refs
     * the user selected from retrieved search results.
     */
    private resolveForcedDocumentsRef(codes?: string[]): Observable<GResponseDocumentRef[]> {
        const external = [...this.selectedExternalRefs];
        if (!codes || codes.length === 0) {
            return of(external);
        }
        return this.ragChatService.resolveForcedDocumentsRef(codes).pipe(
            map(internal => [...(internal ?? []), ...external])
        );
    }
    /**
     * Sends a text-to-speech request and plays the audio
     * 
     * @param text Text to convert to speech
     */
    speechPlay(text: string) {
        const sr: SpeechRequest = {
            text: text
        };

        if (this.capabilities?.supportsSpeech === true) {
            this.messageService.addMessage(moduleId, entityId, loading_vocal_answer);


            this.waitingForAudiocontent = true;
            let received = false;
            const readingEnded = () => {
                this.waitingForAudiocontent = false;
                // a refused request ends without an answer and without an error (see AuthInterceptor)
                if (!received) {
                    this.messageService.addMessage(moduleId, entityId, answer_not_read);
                }
            };
            this.textToSpeechService.speechText(sr).subscribe(
                {
                    next: (value) => {
                        received = true;
                        this.currentAudioTrack = value;
                        this.messageService.addMessage(moduleId, entityId, loading_vocal_answer_received);

                    },
                    error: readingEnded,
                    complete: readingEnded
                }
            );


        }
    }
    onNewSessionCreatedOnUpload(info: GUserChatInfo) {
        this.chatInfo = info;
        this.formGroup.controls["chatProfileCode"].setValue(info.chatProfileCode);
        this.formGroup.controls["userChatContextCode"].setValue(info.code);
        this.formGroup.controls["chatModelCode"].setValue(info.chatModelCode);
        this.chatInfoFormGroup.patchValue(info);
        this.addedChatAction.emit(info);
    }
    onExternalModuleRequest(request: GeboChatRequest) {
        if (!this.interactions) {
            this.interactions = [];
        }
        this.interactions.push({
            request: request,
            loading: false,
        });
        this.notifyChatRequest(request);
    }
    onExternalModuleResponse(response: GeboChatResponse) {
        const interaction = this.interactions[this.interactions.length - 1];
        if (!interaction.response) {
            interaction.response = response;
        }
        this.notifyChatResponse(response);
    }

    /**
     * Handles speech-to-text conversion events
     * 
     * @param event Event containing the audio data to transcribe
     */
    onSpeechEvent(event: { data?: Blob; url: string; mode: VoiceMode; last?: boolean }) {
        if (this.capabilities?.supportsTranscript !== true) return;
        const question: SpokenQuestion = this.spokenQuestion ??= { phrases: [], words: "" };
        this.voiceMode = event.mode;
        if (event.last !== false) {
            question.ended = event.mode;
            this.waitingForTranscript = true;
            if (event.data) {
                this.messageService.addMessage(moduleId, entityId, your_speech_is_uploading);
            }
        }
        if (event.data) {
            this.writeDown(event.data, question);
        } else {
            this.onTranscript(question);
        }
    }

    /** Has a phrase of a spoken question written down. */
    private writeDown(data: Blob, question: SpokenQuestion): void {
        const url: string = this.basePath + "/api/users/GeboTranscriptController/transcriptText";
        const phrase: { text?: string } = {};
        question.phrases.push(phrase);
        const transcriptionEnded = () => {
            // a refused request ends without an answer and without an error (see AuthInterceptor)
            if (phrase.text === undefined && this.spokenQuestion === question) {
                // the words of the other phrases stay in the input
                this.spokenQuestion = undefined;
                this.waitingForTranscript = false;
                this.voiceMode = undefined;
                this.endVoiceConversation();
                this.messageService.addMessage(moduleId, entityId, speech_not_written);
            }
        };
        // in the format the transcription model needs, when it takes not every one
        const recording: Promise<Blob> = this.capabilities?.recordingMimeType === "audio/wav"
            ? recordingToWav(data) : Promise.resolve(data);
        recording.then(data => data.arrayBuffer()).then((value: ArrayBuffer) => {
            this.httpClient.post(url, value, {
                responseType: 'json',
                withCredentials: true
            }).subscribe({
                next: (value: TranscriptResponse) => {
                    phrase.text = value?.text?.trim() ?? "";
                    this.onTranscript(question);
                },
                error: transcriptionEnded,
                complete: transcriptionEnded
            });
        }).catch((reason) => {
            console.error(reason);
            transcriptionEnded();
        });
    }

    /**
     * The words of a spoken question go after what the input holds already, in the order they were
     * said; once it ended and they are all there, it is sent as soon as no answer is streaming.
     */
    private onTranscript(question: SpokenQuestion): void {
        if (this.spokenQuestion !== question) return;
        const query = this.formGroup.controls["query"];
        while (question.phrases[0]?.text !== undefined) {
            const text = question.phrases.shift()?.text;
            if (text) {
                const written: string = query.value?.trim();
                query.setValue(written ? written + " " + text : text);
                question.words = question.words ? question.words + " " + text : text;
            }
        }
        if (!question.ended || question.phrases.length) return;
        this.spokenQuestion = undefined;
        this.waitingForTranscript = false;
        if (!question.words) {
            this.voiceMode = undefined;
            this.messageService.addMessage(moduleId, entityId, no_speech_recognized);
            if (++this.wordless > 1) {
                // noises, not questions
                this.endVoiceConversation();
            }
            return;
        }
        this.wordless = 0;
        if (this.chatStreaming) {
            this.spokenMessageWaiting = question.ended;
            this.chatInputShell?.onSendClick();
            return;
        }
        this.sendMessage(question.ended);
    }

    /** The person ends the live conversation: the question being spoken is not sent, its words leave the input. */
    protected dropVoiceConversation(): void {
        const words = this.spokenQuestion?.words;
        const query = this.formGroup.controls["query"];
        if (words && query.value?.endsWith(words)) {
            query.setValue(query.value.slice(0, -words.length).trim() || null);
        }
        if (this.spokenQuestion) {
            this.spokenQuestion = undefined;
            this.waitingForTranscript = false;
            this.voiceMode = undefined;
        }
        this.endVoiceConversation();
    }

}