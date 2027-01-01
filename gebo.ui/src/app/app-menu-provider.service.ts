/**
 * This Source Code is subject to the terms of the 
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at 
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/  
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai 
 */

import { effect, Injectable, untracked } from '@angular/core';
import { ApplicationMenuProviderService, GEBO_AI_SETUP_HOME_PATH, GeboAISetupState, SetupStatus, SetupWizardService, geboAIApplySetupStateToMenuItem } from '@gebo.ai/reusable-ui';
import { UserInfo, GeboMcpServerUserControllerService, GeneratedUserApiKeyControllerService, ConfigMonsterControllerService, ConfigMonsterPipelineInfo } from '@gebo.ai/gebo-ai-rest-api';
import { MegaMenuItem, MenuItem } from '@openng/optimus-ui/api';
import { Observable, BehaviorSubject, forkJoin, of } from 'rxjs';
import { catchError, defaultIfEmpty, map, shareReplay } from 'rxjs/operators';
import { GEBO_AI_CONFIG_MONSTER_PATH, GeboAIConfigMonsterDockService, geboAIAdminSectionsMenuItems, geboAIConfigMonsterMenuItem, geboAIConfigMonsterPipelineMenuItemId } from '@gebo.ai/admin-ui';

const editMyProfileMenuItemId: string = "editMyProfileMenuItem";
const setupItemId: string = "setupMenuItem";
const adminItemId: string = "adminMenuItem";
const configMonsterItemId: string = "configMonsterMenuItem";
const humanInTheLoopItemId: string = "humanInTheLoopMenuItem";
const privilegedMenuIds: string[] = [setupItemId, adminItemId, configMonsterItemId];
// The interceptor of the platform hands a failed request on as a value, which the
// generated client drops: the request then ends with nothing and no error. The menu
// waits for every request it reads, so one that ends with nothing is read as failed.
/**
 * What an administrator finds under the "Human in the loop" entry: their own requests
 * and every user's. A user has their own ones only, opened by the entry itself.
 */
const administratorsHumanInTheLoopItems = (): MenuItem[][] => [[{
  id: "humanInTheLoopGroup", label: "Requests", items: [
    { icon: "pi pi-user", label: "Mine", routerLink: "ui/human-in-the-loop", id: "humanInTheLoopMineMenuItem" },
    { icon: "pi pi-users", label: "Of every user", routerLink: "ui/human-in-the-loop-admin", id: "humanInTheLoopAllMenuItem" }
  ]
}]];
const menuItemsProtos: MegaMenuItem[] = [
  { icon: "pi pi-comments", label: "Chat", routerLink: 'ui/chat', id: "chatMenuItem" },
  { icon: "pi pi-user-edit", label: "Human in the loop", routerLink: "ui/human-in-the-loop", id: humanInTheLoopItemId },
  { icon: "pi pi-bell", label: "Notifications", routerLink: "ui/notifications", id: "notificationsMenuItem" },
  { icon: "pi pi-wrench", label: "Setup", routerLink: GEBO_AI_SETUP_HOME_PATH, id: setupItemId },
  { icon: "pi pi-config-monster", label: "AI Solution Architects", routerLink: GEBO_AI_CONFIG_MONSTER_PATH, id: configMonsterItemId },
  { icon: "pi pi-cog", label: "Admin", routerLink: 'ui/admin', id: adminItemId },
  { icon: "pi pi-user", label: "edit profile", routerLink: "ui/currentProfile", id: editMyProfileMenuItemId },
  { icon: "pi pi-sign-out", label: "logout", routerLink: 'ui/logout', id: "logoutMenuItem" }
];

@Injectable({
  providedIn: 'root'
})
export class AppMenuProviderService extends ApplicationMenuProviderService {
  private menuItemsSubject = new BehaviorSubject<MegaMenuItem[]>([]);
  // The one status poll chain: a second start never spawns another one (every
  // 3-minute poll used to add a 1-second blink loop re-rendering the menubar,
  // which saturated the main thread of a page left open).
  private pollTimer?: ReturnType<typeof setTimeout>;
  private static readonly POLL_PERIOD_MS = 3 * 60 * 1000;
  private setupStatus?: SetupStatus;
  private setupState?: GeboAISetupState;
  private integrationsAllowed$: Observable<boolean> | null = null;
  // the config monster assistants, read once per administrator's login; undefined when unreadable
  private configMonsterPipelines$: Observable<ConfigMonsterPipelineInfo[] | undefined> | null = null;
  /** The Config Monster entry became active in this session and was not opened yet: it blinks. */
  private configMonsterActivated: boolean = false;

