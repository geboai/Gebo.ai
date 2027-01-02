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
 * This component provides audio recording and playback functionality.
 * It allows users to record audio through their device's microphone and play back 
 * previously recorded or provided audio. The component implements lifecycle hooks
 * to handle initialization, changes to inputs, and cleanup.
 */
import { Component, ElementRef, EventEmitter, inject, Input, NgZone, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ChangeDetectionStrategy } from "@angular/core";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { measureLoudness, SpeechEnd, SpeechPause } from "./speech-pause";

/** Why recording is currently unavailable, so callers can show a specific message instead of a generic error. */
export type GeboAudioErrorReason = 'permission-denied' | 'no-device' | 'device-busy' | 'insecure-context' | 'unsupported' | 'unknown';

/**
 * How a question is spoken: one at a time, sent with stop, its answer read aloud once complete;
 * or in a conversation, each question sent when the person pauses, its answer read aloud while it
 * is written, then the next question listened to.
 */
export type VoiceMode = 'walkie-talkie' | 'live';

/** What a voice mode misses to be usable here. */
export type VoiceUnavailableReason = 'insecure-context' | 'no-transcript-model';

/** Why the answers of a live conversation are written only, when they are. */
export type VoiceWrittenOnlyReason = 'no-speech-model' | 'speech-model-failed';

@Component({
    selector: "gebo-ai-audio-component",
    templateUrl: "audio-control.component.html",
    standalone: false,
     changeDetection: ChangeDetectionStrategy.Eager,
     providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIAudioControlModule", multi: false },
        { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIAudioControlComponent")}
    ]
})
export class GeboAIAudioControlComponent implements OnInit, OnChanges, OnDestroy {

    /** Indicates whether audio recording is in progress */
    public recording: boolean = false;
    /** The voice mode of the recording in progress */
    public recordingMode?: VoiceMode;
    /** Indicates if there was an error during recording */
    public errorState: boolean = false;
    /** Why errorState is set - lets callers show a specific message instead of a generic one */
    public errorReason?: GeboAudioErrorReason;
    /** MediaRecorder instance used to capture audio */
    private mediaRecorder?: MediaRecorder;
    /** The recorder answers outside of it: what follows a recording would not refresh the page */
    private readonly zone = inject(NgZone);
    /** Microphone stream backing mediaRecorder - kept so its tracks can be stopped explicitly, otherwise the mic stays active (OS/browser indicator stays lit) after recording ends */
    private mediaStream?: MediaStream;
    /** Array to store audio data chunks during recording */
    private audioChunks: BlobPart[] = [];
    /** Indicates if audio is currently playing */
    public playMode: boolean = false;
    /** Indicates if audio playback is paused */
    public playPaused: boolean = false;
    /** Input to disable the audio control component */
    @Input() public disabled: boolean = false;
    @Input() public viewLabels:boolean=true;
    /** Input for audio blob to be played */
    @Input() public playAudioTrack?: Blob;
    /** Event emitter that fires when audio recording is completed */
    @Output() public onAudioTrack: EventEmitter<Blob> = new EventEmitter();
    /** Why the walkie-talkie mode cannot be used, when it cannot */
    @Input() public recordUnavailable?: VoiceUnavailableReason;
    /** Why the live mode cannot be used, when it cannot */
    @Input() public liveUnavailable?: VoiceUnavailableReason;
    /** Why the live mode answers in writing only, when it does */
    @Input() public liveWrittenOnly?: VoiceWrittenOnlyReason;
    /** A live conversation is going on, until conversationEnded */
    @Input() public conversation: boolean = false;
    /** The conversation going on is ready for the next question */
    @Input() public listening: boolean = false;
    /** The live conversation ended: by the person, because nothing was said, or because the microphone is not available */
    @Output() public conversationEnded: EventEmitter<void> = new EventEmitter();
    /** The question being recorded is sent when the person pauses */
    public endsAtPause: boolean = false;
    private stopMeasuring?: () => void;
    /** The pauses of the recording, where they can be heard */
    private pause?: SpeechPause;
    /** The last phrase that ended was given: they are given in their order */
    private phraseGiven: Promise<void> = Promise.resolve();
    /** Tells the recording going on from the ones thrown away */
    private turn: number = 0;
    private readonly element: ElementRef<HTMLElement> = inject(ElementRef);
    /** The chat that is listening: another one starting to listen takes its place */
    private static inUse?: GeboAIAudioControlComponent;
    /** The voice mode of the question being answered */
    @Input() public modeInUse?: VoiceMode;
    /** An answer is being read aloud live: it can be silenced */
    @Input() public liveAnswering: boolean = false;
    /** A phrase of a question spoken in the live mode, which goes on */
    @Output() public onLivePhrase: EventEmitter<Blob> = new EventEmitter();
    /** As onAudioTrack, for a question spoken in the live mode: what was said after its last phrase, if anything */
    @Output() public onLiveAudioTrack: EventEmitter<Blob | undefined> = new EventEmitter();
    /** The person starts to speak: emitted from their click */
    @Output() public recordingStarted: EventEmitter<VoiceMode> = new EventEmitter();
    /** The person silences the answer being read */
    @Output() public silence: EventEmitter<void> = new EventEmitter();

