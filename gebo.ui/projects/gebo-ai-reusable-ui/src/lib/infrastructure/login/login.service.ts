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
 * This file contains the implementation of the LoginService which handles user authentication, 
 * user profile management, and session control in the application.
 */

import { Inject, Injectable } from "@angular/core";
import { ActivatedRoute, Router } from "@angular/router";
import { AuthControllerService, BASE_PATH, ChangePasswordParam, ChangePasswordResponse, Oauth2ClientAuthorizativeInfo, Oauth2ClientConfig, AuthProvidersControllerService, SecurityHeaderData, UserControllerService, UserInfo, TokenRenewControllerService, SessionControllerService, GUserMessage } from "@gebo.ai/gebo-ai-rest-api";
import { ToastMessageOptions } from "@openng/optimus-ui/api";
import { map, Observable, of, Subject, Subscription } from "rxjs";
import { getAuth, resetAuth, saveAuth } from "../gebo-credentials";
import { AuthConfig } from 'angular-oauth2-oidc';
import { Oauth2LoginService } from "./oauth2/oauth2-login.service";

/** Where the reason of a refused single sign-on login waits for the login page to show it. */
const SSO_REFUSAL_MESSAGES_KEY = "gebo.ai.ssoRefusalMessages";


/**
 * Interface representing the result of a login operation
 * Contains optional user information and an array of toast messages to display
 */
export interface LoginOperationResult {
  userInfo?: UserInfo;
  messages: ToastMessageOptions[];
};


/**
 * Service responsible for handling user authentication and related functionality.
 * Manages user sessions, login/logout operations, and password changes.
 */
@Injectable({ providedIn: "root" })
export class LoginService {
  private actualAuthConfig?: AuthConfig;
  private actualAuthProviderId?: string;
  private subscription?: Subscription;
  private tokenRenewPollingPeriodMsec: number = 60000;
  public loginActivated: Subject<boolean> = new Subject();
  /**
   * Subject that emits the current logged-in user information or undefined when logged out
   */
  logged: Subject<UserInfo | undefined> = new Subject();

  /**
 * Constructor for the LoginService
 * @param activatedRouter Current active route for navigation purposes
 * @param router Router for navigating between routes
 * @param authControllerService Service for authentication operations
 * @param userController Service for user profile operations
 */
  public constructor(
    @Inject(BASE_PATH) private basePath: string,
    private oauth2Service: Oauth2LoginService,
    private activatedRouter: ActivatedRoute,
    private router: Router,
    private authControllerService: AuthControllerService,
    private oauth2ProvidersService: AuthProvidersControllerService,
    private tokenRenewService: TokenRenewControllerService,
    private userController: UserControllerService,
    private sessionController: SessionControllerService) {
    this.oauth2Service.authDataSubject.subscribe({
      next: (data) => {
        this.authDataSubject.next(data);
      }
    }
    );
    this.startTokenRenew();
  }
  private startTokenRenew(): void {
    setTimeout(() => {
      this.pollTokenRenew();
    }, this.tokenRenewPollingPeriodMsec);
  }
  /**
   * Asks the backend to renew the session token, then waits for the next turn,
   * whatever the answer was.
   *
   * The next turn used to be scheduled only after an answer that carried a token.
   * So the renewals stopped for good after one failed request, and never started
   * when nobody was logged in yet at the first turn: the session then ended with
   * the token it held, however long the person kept working. A token of an identity
   * provider can live five minutes, which made one lost request the end of the
   * session.
   */
  private pollTokenRenew(): void {
    const currentAuth = getAuth();
    if (!currentAuth) {
      // nobody is logged in: nothing to renew now, asked again at the next turn
      this.startTokenRenew();
      return;
    }
    this.tokenRenewService.renew().subscribe({
      next: (renewed) => {
        this.authDataSubject.next(renewed);
        this.startTokenRenew();
      }, error: (e) => {
        // a refused or lost request renews nothing: the token held stays the one in
        // use, and the next turn asks again
        console.debug("Token renewal failed, it is asked again at the next turn", e);
        this.startTokenRenew();
      }
    });
  }
  public authDataSubject: Subject<SecurityHeaderData | undefined> = new Subject<SecurityHeaderData | undefined>();

  /**
   * Authenticates a user with the provided credentials on local JWT
   * @param credentials Object containing username and password
   * @returns Observable of LoginOperationResult with user info and status messages
   */
  public login(credentials: { username: string, password: string }): Observable<LoginOperationResult> {
    //I reset actual credentials
    try { resetAuth(); } catch (e) { }
    return this.authControllerService.authenticateUser({
      username: credentials.username?.trim(),
      password: credentials.password?.trim()
    }).pipe(map(result => {

      const logged: boolean = result?.result?.securityHeaderData?.token ? true : false;
      if (logged && result?.result && result?.result?.userInfo) {
        if (result.result.securityHeaderData) {
          saveAuth(result.result.securityHeaderData);
        }
        this.authDataSubject.next(result.result.securityHeaderData);
        this.logged.next(result?.result?.userInfo);
      } else {
        this.authDataSubject.next(undefined);
        this.logged.next(undefined);
      }
      return {
        messages: result.messages as ToastMessageOptions[],
        userInfo: result?.result?.userInfo
      };
    }));
  }
  /*****
   * Check if we are in oauth2 landing page
   */
  public isOauth2LandingPage(): boolean {
    const loc = document.location.href;

    return (loc.indexOf('oauth2-land') >= 0 ? true : false);
  }