  constructor(
    private setupWizardService: SetupWizardService,
    private geboMcpServerUserControllerService: GeboMcpServerUserControllerService,
    private generatedUserApiKeyControllerService: GeneratedUserApiKeyControllerService,
    private configMonsterControllerService: ConfigMonsterControllerService,
    private configMonsterDockService: GeboAIConfigMonsterDockService
  ) {
    super();
    // the assistants the dock reads (again, while none is offered: they come with the chat
    // model they run on) are the ones of the Config Monster entry
    effect(() => {
      const pipelines = this.configMonsterDockService.pipelines();
      const opened = this.configMonsterDockService.mode() !== "iconified";
      untracked(() => this.showConfigMonsterPipelines(pipelines, opened));
    });
  }

  /**
   * Shows on the Config Monster entry the assistants read after the menu was made. An
   * entry that was greyed and gets its assistants has just become active: it blinks (a
   * CSS animation on its style) until the administrator opens the config monster.
   */
  private showConfigMonsterPipelines(pipelines: ConfigMonsterPipelineInfo[] | undefined, opened: boolean): void {
    const proto = menuItemsProtos.find(x => x.id === configMonsterItemId);
    const currentItems = this.menuItemsSubject.getValue();
    const index = currentItems.findIndex(x => x.id === configMonsterItemId);
    if (!pipelines || !proto || index === -1) return;
    const shown = (currentItems[index].items?.[0]?.[0]?.items ?? []).map(x => x.id).join();
    const same = shown === pipelines.map(x => geboAIConfigMonsterPipelineMenuItemId(x.pipelineId)).join();
    let activated = this.configMonsterActivated;
    if (currentItems[index].disabled === true && pipelines.length) {
      activated = true;
    }
    if (opened || !pipelines.length) {
      activated = false;
    }
    if (same && activated === this.configMonsterActivated) return;
    console.debug("[app-menu] the Config Monster entry shows " + pipelines.length + " assistants" + (activated ? ", just become active: it blinks" : ""));
    this.configMonsterActivated = activated;
    const items = [...currentItems];
    items[index] = geboAIConfigMonsterMenuItem(proto, pipelines, activated);
    this.configMonsterPipelines$ = of(pipelines);
    this.menuItemsSubject.next(items);
  }

  private checkIntegrationsAllowed(): Observable<boolean> {
    if (!this.integrationsAllowed$) {
      this.integrationsAllowed$ = forkJoin([
        this.geboMcpServerUserControllerService.getUsersCanAccessMcpServersList().pipe(catchError(() => of(false)), defaultIfEmpty(false)),
        this.generatedUserApiKeyControllerService.isUserGeneratedApiKeyGenerationAllowed().pipe(catchError(() => of(false)), defaultIfEmpty(false))
      ]).pipe(
        map(([mcpAllowed, apiKeyAllowed]) => mcpAllowed && apiKeyAllowed),
        shareReplay(1)
      );
    }
    return this.integrationsAllowed$;
  }

  private readConfigMonsterPipelines(): Observable<ConfigMonsterPipelineInfo[] | undefined> {
    if (!this.configMonsterPipelines$) {
      this.configMonsterPipelines$ = this.configMonsterControllerService.getConfigMonsterPipelines().pipe(
        map(pipelines => pipelines ?? []),
        catchError(error => {
          console.warn("[app-menu] the config monster assistants could not be read", error);
          return of(undefined);
        }),
        defaultIfEmpty(undefined),
        shareReplay(1)
      );
    }
    return this.configMonsterPipelines$;
  }