    /** Ordered by preference - webm/opus (Chrome/Firefox/desktop) then the mp4/aac variants Safari/iOS actually supports */
    private static readonly MIME_CANDIDATES = ['audio/webm;codecs=opus', 'audio/mp4', 'audio/aac', 'audio/mpeg'];

    /** Human-readable message matching errorReason, or undefined when there is no error */
    public get errorMessage(): string | undefined {
        if (!this.errorState || !this.errorReason) {
            return undefined;
        }
        switch (this.errorReason) {
            case 'permission-denied': return 'Microphone access was denied. Check your browser/site permissions and try again.';
            case 'no-device': return 'No microphone was found on this device.';
            case 'device-busy': return 'The microphone is already in use by another application.';
            case 'insecure-context': return 'Audio recording requires a secure (HTTPS) connection.';
            case 'unsupported': return 'Audio recording is not supported on this browser.';
            default: return 'Unable to access the microphone.';
        }
    }

    /**
     * Lifecycle hook that is called after data-bound properties are initialized
     */
    ngOnInit(): void {

    }

    /**
     * Lifecycle hook that is called when any data-bound property changes
     * Starts audio playback when playAudioTrack input changes
     */
    ngOnChanges(changes: SimpleChanges): void {
        if (this.playAudioTrack && changes["playAudioTrack"]) {
            this.play();
        }
        if (changes["listening"] && this.listening) {
            this.listenAgain();
        } else if ((changes["listening"] || changes["conversation"]) && this.recording && this.recordingMode === 'live') {
            if (!this.conversation || changes["listening"]) {
                // the conversation ended, or a question was written while listening: the microphone waits for its answer
                this.discardRecording();
            }
        }
    }

    /** Listens to the next question of the conversation, after the change that made the chat ready for it. */
    private listenAgain(): void {
        setTimeout(() => {
            if (!this.conversation || !this.listening || this.recording || this.playMode || this.disabled) return;
            if (this.hidden) {
                this.endConversation();
            } else {
                this.startRecording('live');
            }
        });
    }

    /** Ends the live conversation: what is being recorded is not sent. */
    endConversation(): void {
        this.discardRecording();
        this.conversationEnded.emit();
    }

    private discardRecording(): void {
        if (!this.recording) return;
        this.turn++;
        this.abortRecording();
        this.recording = false;
    }

    /** The chat is not shown any more: its window was closed or reduced to an icon. */
    private get hidden(): boolean {
        return this.element.nativeElement.getClientRects().length === 0;
    }

    /** In a live conversation the question ends when the person pauses; where the loudness cannot be measured, with stop. */
    private async waitForPause(microphone: MediaStream): Promise<void> {
        const pause = new SpeechPause();
        try {
            const stop = await this.zone.runOutsideAngular(() => measureLoudness(microphone, level => {
                const end: SpeechEnd | undefined = this.hidden ? "nothing-said" : pause.heard(performance.now(), level);
                if (end && this.mediaStream === microphone && this.recording) {
                    this.zone.run(() => end === "phrase" ? this.givePhrase(microphone)
                        : end === "said" ? this.stopRecording() : this.endConversation());
                }
            }));
            if (this.mediaStream === microphone) {
                this.stopMeasuring = stop;
                this.pause = pause;
            } else {
                stop();
            }
        } catch (error) {
            this.endsAtPause = false;
            console.warn("The pauses cannot be heard on this browser: the question is sent with stop", error);
        }
    }

