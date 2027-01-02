/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { Component, HostListener, Inject, Input, OnDestroy, OnInit, Optional, ChangeDetectionStrategy, Type } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { UserInfo } from '@gebo.ai/gebo-ai-rest-api';
import { MegaMenuItem } from '@openng/optimus-ui/api';
import { LoginService } from '../../infrastructure/login/login.service';
import { Optimus } from '@openng/optimus-ui/config';
import { Subscription, filter } from 'rxjs';
import { GeboAITranslationService } from '../../controls/field-translation-container/gebo-translation.service';
import { getAuth, resetAuth, saveAuth } from '../../infrastructure/gebo-credentials';
import { ApplicationMenuProviderService } from './application-menu-provider.service';
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from '../../controls/field-host-component-iface/field-host-component-iface';
import { geboAIMenuItemPath } from './gebo-ai-side-menu.component';
import { GEBO_AI_DESKTOP_DOCK, GeboAIDesktopDockService } from './gebo-ai-desktop-dock';
import { GeboAINightModeService } from './gebo-ai-night-mode.service';

/** The menu entries the shell shows in its top bar, next to the language, and not in the side menu. */
const PROFILE_MENU_ITEM_ID: string = "editMyProfileMenuItem";
const LOGOUT_MENU_ITEM_ID: string = "logoutMenuItem";
const PROFILE_MENU_ITEM_PATH: string = "ui/currentProfile";
const LOGOUT_MENU_ITEM_PATH: string = "ui/logout";
/** Phone width (the 48rem breakpoint of the shell): the side menu becomes a drawer. */
const MOBILE_MEDIA_QUERY: string = "(max-width: 48rem)";
const MENU_COLLAPSED_STORAGE_KEY: string = "gebo-ai-side-menu-collapsed";

@Component({
  selector: 'gebo-ai-desktop',
  templateUrl: './gebo-ai-desktop.component.html',
  styleUrls: ['./gebo-ai-desktop.component.scss'],
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: false,
  providers: [
    { provide: GEBO_AI_MODULE, useValue: 'GeboUIArchitectureModule', multi: false },
    { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName('GeboAIDesktopComponent'), multi: false }
  ]
})
export class GeboAIDesktopComponent implements OnInit, OnDestroy {
  @Input() version: string = '';
  public userLogged: boolean = false;
  public userInfo?: UserInfo;
  public menuItems: MegaMenuItem[] = [];
  /** The menu of the provider without the profile and logout entries, which sit in the top bar. */
  public sideMenuItems: MegaMenuItem[] = [];
  public profileItem?: MegaMenuItem;
  public logoutItem?: MegaMenuItem;
  /** Desktop: the side menu shrunk to its icons, remembered in this browser. */
  public menuCollapsed: boolean = false;
  /** Phone width: the side menu is a drawer, closed until the burger opens it. */
  public mobile: boolean = false;
  public drawerOpen: boolean = false;
  private mobileQuery?: MediaQueryList;
  private readonly onMobileChange = (e: MediaQueryListEvent | MediaQueryList) => {
    this.mobile = e.matches;
    this.drawerOpen = false;
    console.debug("[desktop] phone width " + this.mobile);
  };
  private routerSubscription?: Subscription;
  private subscription?: Subscription;
  private bodyClassObserver?: MutationObserver;
  private scrollLockSweepScheduled: boolean = false;

  constructor(
    private optimusConfig: Optimus,
    private loginService: LoginService,
    private geboTranslationService: GeboAITranslationService,
    private router: Router,
    /** How the dock is laid out, as its component says. */
    public dock: GeboAIDesktopDockService,
    public nightMode: GeboAINightModeService,
    @Optional() private applicationMenuProviderService?: ApplicationMenuProviderService,
    /** The component kept over the routed pages, when the application provides one. */
    @Optional() @Inject(GEBO_AI_DESKTOP_DOCK) public dockComponent?: Type<any> | null
  ) {
    this.loginService.authDataSubject.subscribe({
      next: (securityHedaerData) => {
        console.log("Auth refresh");
        if (!securityHedaerData) {
          resetAuth();
        } else {
          saveAuth(securityHedaerData);
        }
      }
    });
  }

  /**
   * Guards against a leaked body scroll-lock. A modal p-dialog adds `p-overflow-hidden` to the
   * document body (freezing page scroll) and only removes it through its leave animation - but
   * several of ours are torn down via structural directives / dynamic component destruction, so
   * that cleanup never runs and the lock stays stuck, killing vertical scroll on every screen.
   *
   * We watch the body class and, whenever the lock is present while no modal dialog is actually
   * open (Optimus UI marks the open ones with data-p-scrollblocker-active), drop it. The check is
   * deferred a little so a genuine modal opening - which sets that marker in the same render tick
   * as the class - is never unlocked from under it.
   */
  private installBodyScrollLockGuard(): void {
    if (typeof document === "undefined" || typeof MutationObserver === "undefined") {
      return;
    }
    this.bodyClassObserver = new MutationObserver(() => this.scheduleScrollLockSweep());
    this.bodyClassObserver.observe(document.body, { attributes: true, attributeFilter: ["class"] });
    this.scheduleScrollLockSweep();
  }

  private scheduleScrollLockSweep(): void {
    if (this.scrollLockSweepScheduled) {
      return;
    }
    this.scrollLockSweepScheduled = true;
    setTimeout(() => {
      this.scrollLockSweepScheduled = false;
      if (document.body.classList.contains("p-overflow-hidden")
        && document.querySelectorAll('[data-p-scrollblocker-active="true"]').length === 0) {
        document.body.classList.remove("p-overflow-hidden");
        document.body.style.removeProperty("--scrollbar-width");
      }
    }, 120);
  }

