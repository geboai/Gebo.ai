/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { ChangeDetectionStrategy, Component, Injector } from "@angular/core";
import { FormControl, FormGroup } from "@angular/forms";
import { EditableUser, UsersAdminControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { BaseEntityEditingComponent, GeboFormGroupsService, GeboUIActionRoutingService, GeboUIOutputForwardingService } from "@gebo.ai/reusable-ui";
import { ConfirmationService } from "@openng/optimus-ui/api";
import { map, Observable, of, throwError } from "rxjs";

/** A user as the entity forms name an entity: its code is the username. */
export type UserEntity = EditableUser & { code?: string, description?: string };

/**
 * The form of a user as an entity form, registered by the name "EditableUser": what
 * opens the entity forms by their name (an agent asking the administrator to insert a
 * user, the action routing) opens the user form through it, in its dialog.
 *
 * It hosts the user form (GeboAIUserComponent), which keeps inserting, saving and
 * deleting by itself, the password of a new user included, and tells what was done as
 * an entity form does: the user inserted, saved or deleted, named by its code, the
 * username. A new user opens filled with the entity given, its draft.
 */
@Component({
    selector: "gebo-ai-user-entity-form-component",
    template: `<gebo-ai-user-component [embedded]="true" [mode]="userMode" [user]="editedUser" [draft]="draftedUser"
        (changedData)="userChanged($event)" (deletedUser)="userDeleted()"></gebo-ai-user-component>`,
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager
})
export class GeboAIUserEntityFormComponent extends BaseEntityEditingComponent<UserEntity> {
    protected override entityName: string = "EditableUser";

    /** The form is the hosted one: this group only holds what names the entity. */
    override formGroup: FormGroup<any> = new FormGroup({
        code: new FormControl(),
        description: new FormControl()
    });
    private deletedByTheForm: boolean = false;

    constructor(injector: Injector, geboFormGroupsService: GeboFormGroupsService, confirmService: ConfirmationService, private usersAdminControllerService: UsersAdminControllerService, geboUIActionRoutingService: GeboUIActionRoutingService, outputForwardingService?: GeboUIOutputForwardingService) {
        super(injector, geboFormGroupsService, confirmService, geboUIActionRoutingService, outputForwardingService);
    }

    /** The mode of the hosted form: a new user, or the one named by the code. */
    protected get userMode(): "EDIT" | "NEW" {
        return this.mode === "NEW" ? "NEW" : "EDIT";
    }

    /** The user the hosted form loads and edits; none for a new one. */
    protected get editedUser(): EditableUser | undefined {
        const username = this.entity?.code ?? this.entity?.username;
        return this.mode !== "NEW" && username ? this.loadedUser(username) : undefined;
    }
    private loaded?: EditableUser;
    /** The same object at every reading: the hosted form loads the user when its input changes. */
    private loadedUser(username: string): EditableUser {
        if (this.loaded?.username !== username) {
            this.loaded = { username: username } as EditableUser;
        }
        return this.loaded;
    }

    /** The draft of a new user: the entity given, without what only names it as an entity. */
    protected get draftedUser(): EditableUser | undefined {
        if (this.mode !== "NEW" || !this.entity) {
            return undefined;
        }
        if (this.draftOf !== this.entity) {
            const { code, description, ...user } = this.entity;
            this.draftOf = this.entity;
            this.drafted = user as EditableUser;
        }
        return this.drafted;
    }
    private draftOf?: UserEntity;
    private drafted?: EditableUser;

    /** What the hosted form did: a user inserted or saved, or nothing, its closing. */
    protected userChanged(user: EditableUser | undefined): void {
        if (user) {
            if (this.mode === "NEW") {
                this.createdNew.emit(GeboAIUserEntityFormComponent.asEntity(user));
            } else {
                this.updated.emit(GeboAIUserEntityFormComponent.asEntity(user));
            }
        } else if (this.deletedByTheForm) {
            this.deleted.emit(true);
        }
        this.cancelAction.emit(true);
    }

    protected userDeleted(): void {
        this.deletedByTheForm = true;
    }

    private static asEntity(user: EditableUser): UserEntity {
        const fullName = [user.name, user.sourname].filter(x => !!x && !!x.trim()).join(" ");
        return { ...user, code: user.username, description: fullName ? fullName : user.username };
    }

    override findByCode(code: string): Observable<UserEntity | null> {
        return this.usersAdminControllerService.findUserByUsername(code).pipe(map(user => user ? GeboAIUserEntityFormComponent.asEntity(user) : null));
    }

    override save(value: UserEntity): Observable<UserEntity> {
        return throwError(() => new Error("A user is saved by its own form"));
    }

    override insert(value: UserEntity): Observable<UserEntity> {
        return throwError(() => new Error("A user is inserted by its own form, with its password"));
    }

    override delete(value: UserEntity): Observable<boolean> {
        return throwError(() => new Error("A user is deleted by its own form"));
    }

    override canBeDeleted(value: UserEntity): Observable<{ canBeDeleted: boolean; message: string; }> {
        return of({ canBeDeleted: true, message: "" });
    }
}
