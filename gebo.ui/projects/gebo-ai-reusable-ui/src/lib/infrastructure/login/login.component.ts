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
 * Component for handling user authentication and login functionality.
 * This component renders a login form with username and password fields,
 * manages login state, validates system setup status, and navigates users
 * accordingly based on authentication results or system status.
 */
import { Component, OnInit, ChangeDetectionStrategy } from "@angular/core";

import { LoginService } from "./login.service";
import { ToastMessageOptions } from "@openng/optimus-ui/api";
import { FormControl, FormGroup } from "@angular/forms";
import { GeboFastInstallationSetupControllerService, GUserMessage, Oauth2ClientAuthorizativeInfo, UserWorkflowsControllerService } from "@Gebo.ai/gebo-ai-rest-api";
import { ActivatedRoute, Router } from "@angular/router";
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from "../../controls/field-host-component-iface/field-host-component-iface";
import { Subscription } from "rxjs";
import { GeboAITranslationService } from "../../controls/field-translation-container/gebo-translation.service";
const welcomeMessage: ToastMessageOptions = { summary: "Welcome to gebo.ai", detail: "Enter your username and password to login", severity: "success" };
// The ids are what the notifications translate a message by, under this component's
// entry of the language files: without one a message stays in English whatever the
// language of the page, and two messages without one count as the same message.
const sessionExpiredMessage: ToastMessageOptions = { id: "SessionExpiredMessage", summary: "Session expired", detail: "Your session has expired, please log in again", severity: "warn" };
// The provider authenticated the person; this installation did not accept them. Said
// plainly, because the two halves are administered by different people: the account
// exists at the provider and still has to exist here, under the e-mail address or the
// login name of the provider, whichever the login configuration matches its users by.
const ssoRefusedMessage: ToastMessageOptions = { id: "SsoRefusedMessage", summary: "Access refused", detail: "Your identity provider recognised you, but this Gebo.ai installation did not accept the login. Ask an administrator to add your account, with the e-mail address or the login name the provider knows you by.", severity: "error" };
@Component({
  selector: "gebo-ai-login-component", templateUrl: "login.component.html",
  standalone: false,
  changeDetection: ChangeDetectionStrategy.Eager,
  providers: [{
    provide: GEBO_AI_MODULE, useValue: "LoginModule", multi: false
  }, {
    provide: GEBO_AI_FIELD_HOST, multi: false, useValue: fieldHostComponentName("LoginComponent")
  }]
})
export class LoginComponent implements OnInit {

  /**
   * Form group containing login credentials input controls
   */
  formGroup: FormGroup = new FormGroup({
    username: new FormControl(),
    password: new FormControl()
  });

  /**
   * Flag indicating whether a login request is in progress
   */
  loading: boolean = false;

  /**
   * Stores user profile information after successful authentication
   */
  profile?: any;

  /**
   * Collection of toast messages to display to the user
   */
  userMessages: ToastMessageOptions[] = [];
  private subscription?: Subscription;
  providers: Oauth2ClientAuthorizativeInfo[] = [];

  /**
   * Component constructor initializing necessary services for authentication and navigation
   * 
   * @param loginService Service handling authentication logic
   * @param geboFastSetupControllerService Service to verify system installation status
   * @param router Angular router for navigation
   * @param activatedRoute Current activated route
   */
  public constructor(public loginService: LoginService,
    private geboFastSetupControllerService: GeboFastInstallationSetupControllerService,
    private userWorkflowsService: UserWorkflowsControllerService,
    private geboTranslationService: GeboAITranslationService,
    private router: Router,
    private activatedRoute: ActivatedRoute) {

  }
  onSumbit() {
    if (this.formGroup.valid) {
      this.login();
    }
  }
  /**
   * Verifies if the system has been properly set up
   * Redirects to setup page if installation is incomplete
   */
  private checkSystemSetup() {
    this.geboFastSetupControllerService.getInstallationStatus().subscribe(status => {
      if (status.result === false) {
        this.router.navigate(["..", "setup"], { relativeTo: this.activatedRoute });
      } else {
        this.loading = true;
        this.loginService.getOauth2LoginOptions().subscribe({
          next: (providers) => {
            this.providers = providers;

          },
          complete: () => {
            this.loading = false;
          }
        });
      }
    });
  }

  /**
   * Lifecycle hook that runs when the component initializes
   * Checks if the system is properly set up before allowing login
   */
  protected showForgotPasswordLink: boolean = false;

  async ngOnInit() {
    this.checkSystemSetup();
    await this.geboTranslationService.tryInit();
    if (this.subscription) {
      this.subscription.unsubscribe();
      this.subscription = undefined;
    }
    //this.userMessages = [welcomeMessage];
    if (this.activatedRoute.snapshot.queryParamMap.get("sessionExpired") === "true") {
      this.userMessages = [sessionExpiredMessage];
    }
    if (this.activatedRoute.snapshot.queryParamMap.get("ssoRefused") === "true") {
      // the reason the backend gave, when it gave one; else the general notice
      const refusal = this.loginService.takeSsoRefusalMessages();
      this.userMessages = refusal ? refusal as ToastMessageOptions[] : [ssoRefusedMessage];
    }
    this.loginService.loginActivated.next(true);

    this.userWorkflowsService.getUserWorkflowsConfig().subscribe({
      next: (config) => {
        this.showForgotPasswordLink = config?.forgotPasswordWorkflowEnabled === true;
      },
      error: () => {
        this.showForgotPasswordLink = false;
      }
    });
  }

  /**
   * Handles user login form submission
   * Attempts to authenticate the user with provided credentials
   * On success, redirects to the application main page
   * Updates user messages based on authentication result
   */
  login(): void {
    this.loginService.login(this.formGroup.value).subscribe(x => {
      this.userMessages = x.messages;
      if (this.subscription) {
        this.subscription.unsubscribe();
        this.subscription = undefined;
      }
      if (x.messages) {
        this.userMessages = x.messages;
      }

      if (x.userInfo) {
        this.router.navigate(["..", "reloader"], { relativeTo: this.activatedRoute, state: { forceReload: true } });
      }
    });
  }
  public onOauth2Click(clicked: Oauth2ClientAuthorizativeInfo) {
    if (clicked.registrationId) {

      this.loginService.loginWithOauth2(clicked).subscribe({
        next: (value) => {

        },
        complete: () => {

        }
      });
    }
  }
}