    /**
     * Lifecycle hook that is called when the component is destroyed.
     * Releases the MediaRecorder and microphone stream if a recording was left in progress.
     */
    ngOnDestroy(): void {
        this.recording = false;
        if (GeboAIAudioControlComponent.inUse === this) {
            GeboAIAudioControlComponent.inUse = undefined;
        }
        if (this.mediaRecorder && this.mediaRecorder.state !== 'inactive') {
            try { this.mediaRecorder.stop(); } catch (e) { }
        }
        this.mediaRecorder = undefined;
        this.releaseMediaStream();
    }

    /** HTML Audio element for playback control */
    private audio?: HTMLAudioElement;

    /**
     * Starts playing the audio track that was provided as input
     * Creates an audio element and begins playback
     */
    play(): void {
        if (this.playAudioTrack) {
            this.playMode = true;
            const audioUrl = URL.createObjectURL(this.playAudioTrack);
            const audio = new Audio(audioUrl);
            audio.play().then(()=>{

            },()=>{
                // Blocked by the browser's autoplay policy - common on mobile Safari/Chrome
                // since this play() runs from a change-detection callback, not directly
                // inside a user gesture. Fall back to the "paused" state so the existing
                // continuePlay() button (invoked from a real click handler, which autoplay
                // policies allow) can start it instead of leaving a stuck fake-playing UI.
                this.playMode = false;
                this.playPaused = true;
            });
            audio.onended=(ev)=>{
                this.playMode=false;
                this.playPaused=false;
                this.listenAgain();
            }

            this.audio = audio;
        }
    }

    /**
     * Pauses the currently playing audio
     */
    pausePlay(): void {
        if (this.audio) {
            this.audio.pause();
            this.playMode = false;
            this.playPaused = true;
        }
    }

    /**
     * Resumes playback of a paused audio track
     */
    continuePlay(): void {
        if (this.audio) {
            this.audio.play().then(()=>{
                this.playMode=false;
            },()=>{});
            this.playMode = true;
            this.playPaused = false;
        }
    }

    /**
     * Cancels an ongoing recording session and discards any recorded data
     */
    abortRecording() {
        if (this.mediaRecorder) {
            try {
                this.mediaRecorder.stop();
                this.mediaRecorder.onstop = () => this.zone.run(() => {
                    this.audioChunks = [];
                    this.recording = false;
                    this.errorState = false;
                    this.errorReason = undefined;
                    this.releaseMediaStream();
                });
            } catch (e) { }
        }
    }

    /**
     * Begins recording audio from the user's microphone
     * Handles browser permissions and sets up the MediaRecorder
     */
    startRecording(mode: VoiceMode = 'walkie-talkie') {
        if (GeboAIAudioControlComponent.inUse !== this) {
            GeboAIAudioControlComponent.inUse?.endConversation();
            GeboAIAudioControlComponent.inUse = this;
        }
        this.recordingMode = mode;
        this.endsAtPause = mode === 'live';
        this.recordingStarted.emit(mode);
        this.recording = true;
        this.errorState = false;
        this.errorReason = undefined;

        if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
            // navigator.mediaDevices is undefined on insecure contexts (getUserMedia is only
            // exposed over HTTPS/localhost) as well as on browsers too old to implement it -
            // calling .getUserMedia straight on undefined would throw synchronously, before
            // any promise/catch exists to route it into errorState.
            this.setError(typeof window !== 'undefined' && window.isSecureContext === false ? 'insecure-context' : 'unsupported');
            return;
        }
        if (typeof MediaRecorder === 'undefined') {
            this.setError('unsupported');
            return;
        }

