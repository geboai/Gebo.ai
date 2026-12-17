/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { ChangeDetectionStrategy, Component, ElementRef, EventEmitter, HostListener, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { MegaMenuItem, MenuItem } from '@openng/optimus-ui/api';
import { Subscription, filter } from 'rxjs';
import { fieldHostComponentName, GEBO_AI_FIELD_HOST, GEBO_AI_MODULE } from '../../controls/field-host-component-iface/field-host-component-iface';

/** One labelled block of links inside a group: a mega menu column's sub-group. */
export interface GeboAISideMenuSection {
  id?: string;
  label?: string;
  links: MenuItem[];
}

/** A first level entry of the side menu: a link, or a group that opens its sections. */
export interface GeboAISideMenuEntry {
  key: string;
  item: MegaMenuItem;
  sections?: GeboAISideMenuSection[];
}

/** The routerLink of a menu item as a path without the leading slash, if it has one. */
export function geboAIMenuItemPath(item: MenuItem | MegaMenuItem | undefined): string | undefined {
  const link = item?.routerLink;
  if (link === undefined || link === null) return undefined;
  const path = Array.isArray(link) ? link.join('/') : String(link);
  return path.replace(/^\/+/, '');
}

/**
 * The vertical menu of the desktop shell. It shows the menu the application's
 * ApplicationMenuProviderService builds, as it is: a first level entry with a link
 * opens its screen, one with items is a group that opens in place. The mega menu
 * columns of a group are flattened, each sub-group a section with its own heading.
 * Shrunk to its icons (the burger of the shell), a group opens beside the strip.
 */
@Component({
  selector: 'gebo-ai-side-menu',
  templateUrl: './gebo-ai-side-menu.component.html',
  styleUrls: ['./gebo-ai-side-menu.component.scss'],
  // the active link follows the router events, not only the inputs
  changeDetection: ChangeDetectionStrategy.Eager,
  standalone: false,
  providers: [
    { provide: GEBO_AI_MODULE, useValue: 'GeboUIArchitectureModule', multi: false },
    { provide: GEBO_AI_FIELD_HOST, useValue: fieldHostComponentName('GeboAISideMenuComponent'), multi: false }
  ],
  host: {
    '[class.gebo-side-menu-collapsed]': 'collapsed && !mobile',
    '[class.gebo-side-menu-mobile]': 'mobile',
    '[class.gebo-side-menu-open]': 'mobile && open'
  }
})
export class GeboAISideMenuComponent implements OnInit, OnChanges, OnDestroy {
  /** The entries to show, already without the ones the shell keeps in its top bar. */
  @Input() items: MegaMenuItem[] = [];
  /** Shrunk to its icons (desktop only). */
  @Input() collapsed: boolean = false;
  /** Phone width: the menu is a drawer over the page. */
  @Input() mobile: boolean = false;
  /** The drawer is open (phone width only). */
  @Input() open: boolean = false;
  /** A link was followed: the shell closes the drawer. */
  @Output() navigated: EventEmitter<MenuItem | MegaMenuItem> = new EventEmitter();

  public entries: GeboAISideMenuEntry[] = [];
  /** The groups open in the expanded menu, by key. */
  public expanded: Set<string> = new Set();
  /** The group open beside the icon strip, by key. */
  public flyoutKey?: string;
  public flyoutTop: number = 0;
  private currentPath: string = '';
  private routerSubscription?: Subscription;

  constructor(private router: Router, private host: ElementRef<HTMLElement>) { }

  ngOnInit(): void {
    this.currentPath = this.pathOf(this.router.url);
    this.routerSubscription = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(e => {
      this.currentPath = this.pathOf((e as NavigationEnd).urlAfterRedirects);
      this.flyoutKey = undefined;
      this.expandActiveGroup();
    });
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['items']) {
      this.entries = (this.items ?? []).map((item, index) => this.entryOf(item, index));
      console.debug('[side-menu] ' + this.entries.length + ' entries, '
        + this.entries.filter(e => e.sections).length + ' of them groups');
      this.expandActiveGroup();
    }
    if (changes['collapsed'] || changes['mobile'] || changes['open']) {
      this.flyoutKey = undefined;
    }
  }

  ngOnDestroy(): void {
    this.routerSubscription?.unsubscribe();
  }

  private pathOf(url: string): string {
    return (url ?? '').split(/[?#]/)[0].replace(/^\/+/, '');
  }

  private entryOf(item: MegaMenuItem, index: number): GeboAISideMenuEntry {
    const key = item.id ?? ('entry' + index);
    if (!item.items || !item.items.length) {
      return { key, item };
    }
    const sections: GeboAISideMenuSection[] = [];
    // a column holds sub-groups (label + links); a column entry without items is a link alone
    (item.items as (MenuItem | MegaMenuItem)[][]).flat().forEach(sub => {
      if (sub.items && sub.items.length) {
        sections.push({ id: sub.id, label: sub.label, links: (sub.items as MenuItem[]).flat() });
      } else if (sub.label) {
        const last = sections[sections.length - 1];
        if (last && !last.label) last.links.push(sub as MenuItem);
        else sections.push({ links: [sub as MenuItem] });
      }
    });
    return { key, item, sections };
  }

  public isActive(item: MenuItem | MegaMenuItem): boolean {
    const path = geboAIMenuItemPath(item);
    if (!path) return false;
    return this.currentPath === path || this.currentPath.startsWith(path + '/');
  }

  public groupActive(entry: GeboAISideMenuEntry): boolean {
    return !!entry.sections?.some(s => s.links.some(l => this.isActive(l)));
  }

  /** The group holding the screen shown is open, so its link is in sight. */
  private expandActiveGroup(): void {
    this.entries.filter(e => this.groupActive(e)).forEach(e => this.expanded.add(e.key));
  }

  public toggleGroup(entry: GeboAISideMenuEntry): void {
    if (this.expanded.has(entry.key)) {
      this.expanded.delete(entry.key);
    } else {
      this.expanded.add(entry.key);
    }
    console.debug('[side-menu] group ' + entry.key + (this.expanded.has(entry.key) ? ' opened' : ' closed'));
  }

  public toggleFlyout(entry: GeboAISideMenuEntry, event: Event): void {
    if (this.flyoutKey === entry.key) {
      this.flyoutKey = undefined;
      return;
    }
    const button = event.currentTarget as HTMLElement;
    const frame = this.host.nativeElement.getBoundingClientRect();
    this.flyoutTop = Math.max(0, button.getBoundingClientRect().top - frame.top - 8);
    this.flyoutKey = entry.key;
    console.debug('[side-menu] group ' + entry.key + ' opened beside the icons');
  }

  public get flyoutEntry(): GeboAISideMenuEntry | undefined {
    return this.flyoutKey ? this.entries.find(e => e.key === this.flyoutKey) : undefined;
  }

  /** A link with a command runs it; one with an url or routerLink is followed by the anchor itself. */
  public follow(item: MenuItem | MegaMenuItem, event: Event): void {
    if (item.command) {
      item.command({ originalEvent: event, item: item as any });
    }
    this.flyoutKey = undefined;
    console.debug('[side-menu] followed ' + (item.id ?? item.label));
    this.navigated.emit(item);
  }

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent): void {
    if (this.flyoutKey && !this.host.nativeElement.contains(event.target as Node)) {
      this.flyoutKey = undefined;
    }
  }

  @HostListener('keydown.escape')
  onEscape(): void {
    this.flyoutKey = undefined;
  }
}