  ngOnDestroy(): void {
    this.bodyClassObserver?.disconnect();
    this.mobileQuery?.removeEventListener("change", this.onMobileChange);
    this.routerSubscription?.unsubscribe();
  }

  /** Splits the menu of the provider: profile and logout go to the top bar, the rest to the side menu. */
  private set menu(items: MegaMenuItem[]) {
    this.menuItems = items ?? [];
    const isProfile = (x: MegaMenuItem) => x.id === PROFILE_MENU_ITEM_ID || geboAIMenuItemPath(x) === PROFILE_MENU_ITEM_PATH;
    const isLogout = (x: MegaMenuItem) => x.id === LOGOUT_MENU_ITEM_ID || geboAIMenuItemPath(x) === LOGOUT_MENU_ITEM_PATH;
    this.profileItem = this.menuItems.find(isProfile);
    this.logoutItem = this.menuItems.find(isLogout);
    this.sideMenuItems = this.menuItems.filter(x => !isProfile(x) && !isLogout(x));
    console.debug("[desktop] menu of " + this.menuItems.length + " entries, " + this.sideMenuItems.length + " in the side menu");
  }

  /** True when the dock takes the place of the routed page: maximized, or open on a phone, where a window over the page has no room. */
  public get dockCoversPage(): boolean {
    const mode = this.dock.mode();
    return !!this.dockComponent && this.userLogged && (mode === "maximized" || (this.mobile && mode === "open"));
  }

  /** The inputs the shell gives the docked component. */
  public get dockInputs(): Record<string, unknown> {
    return { userInfo: this.userInfo, mobile: this.mobile };
  }

  /** True when the side menu shows its labels (desktop) or the drawer is open (phone). */
  public get menuShown(): boolean {
    return this.mobile ? this.drawerOpen : !this.menuCollapsed;
  }

  public toggleMenu(): void {
    if (this.mobile) {
      this.drawerOpen = !this.drawerOpen;
      console.debug("[desktop] side menu drawer " + (this.drawerOpen ? "opened" : "closed"));
      return;
    }
    this.menuCollapsed = !this.menuCollapsed;
    try {
      localStorage.setItem(MENU_COLLAPSED_STORAGE_KEY, String(this.menuCollapsed));
    } catch (e) {
      console.debug("[desktop] the side menu state cannot be remembered", e);
    }
    console.debug("[desktop] side menu " + (this.menuCollapsed ? "shrunk to its icons" : "open"));
  }

  public closeDrawer(): void {
    this.drawerOpen = false;
  }

  public onNavigated(): void {
    if (this.mobile) {
      this.drawerOpen = false;
    }
  }

  @HostListener("keydown.escape")
  onEscape(): void {
    if (this.mobile && this.drawerOpen) {
      this.drawerOpen = false;
    }
  }

  private installSideMenuState(): void {
    try {
      this.menuCollapsed = localStorage.getItem(MENU_COLLAPSED_STORAGE_KEY) === "true";
    } catch (e) {
      this.menuCollapsed = false;
    }
    if (typeof window !== "undefined" && window.matchMedia) {
      this.mobileQuery = window.matchMedia(MOBILE_MEDIA_QUERY);
      this.onMobileChange(this.mobileQuery);
      this.mobileQuery.addEventListener("change", this.onMobileChange);
    }
    this.routerSubscription = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(() => this.drawerOpen = false);
  }

  private loadUserAndMenu(): void {
    this.loginService.loadUserProfile().subscribe(x => {
      this.userLogged = (x && !(x instanceof HttpErrorResponse) && x.username) ? true : false;
      this.userInfo = this.userLogged ? x : undefined;

      if (this.userLogged) {
        if (this.subscription) {
          this.subscription.unsubscribe();
          this.subscription = undefined;
        }

        if (this.applicationMenuProviderService) {
          this.subscription = this.applicationMenuProviderService.getMenuItems(this.userInfo).subscribe(items => {
            this.menu = items;
            // Translate menu items
            this.geboTranslationService.translateMegaMenuItems("AppModule", "AppComponent", this.menuItems).subscribe({
              next: (translated) => {
                if (translated) {
                  // new items: the translation changes the labels in place, and the menubar keeps
                  // showing the English labels of the same objects (a user's menu is never
                  // emitted again, unlike the admin's setup status refresh)
                  this.menu = translated.map(item => ({ ...item }));
                }
              }
            });
          });
        }
      } else {
        this.menu = [];
      }
    });
  }

  ngOnInit() {
    this.optimusConfig.ripple.set(true);
    this.installBodyScrollLockGuard();
    this.installSideMenuState();

    if (!this.loginService.isOauth2LandingPage()) {
      this.loginService.logged.subscribe(user => {
        this.userLogged = user ? true : false;
        if (this.userLogged) {
          this.loadUserAndMenu();
        } else {
          this.menu = [];
          this.userInfo = undefined;
        }
      });
      // Without credentials there is nobody to ask about: the question only earned a
      // 401, a wasted round trip on every anonymous page. Logging in emits on the
      // subscription above, which loads the user and the menu then.
      if (getAuth()) {
        this.loadUserAndMenu();
      } else {
        this.menu = [];
      }
    }
    this.loginService.loginActivated.subscribe({
      next: (activated) => {
        this.menu = [];
        this.userLogged = false;
        this.userInfo = undefined;
      }
    });
  }
}
