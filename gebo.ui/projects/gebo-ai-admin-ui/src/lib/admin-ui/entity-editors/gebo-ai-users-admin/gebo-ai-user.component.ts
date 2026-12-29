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
 * Component for managing user data in the Gebo.ai application.
 * Provides functionality for creating, editing, and deleting users with role management.
 * Handles form control for user properties and displays messages for operation outcomes.
 */
import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ChangeDetectionStrategy } from "@angular/core";
import { FormControl, FormGroup, Validators } from "@angular/forms";
import { AuthProviderDto, AuthProvidersControllerService, EditableUser, OAuth2AdminControllerService, Oauth2LoginConfigurationInfo, UsersAdminControllerService } from "@gebo.ai/gebo-ai-rest-api";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "@gebo.ai/reusable-ui";
import { ConfirmationService, ToastMessageOptions } from "@openng/optimus-ui/api";
import { map, Observable } from "rxjs";
@Component({
    selector: "gebo-ai-user-component",
    templateUrl: "gebo-ai-user.component.html",
    standalone: false,
    changeDetection: ChangeDetectionStrategy.Eager,
    providers: [
        { provide: GEBO_AI_MODULE, useValue: "GeboAIUsersGroupModule", multi: false },
        // useValue, as in the change password component: this component has no getEntityName(),
        // so aliasing it with useExisting made every label/field lookup throw and stay English
        { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName("GeboAIUserComponent"),
        multi: false
    }]
})
export class GeboAIUserComponent implements OnInit, OnChanges {
    /** Indicates if an operation is in progress */
    public loading: boolean = false;
    /** Array to store toast messages displayed to the user */
    public userMessages: ToastMessageOptions[] = [];
    /** User data received as input, used for editing existing users */
    @Input() user?: EditableUser;
    /** Mode of operation: "NEW" for creating a new user, "EDIT" for updating an existing one */
    @Input() mode?: "EDIT" | "NEW" = "NEW";
    /** Event emitter to notify parent components of changes to user data */
    @Output() changedData: EventEmitter<EditableUser | undefined> = new EventEmitter();
    /** The user deleted, told before changedData closes the form with nothing: a deletion is not a cancel. */
    @Output() deletedUser: EventEmitter<EditableUser> = new EventEmitter();
    /** True when another dialog already hosts the form, which then opens none of its own. */
    @Input() embedded: boolean = false;
    /** The new user as someone drafted it (an agent): the form of a new user opens filled with it. */
    @Input() draft?: EditableUser;

    /** Form group for managing user data fields */
    formGroup: FormGroup = new FormGroup({
        name: new FormControl(),
        sourname: new FormControl(),
        username: new FormControl(),
        disabled: new FormControl(),
        roles: new FormControl(),
        authProvider: new FormControl(),
        email: new FormControl(null, Validators.email),
        oauth2RegistrationId: new FormControl(),
        oauth2Subject: new FormControl()
    });

    /** Form group for managing password input */
    pwdFormGroup: FormGroup = new FormGroup({
        password: new FormControl()
    });
   
    /** Available roles for user assignment */
    protected rolesList: string[] = ["USER", "ADMIN", "APPLICATION"];
    protected actualAuthProvider?: AuthProviderDto.ProviderEnum;
    /** Every login configuration, and whether the list arrived: nothing is decided on the user's one before. */
    private loginConfigurations: Oauth2LoginConfigurationInfo[] = [];
    private loginConfigurationsLoaded: boolean = false;
    /** The login configurations of the chosen provider, as the listbox shows them. */
    protected loginConfigurationsData: { code?: string; description?: string }[] = [];
    /** The permanent id the user was loaded with: shown until a save answers without it. */
    protected storedOauth2Subject?: string;
    protected authProviderObservable: Observable<{ code?: string; description?: string }[]> = this.authProvidersControllerService.listAuthProviders().pipe(map((x: AuthProviderDto[]) => {

        return x?.map(y => {
            const data: { code?: string; description?: string } = {
                code: y.provider,
                description: y.description
            };
            return data;
        });

    }));

    /**
     * Component constructor
     * @param usersAdminControllerService Service for user administration operations
     * @param confirmService Service for displaying confirmation dialogs
     */
    constructor(private usersAdminControllerService: UsersAdminControllerService,
        private authProvidersControllerService: AuthProvidersControllerService,
        private oauth2AdminControllerService: OAuth2AdminControllerService,
        private confirmService: ConfirmationService) {

    }