        navigator.mediaDevices.getUserMedia({ audio: true })
            .then(stream => {
                if (!this.recording) {
                    // ended before the microphone was given
                    stream.getTracks().forEach(track => track.stop());
                    return;
                }
                this.mediaStream = stream;

                // Try MIME types in order of preference - webm/opus works on Chrome/Firefox/desktop
                // but Safari/iOS never support it, so an explicit fallback chain is needed rather
                // than relying on whatever MediaRecorder's undocumented per-version default produces.
                const mimeType = GeboAIAudioControlComponent.MIME_CANDIDATES
                    .find(candidate => MediaRecorder.isTypeSupported(candidate));
                if (!mimeType) {
                    console.warn('No preferred audio MIME type is supported on this browser. Using default settings.');
                }

                try {
                    this.record(stream, mimeType);
                } catch (e) {
                    console.error('Unable to create a MediaRecorder on this browser', e);
                    this.setError('unsupported');
                    this.releaseMediaStream();
                    return;
                }

                if (mode === 'live') {
                    void this.waitForPause(stream);
                }
            })
            .catch(error => {
                console.error('Error accessing microphone', error);
                this.setError(GeboAIAudioControlComponent.reasonFromError(error));
            });
    }

    /** Records the microphone from now on. */
    private record(microphone: MediaStream, mimeType?: string): MediaRecorder {
        const recorder = new MediaRecorder(microphone, mimeType ? { mimeType } : undefined);
        const chunks: BlobPart[] = [];
        recorder.ondataavailable = event => {
            if (event.data.size > 0) {
                chunks.push(event.data);
            }
        };
        recorder.start();
        this.mediaRecorder = recorder;
        this.audioChunks = chunks;
        return recorder;
    }

    /** Gives the phrase that ended, as a recording of its own, while the question goes on. */
    private givePhrase(microphone: MediaStream): void {
        const recorder = this.mediaRecorder, chunks = this.audioChunks, turn = this.turn;
        if (!recorder) return;
        const next = this.record(microphone, recorder.mimeType);
        this.phraseGiven = new Promise(given => recorder.onstop = () => this.zone.run(() => {
            if (turn === this.turn) {
                this.onLivePhrase.emit(new Blob(chunks, { type: recorder.mimeType }));
            }
            given();
        }));
        // not before the other one records: the person may be going on
        next.onstart = () => {
            if (recorder.state !== 'inactive') {
                recorder.stop();
            }
        };
    }

    /**
     * Stops the current recording, processes the audio data,
     * and emits the completed audio blob to parent components
     */
    stopRecording() {
        const live = this.recordingMode === 'live';
        const unsent = this.pause?.unsent !== false;
        this.recording = false;
        if (this.mediaRecorder) {
            this.mediaRecorder.stop();

            this.mediaRecorder.onstop = () => this.zone.run(() => {
                const audioBlob = new Blob(this.audioChunks, { type: this.mediaRecorder?.mimeType || 'audio/webm' });
                this.audioChunks = [];
                if (live) {
                    this.phraseGiven.then(() => {
                        this.onLiveAudioTrack.emit(unsent ? audioBlob : undefined);
                        // a question without words leaves the chat ready as it was: no change tells it
                        this.listenAgain();
                    });
                } else {
                    this.onAudioTrack.emit(audioBlob);
                }
                this.errorState = false;
                this.errorReason = undefined;
                this.mediaRecorder = undefined;
                this.releaseMediaStream();
                // Do something with 'audioBlob', e.g. upload or play.

            });
        }
    }

    private setError(reason: GeboAudioErrorReason): void {
        this.errorState = true;
        this.errorReason = reason;
        this.recording = false;
        if (this.recordingMode === 'live') {
            this.conversationEnded.emit();
        }
    }

    private releaseMediaStream(): void {
        this.stopMeasuring?.();
        this.stopMeasuring = undefined;
        this.pause = undefined;
        this.mediaStream?.getTracks().forEach(track => track.stop());
        this.mediaStream = undefined;
    }

    private static reasonFromError(error: any): GeboAudioErrorReason {
        switch (error?.name) {
            case 'NotAllowedError':
            case 'PermissionDeniedError':
            case 'SecurityError':
                return 'permission-denied';
            case 'NotFoundError':
            case 'DevicesNotFoundError':
                return 'no-device';
            case 'NotReadableError':
            case 'TrackStartError':
                return 'device-busy';
            default:
                return 'unknown';
        }
    }
}