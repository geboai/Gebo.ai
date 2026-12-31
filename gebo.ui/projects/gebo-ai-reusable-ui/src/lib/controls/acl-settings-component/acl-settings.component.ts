/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { AclEntriesControllerService, AclEntriesView, AclEntryView, UserInfos, UsersAdminControllerService, UsersGroup } from "@gebo.ai/gebo-ai-rest-api";
import { forkJoin, Subscription } from "rxjs";
import { GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../field-host-component-iface/field-host-component-iface";
import { fieldHostComponentName } from "../field-host-component-iface/field-host-component-iface";

/** A grant of an ACL entry. */
export type GeboAIAclGrant = "READ" | "WRITE" | "EXECUTE";

/** One line of the list: who, and what they are granted. */
export interface GeboAIAclRow {
    kind: "EVERYONE" | "USER" | "GROUP";
    /** The username or the group code; undefined for everyone. */
    name?: string;
    /** What the list shows for the line. */
    label: string;
    READ: boolean;
    WRITE: boolean;
    EXECUTE: boolean;
}

const ALIASES = "aclAliases";
const INHERITED = "aclInherited";

/**
 * The ACL of a record, as a list of who is granted what.
 *
 * The record carries its ACL as alias numbers in the form control `aclAliases`,
 * and whether it is its own or its parent's in `aclInherited`; both controls are
 * added to the form group when it has none. The numbers are translated to the
 * lines shown, and back, by the backend.
 *
 * - A new record under a parent is proposed its parent's ACL, and follows the
 *   parent until the list is changed here.
 * - A new record without a parent is proposed "everyone" with `defaultGrants`.
 * - A list left empty closes the record to everybody but the administrators.
 */
@Component({
    selector: "gebo-ai-acl-settings-component",
    templateUrl: "acl-settings.component.html",
    changeDetection: ChangeDetectionStrategy.Eager,
    standalone: false,
    providers: [{ provide: GEBO_AI_MODULE, useValue: "GeboAIAclSettingsModule", multi: false },
    { provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("GeboAIAclSettingsComponent") }]
})
export class GeboAIAclSettingsComponent implements OnInit, OnChanges, OnDestroy {
    /** The form group of the record being edited. */
    @Input() formGroup?: FormGroup;
    /** The ACL of the parent of the record; leave it unset for a record without a parent. */
    @Input() parentAclAliases?: number[] | null;
    /**
     * The record is under a parent whose ACL is read after the editor opens: nothing is
     * proposed on a new record until `parentAclAliases` arrives. Without it a new record is
     * taken for one without a parent while its parent is still being read, and is proposed
     * "everyone" as a list of its own.
     */
    @Input() underParent: boolean = false;
    /** How the parent is named in the texts, e.g. its description. */
    @Input() parentDescription?: string | null;
    /** What "everyone" is proposed on a new record without a parent. */
    @Input() defaultGrants: GeboAIAclGrant[] = ["READ"];
    /** The grants that can be given on this kind of record. */
    @Input() grants: GeboAIAclGrant[] = ["READ", "WRITE", "EXECUTE"];
    /** Whether the record is being created. */
    @Input() isNew: boolean = false;
    @Input() readonly: boolean = false;
    /**
     * What a list left empty means: true (the usual) closes the record to everybody but the
     * administrators; false leaves it without an ACL, where that has a meaning of its own.
     */
    @Input() emptyMeansNobody: boolean = true;

    public rows: GeboAIAclRow[] = [];
    /** The list is closed to everybody but the administrators. */
    public nobody: boolean = false;
    public inherited: boolean = false;
    public loading: boolean = false;
    public users: UserInfos[] = [];
    public groups: UsersGroup[] = [];
    /** Alias numbers of the record that stand for nothing any more. */
    public unresolvedAliases: number[] = [];
    public newKind: "EVERYONE" | "USER" | "GROUP" = "GROUP";
    public newName?: string;
    public kindOptions: { label: string, value: "EVERYONE" | "USER" | "GROUP" }[] = [
        { label: "Everyone", value: "EVERYONE" }, { label: "Group", value: "GROUP" }, { label: "User", value: "USER" }];
    private subscription?: Subscription;
    /** The aliases the lines shown were read from: a change that is not ours is read again. */
    private shownAliases: string | null = null;

    constructor(private aclEntriesService: AclEntriesControllerService,
        private usersAdminControllerService: UsersAdminControllerService) {
    }

    ngOnInit(): void {
        forkJoin([this.usersAdminControllerService.getAllUsers(), this.usersAdminControllerService.getAllGroups()]).subscribe({
            next: (data) => {
                this.users = data[0] ?? [];
                this.groups = data[1] ?? [];
                this.relabel();
            }
        });
    }

    ngOnChanges(changes: SimpleChanges): void {
        if (this.formGroup && changes["formGroup"]) {
            this.bind();
        } else if (this.formGroup && (changes["parentAclAliases"] || changes["isNew"])) {
            this.propose();
        }
    }

    ngOnDestroy(): void {
        this.subscription?.unsubscribe();
    }

    public get hasParent(): boolean {
        return this.parentAclAliases !== undefined && this.parentAclAliases !== null;
    }

    private bind(): void {
        this.subscription?.unsubscribe();
        [ALIASES, INHERITED].forEach(name => {
            if (!this.formGroup?.controls[name]) {
                this.formGroup?.addControl(name, new FormControl());
            }
        });
        this.subscription = this.formGroup?.controls[ALIASES].valueChanges.subscribe(value => this.show(value));
        // a record is put in the form field by field, and the list comes before the flag
        // saying it is the parent's: the flag is read when it arrives too
        this.subscription?.add(this.formGroup?.controls[INHERITED].valueChanges.subscribe(
            value => { this.inherited = value === true; }));
        this.show(this.formGroup?.controls[ALIASES].value);
    }

    private static key(aliases?: number[] | null): string {
        return JSON.stringify(aliases ?? []);
    }

    /** Reads the lines of the given aliases, unless they are the ones shown. */
    private show(aliases?: number[] | null): void {
        this.inherited = this.formGroup?.controls[INHERITED].value === true;
        if ((!aliases || aliases.length === 0) && this.propose()) {
            return;
        }
        const key = GeboAIAclSettingsComponent.key(aliases);
        if (key === this.shownAliases) {
            return;
        }
        this.shownAliases = key;
        if (!aliases || aliases.length === 0) {
            this.rows = [];
            this.nobody = false;
            this.unresolvedAliases = [];
            return;
        }
        this.loading = true;
        this.aclEntriesService.decodeAclAliases(aliases).subscribe({
            next: (view: AclEntriesView) => {
                this.unresolvedAliases = view.unresolvedAliases ?? [];
                this.nobody = (view.entries ?? []).some(entry => entry.kind === "NOBODY");
                this.rows = this.toRows(view.entries ?? []);
            },
            complete: () => { this.loading = false; },
            error: () => { this.loading = false; }
        });
    }

    /** On a new record without an ACL: its parent's, or everyone with the default grants. True when proposed. */
    private propose(): boolean {
        const current: number[] | null | undefined = this.formGroup?.controls[ALIASES].value;
        if (!this.isNew || this.readonly || (current && current.length > 0)) {
            return false;
        }
        if (this.hasParent) {
            if (!this.parentAclAliases || this.parentAclAliases.length === 0) {
                return false;
            }
            this.asTheParent(false);
            return true;
        }
        if (this.underParent) {
            // the parent's list is still being read: it is proposed when it arrives
            return false;
        }
        if (!this.defaultGrants || this.defaultGrants.length === 0 || this.shownAliases !== null) {
            return false;
        }
        this.rows = [this.row("EVERYONE", undefined, this.defaultGrants)];
        this.store(false);
        return true;
    }

    private toRows(entries: AclEntryView[]): GeboAIAclRow[] {
        const rows: GeboAIAclRow[] = [];
        entries.forEach(entry => {
            if (entry.kind === "NOBODY") {
                return;
            }
            let row = rows.find(x => x.kind === entry.kind && x.name === (entry.name ?? undefined));
            if (!row) {
                row = this.row(entry.kind as "EVERYONE" | "USER" | "GROUP", entry.name ?? undefined, []);
                rows.push(row);
            }
            row[entry.grant as GeboAIAclGrant] = true;
        });
        return rows;
    }

    private row(kind: "EVERYONE" | "USER" | "GROUP", name: string | undefined, grants: GeboAIAclGrant[]): GeboAIAclRow {
        return {
            kind: kind, name: name, label: this.labelOf(kind, name),
            READ: grants.includes("READ"), WRITE: grants.includes("WRITE"), EXECUTE: grants.includes("EXECUTE")
        };
    }

    private labelOf(kind: string, name?: string): string {
        if (kind === "GROUP") {
            const group = this.groups.find(x => x.code === name);
            return group?.description ? group.description : (name ?? "");
        }
        return name ?? "";
    }

    private relabel(): void {
        this.rows.forEach(row => row.label = this.labelOf(row.kind, row.name));
    }

    /** The names that can still be added for the kind chosen. */
    public get nameOptions(): { label: string, value: string }[] {
        if (this.newKind === "GROUP") {
            return this.groups.filter(x => !!x.code && !this.rows.some(r => r.kind === "GROUP" && r.name === x.code))
                .map(x => ({ label: x.description ?? x.code!, value: x.code! }));
        }
        if (this.newKind === "USER") {
            return this.users.filter(x => !!x.username && !this.rows.some(r => r.kind === "USER" && r.name === x.username))
                .map(x => ({ label: x.username!, value: x.username! }));
        }
        return [];
    }

    public get canAdd(): boolean {
        if (this.readonly) {
            return false;
        }
        if (this.newKind === "EVERYONE") {
            return !this.rows.some(x => x.kind === "EVERYONE");
        }
        return !!this.newName;
    }

    public add(): void {
        if (!this.canAdd) {
            return;
        }
        const first: GeboAIAclGrant = this.grants.includes("READ") ? "READ" : this.grants[0];
        this.rows = [...this.rows, this.row(this.newKind, this.newKind === "EVERYONE" ? undefined : this.newName, [first])];
        this.newName = undefined;
        this.store(true);
    }

    public remove(row: GeboAIAclRow): void {
        this.rows = this.rows.filter(x => x !== row);
        this.store(true);
    }

    public changed(): void {
        this.store(true);
    }

    /** Takes the parent's ACL again: the record follows its parent. */
    public asTheParent(byTheUser: boolean = true): void {
        const aliases = [...(this.parentAclAliases ?? [])];
        this.inherited = true;
        this.formGroup?.controls[INHERITED].setValue(true);
        this.shownAliases = null;
        this.formGroup?.controls[ALIASES].setValue(aliases);
        if (byTheUser) {
            this.formGroup?.controls[ALIASES].markAsDirty();
        }
    }

    /** A record without an ACL follows its parent whatever its flag says: there must be a list to keep. */
    public get canKeepAsOwn(): boolean {
        const aliases: number[] | null | undefined = this.formGroup?.controls[ALIASES]?.value;
        return !!aliases && aliases.length > 0;
    }

    /** Keeps the parent's ACL as it is now for the record's own: it stops following its parent. */
    public keepAsOwn(): void {
        if (this.readonly || !this.canKeepAsOwn) {
            return;
        }
        this.inherited = false;
        this.formGroup?.controls[INHERITED].setValue(false);
        this.formGroup?.controls[INHERITED].markAsDirty();
    }

    /** Writes the lines shown in the record, as alias numbers. An empty list names nobody. */
    private store(byTheUser: boolean): void {
        const entries: AclEntryView[] = [];
        this.rows.forEach(row => {
            this.grants.concat((["READ", "WRITE", "EXECUTE"] as GeboAIAclGrant[]).filter(g => !this.grants.includes(g)))
                .filter(grant => row[grant] === true)
                .forEach(grant => entries.push({ kind: row.kind, name: row.name, grant: grant }));
        });
        this.nobody = entries.length === 0 && this.emptyMeansNobody;
        if (this.nobody) {
            entries.push({ kind: "NOBODY", grant: "READ" });
        }
        this.loading = true;
        this.aclEntriesService.encodeAclEntries(entries).subscribe({
            next: (aliases: number[]) => {
                this.shownAliases = GeboAIAclSettingsComponent.key(aliases);
                if (byTheUser) {
                    this.inherited = false;
                    this.formGroup?.controls[INHERITED].setValue(false);
                }
                this.formGroup?.controls[ALIASES].setValue(aliases);
                if (byTheUser) {
                    this.formGroup?.controls[ALIASES].markAsDirty();
                }
            },
            complete: () => { this.loading = false; },
            error: () => { this.loading = false; }
        });
    }
}