    /** True for a user that signs in through an OAuth2 provider: neither a local nor an LDAP one. */
    protected get signsInByOauth2(): boolean {
        return !!this.actualAuthProvider && this.actualAuthProvider !== "local" && this.actualAuthProvider !== "ldap";
    }

    /** How the chosen login configuration matches its users, which is what the username has to be. */
    protected get usernameExpectation(): Oauth2LoginConfigurationInfo.UserMatchingEnum | undefined {
        const registrationId = this.formGroup.controls["oauth2RegistrationId"].value;
        if (!this.signsInByOauth2 || !registrationId) {
            return undefined;
        }
        return this.loginConfigurations.find(x => x.registrationId === registrationId)?.userMatching;
    }

    /**
     * The login configuration follows the provider: required and limited to the provider's
     * ones for a single sign-on user, the only one chosen by itself, one of another provider
     * dropped; none for a local or LDAP user. The backend refuses the rest without saying why.
     */
    private alignLoginConfiguration(): void {
        const control = this.formGroup.controls["oauth2RegistrationId"];
        const oauth2 = this.signsInByOauth2;
        this.loginConfigurationsData = oauth2 ? this.loginConfigurations.filter(x => x.provider === this.actualAuthProvider).map(x => {
            return { code: x.registrationId, description: x.description ? x.description + " (" + x.registrationId + ")" : x.registrationId };
        }) : [];
        if (oauth2) {
            control.setValidators(Validators.required);
            if (this.loginConfigurationsLoaded) {
                if (control.value && !this.loginConfigurationsData.find(x => x.code === control.value)) {
                    control.setValue(null);
                }
                if (!control.value && this.loginConfigurationsData.length === 1) {
                    control.setValue(this.loginConfigurationsData[0].code);
                }
            }
        } else {
            control.clearValidators();
            if (control.value) {
                control.setValue(null);
            }
        }
        control.updateValueAndValidity();
    }

    /** Shows what the backend answered, the user's login configuration and permanent id among it. */
    private showUser(value: EditableUser): void {
        this.formGroup.patchValue(value);
        this.storedOauth2Subject = value.oauth2Subject ? value.oauth2Subject : undefined;
        // an answer without these leaves the controls as they were
        if (!value.oauth2Subject) {
            this.formGroup.controls["oauth2Subject"].setValue(null);
        }
        if (!value.oauth2RegistrationId) {
            this.formGroup.controls["oauth2RegistrationId"].setValue(null);
        }
        this.alignLoginConfiguration();
    }

    /**
     * Fills the form of a new user with its draft. The permanent id is never drafted: a
     * sign-in writes it.
     */
    private showDraft(): void {
        if (this.draft && this.mode === "NEW") {
            this.formGroup.patchValue({ ...this.draft, oauth2Subject: null });
            this.alignLoginConfiguration();
        }
    }

    /** The administrator never writes a permanent id: emptied here, it is cleared by the save. */
    protected clearOauth2Subject(): void {
        this.formGroup.controls["oauth2Subject"].setValue(null);
    }

    /** The user as the form holds it, with an e-mail left blank sent as none. */
    private userOfForm(): EditableUser {
        const user: EditableUser = { ...this.formGroup.value };
        if (!user.email || !user.email.trim()) {
            user.email = undefined;
        }
        return user;
    }

    /**
     * Lifecycle hook that is called after component initialization
     * Sets up a subscription to role changes to ensure USER role is always present
     * when APPLICATION role is not selected
     */
    ngOnInit(): void {
        this.formGroup.controls["authProvider"].valueChanges.subscribe((x?: AuthProviderDto.ProviderEnum) => {
            this.actualAuthProvider = x;
            this.alignLoginConfiguration();
        });
        this.oauth2AdminControllerService.getOauth2LoginConfigurations().subscribe(configurations => {
            this.loginConfigurations = configurations ?? [];
            this.loginConfigurationsLoaded = true;
            this.alignLoginConfiguration();
        });
        this.formGroup.controls["roles"].valueChanges.subscribe(x => {
            const array: string[] = x;
            let addUserRole: boolean = false;
            if (array && array.length) {
                if (array.find(x => x === 'APPLICATION')) {
                    addUserRole = false;
                } else if (!array.find(x => x === 'USER')) {
                    addUserRole = true;
                }
            } else {
                addUserRole = true;
            }
            if (addUserRole === true) {
                if (!array) {
                    this.formGroup.controls["roles"].setValue(["USER"]);
                } else {
                    array.push("USER");
                    this.formGroup.controls["roles"].setValue(array);
                }
            }
        });
        // after the subscriptions above: the provider of the draft decides what the form shows
        this.showDraft();
    }