  public getMenuItems(userInfo?: UserInfo): Observable<MegaMenuItem[]> {
    if (!userInfo) {
      this.integrationsAllowed$ = null;
      this.configMonsterPipelines$ = null;
      this.configMonsterActivated = false;
      this.stopSetupStatePolling();
      this.menuItemsSubject.next([]);
      return this.menuItemsSubject.asObservable();
    }

    const isAdmin: boolean = userInfo.roles && userInfo.roles.find(c => c === 'ADMIN') ? true : false;

    forkJoin([this.checkIntegrationsAllowed(), isAdmin ? this.readConfigMonsterPipelines() : of(undefined)]).subscribe(([allowed, configMonsterPipelines]) => {
      const items: MegaMenuItem[] = [];
      const protos = [...menuItemsProtos];

      if (allowed) {
        const profileIndex = protos.findIndex(x => x.id === editMyProfileMenuItemId);
        const integrationsItem: MegaMenuItem = {
          icon: "pi pi-link",
          label: "Api Keys/MCP",
          routerLink: 'ui/user-integrations',
          id: "userIntegrationsMenuItem"
        };
        if (profileIndex !== -1) {
          protos.splice(profileIndex, 0, integrationsItem);
        } else {
          protos.push(integrationsItem);
        }
      }

      if (isAdmin === true) {
        protos.forEach(entry => {
          if (entry.id === humanInTheLoopItemId) {
            items.push({ ...entry, routerLink: undefined, items: administratorsHumanInTheLoopItems() });
          } else if (entry.id === setupItemId) {
            // the Setup entry opens a setup group, one route each (ui/setup/<groupId>): the
            // registered groups until the first status read shows the ones holding sections
            const setupItem: MegaMenuItem = { ...entry };
            geboAIApplySetupStateToMenuItem(setupItem, this.setupWizardService, this.setupState);
            items.push(setupItem);
          } else if (entry.id === adminItemId) {
            // the Admin entry opens a section of the administration area, one route each
            items.push({ ...entry, routerLink: undefined, items: geboAIAdminSectionsMenuItems() });
          } else if (entry.id === configMonsterItemId) {
            // one entry per config monster assistant, by its description; disabled with none
            items.push(geboAIConfigMonsterMenuItem(entry, configMonsterPipelines, this.configMonsterActivated));
          } else {
            items.push({ ...entry });
          }
        });
      } else {
        protos.forEach(entry => {
          if (!privilegedMenuIds.find(x => x === entry.id)) {
            items.push({ ...entry });
          }
        });
      }

      this.menuItemsSubject.next(items);

      if (isAdmin === true) {
        this.pollSetupState();
      }
    });

    return this.menuItemsSubject.asObservable();
  }


  /**
   * Shows the setup state on the Setup menu item, once per status change: only an
   * incomplete setup (a mandatory step missing) blinks red (a CSS animation, see
   * styles.scss: nothing re-renders the menubar every second). A complete setup
   * (all mandatory done, some optional missing) is shown like a full one: the item
   * carries no marker.
   */
  private showSetupState(): void {
    const currentItems = this.menuItemsSubject.getValue();
    const setupItem = currentItems.find(x => x.id === setupItemId);
    if (!setupItem) return;
    // the marker of the entry and the entries of its groups, each with its own status
    geboAIApplySetupStateToMenuItem(setupItem, this.setupWizardService, this.setupState);
    console.debug("[app-menu] the Setup item shows the setup status " + this.setupStatus);
    this.menuItemsSubject.next([...currentItems]);
  }

  private pollSetupState(): void {
    // a login or a user info refresh polls now; the 3-minute chain stays single
    if (this.pollTimer !== undefined) {
      clearTimeout(this.pollTimer);
      this.pollTimer = undefined;
    }
    this.setupWizardService.getSetupState().subscribe({
      next: (state) => {
        const status = state.status;
        this.setupState = state;
        if (status !== this.setupStatus) {
          console.info("[app-menu] setup status " + (this.setupStatus ?? "unknown") + " -> " + status);
        }
        this.setupStatus = status;
        this.showSetupState();
        if (status !== 'full') {
          this.pollTimer = setTimeout(() => {
            this.pollTimer = undefined;
            this.pollSetupState();
          }, AppMenuProviderService.POLL_PERIOD_MS);
        }
      },
      error: (error) => {
        console.warn("[app-menu] the setup status could not be read, polling again later", error);
        this.pollTimer = setTimeout(() => {
          this.pollTimer = undefined;
          this.pollSetupState();
        }, AppMenuProviderService.POLL_PERIOD_MS);
      }
    });
  }

  /** On logout: no poll survives the user. */
  private stopSetupStatePolling(): void {
    if (this.pollTimer !== undefined) {
      clearTimeout(this.pollTimer);
      this.pollTimer = undefined;
      console.debug("[app-menu] setup status polling stopped");
    }
    this.setupStatus = undefined;
    this.setupState = undefined;
  }
}