  /**
   * Retrieves the current user's profile information
   * @returns Observable of UserInfo containing the user's profile data
   */
  public loadUserProfile(): Observable<UserInfo> {
    return this.userController.getCurrentUser();
  }

  /**
   * Changes the user's password
   * @param c ChangePasswordParam object containing old and new password information
   * @returns Observable of ChangePasswordResponse with the operation result
   */
  public changePassword(c: ChangePasswordParam): Observable<ChangePasswordResponse> {
    return this.userController.changePassword(c);
  }

  /**
   * Logs out the current user by removing credentials from local storage,
   * notifying subscribers that user is logged out, and redirecting to the chat page
   */
  public logout(): void {
    // the backend revokes the session first (the request still carries the token),
    // then the browser forgets it; a failure to revoke does not keep the user in
    const finish = () => {
      resetAuth();
      this.logged.next(undefined);
      this.authDataSubject.next(undefined);
      // straight to the login page: landing on the chat first made it bounce there with a
      // "session expired" notice, misleading after a deliberate logout
      this.router.navigate(["/", "ui", "login"], { relativeTo: this.activatedRouter });
    };
    if (getAuth()) {
      this.sessionController.logout().subscribe({ next: () => finish(), error: () => finish() });
    } else {
      finish();
    }
  }
  /**********************
   * Load list of oauth2 providers enabled for the user login (UI data without technical oauth2 critical infos)
   */
  public getOauth2LoginOptions(): Observable<Oauth2ClientAuthorizativeInfo[]> {
    return this.oauth2ProvidersService.listAvailableProvidersConfig();
  }


  /*****************************************************************************
   * Loads the angular-oauth2-oidc AuthConfig configurations using backend specific 
   * provider (get by id) infos
   */
  private loadProviderConfig(authProviderId: string): Observable<Oauth2ClientConfig> {
    return this.oauth2ProvidersService.getProviderClientConfig(authProviderId);
  }
  /******************************************************
   * Start the interactive oauth2 login for actual user by choosed Oauth2ClientAuthorizativeInfo
   */
  public loginWithOauth2(clicked: Oauth2ClientAuthorizativeInfo): Observable<boolean> {
    if (clicked.registrationId) {
      sessionStorage.setItem("authProviderId", clicked.registrationId);
      return this.loadProviderConfig(clicked.registrationId).pipe(map(authConfig => {
        resetAuth();

        this.oauth2Service.oauth2Login(authConfig, () => { this.onSuccessfullLogin(); }, (msgs) => { this.onUnsuccessfullLogin(msgs); });
        return true;
      }));

    } else return of(false);
  }

  private onSuccessfullLogin(): void {


    this.router.navigate(['ui', 'reloader'], { relativeTo: this.activatedRouter });
  }
  /**
   * A single sign-on login that did not end with a session: back to the login page,
   * which tells the person it was refused. What the backend gave as the reason is
   * kept for that page to show: it used to be dropped here, and the person was left
   * on the login page with no word on what had happened.
   */
  private onUnsuccessfullLogin(msgs?: GUserMessage[]): void {
    resetAuth();
    if (msgs && msgs.length) {
      sessionStorage.setItem(SSO_REFUSAL_MESSAGES_KEY, JSON.stringify(msgs));
    } else {
      sessionStorage.removeItem(SSO_REFUSAL_MESSAGES_KEY);
    }
    this.router.navigate(['ui', 'login'], { relativeTo: this.activatedRouter, queryParams: { ssoRefused: "true" } });

  }
  /**
   * The reason the backend gave for refusing the last single sign-on login, if any.
   * It is read once: the next visit of the login page does not show it again.
   */
  public takeSsoRefusalMessages(): GUserMessage[] | undefined {
    const stored = sessionStorage.getItem(SSO_REFUSAL_MESSAGES_KEY);
    sessionStorage.removeItem(SSO_REFUSAL_MESSAGES_KEY);
    if (!stored) return undefined;
    try {
      const msgs = JSON.parse(stored);
      return Array.isArray(msgs) && msgs.length ? msgs : undefined;
    } catch (e) {
      return undefined;
    }
  }
  /****************************
   * Called from the reloaded SPA application redirected URL component to get accessToken
   */
  public oauth2RedirectionLanding(): void {
    const authProviderId = sessionStorage.getItem("authProviderId");

    if (authProviderId) {
      this.loadProviderConfig(authProviderId).subscribe((authConfig) => {

        this.oauth2Service.oauth2RedirectLanding(authConfig, () => { this.onSuccessfullLogin(); }, (msgs) => { this.onUnsuccessfullLogin(msgs); });
      });
    }

  }
}