    /**
     * Lifecycle hook that is called when input properties change
     * Loads user data when in EDIT mode and the user input changes
     * @param changes Object containing changes to input properties
     */
    ngOnChanges(changes: SimpleChanges): void {
        if (changes["draft"] && !changes["draft"].firstChange) {
            this.showDraft();
        }
        if (changes["user"] && this.user && this.mode == "EDIT" && this.user?.username) {
            this.loading = true;
            this.usersAdminControllerService.findUserByUsername(this.user.username).subscribe({
                next: (value) => {
                    if (!value.roles) {
                        value.roles = ["USER"];
                    }
                    this.showUser(value);

                },
                complete: () => {
                    this.loading = false;
                }
            });
        }
    }

    /**
     * Handles the insertion of a new user
     * Checks if username already exists before creating the user
     */
    doInsert(): void {
        const user: EditableUser = this.userOfForm();
        const pwdFormValue = this.pwdFormGroup.value;
        this.loading = true;
        this.usersAdminControllerService.findUserByUsername(user.username).subscribe({
            next: (value) => {
                if (!value) {
                    this.usersAdminControllerService.insertUser({
                        user: user,
                        password: pwdFormValue.password
                    }).subscribe({
                        next: (returnedValue) => {
                            this.mode = "EDIT";
                            this.showUser(returnedValue);
                            this.changedData.emit(returnedValue);
                            this.userMessages = [{
                                id: "USER_INSERTED_OK",
                                summary: "User inserted successfully",
                                detail: "",
                                severity: "success"
                            }];
                        },
                        complete: () => {
                            this.loading = false;
                        }
                    });

                } else {
                    this.loading = false;
                    this.userMessages = [{
                        id: "USER_ALREADY_EXISTS",
                        summary: "User already exists",
                        detail: "search the user with the users page",
                        severity: "error"
                    }];
                }
            }
            , error: (error) => {
                this.loading = false;
            }
            , complete: () => {

            }
        });


    }

    /**
     * Handles saving changes to an existing user
     * Updates the user data and notifies parent components
     */
    doSave(): void {
        const value: EditableUser = this.userOfForm();

        this.loading = true;
        this.usersAdminControllerService.updateUser(value).subscribe({
            next: (value) => {
                this.mode = "EDIT";
                this.showUser(value);
                this.changedData.emit(value);
                this.userMessages = [{
                    id: "USER_UPDATED_OK",
                    summary: "User updated successfully",
                    detail: "",
                    severity: "success"
                }];
            },
            complete: () => {
                this.loading = false;
            }
        });
    }

    /**
     * Performs the actual user deletion after confirmation
     * Calls the API to delete the user and notifies parent components
     */
    private doPhisicalDelete() {
        this.loading = true;
        const value: EditableUser = this.formGroup.value;
        this.usersAdminControllerService.deleteUser(value).subscribe({
            next: () => {
                this.user = undefined;
                this.deletedUser.emit(value);
                this.changedData.emit(undefined);
                this.userMessages = [{
                    id: "USER_DELETED_OK",
                    summary: "User deleted successfully",
                    detail: "",
                    severity: "success"
                }];
            },
            complete: () => {
                this.loading = false;
            }
        });
    }

    /**
     * Initiates the user deletion process with confirmation
     * Displays a confirmation dialog before executing the delete operation
     */
    doDelete(): void {
        this.confirmService.confirm({
            header: "Delete operation",
            message: "Are you sure you want to delete this user?",
            accept: () => {
                this.doPhisicalDelete();
            }

        })

    }
    protected openChangePasswordWindow:boolean=false;
    protected doChangePassword(){
        this.openChangePasswordWindow=true;
    }
}