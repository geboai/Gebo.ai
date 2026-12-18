/**
 * This Source Code is subject to the terms of the
 * Gebo.ai community version Mozilla Public License Version 2.0 (MPL-2.0) — With Data Protection Clauses
 * If a copy of the LICENCE was not distributed with this file, You can obtain one at
 * https://gebo.ai/gebo-ai-community-version-mozilla-public-license-version-2-0-mpl-2-0-with-data-protection-clauses/
 * and https://mozilla.org/MPL/2.0/.
 * Copyright (c) 2025+ Gebo.ai
 */

import { AfterViewInit, ChangeDetectionStrategy, ChangeDetectorRef, Component, ElementRef, EventEmitter, HostListener, Inject, InjectionToken, Input, OnChanges, OnDestroy, OnInit, Optional, Output, SimpleChanges, Type, ViewChild } from '@angular/core';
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

/**
 * A panel shown under a first level link of the side menu, as the chats under the
 * Chat entry: the application provides it with GEBO_AI_SIDE_MENU_PANEL, naming the
 * id of the menu item it goes under.
 */
export interface GeboAISideMenuPanel {
  menuItemId: string;
  component: Type<any>;
}

/** The panels of the side menu (multi provider), each under the menu item of its id. */
export const GEBO_AI_SIDE_MENU_PANEL = new InjectionToken<GeboAISideMenuPanel[]>('GEBO_AI_SIDE_MENU_PANEL');

/** A first level entry of the side menu: a link, a link with its panel, or a group that opens its sections. */
export interface GeboAISideMenuEntry {
  key: string;
  item: MegaMenuItem;
  sections?: GeboAISideMenuSection[];
  panel?: Type<any>;
}

/** Where the width the user gave the open menu is kept between visits. */
export const GEBO_AI_SIDE_MENU_WIDTH_KEY = 'gebo-ai.side-menu.width';
/** The narrowest the open menu can be dragged to, in pixels (its labels still fit). */
const SIDE_MENU_MIN_WIDTH = 224;
/** The widest the open menu can be dragged to: half the window, never more than this, in pixels. */
const SIDE_MENU_MAX_WIDTH = 560;
/** How much an arrow key moves the edge of the menu, in pixels. */
const SIDE_MENU_KEY_STEP = 16;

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
 * A link the application gave a panel (GEBO_AI_SIDE_MENU_PANEL) shows it under
 * itself, open while its screen is shown; shrunk to the icons, it opens beside the strip.
 * Open on a desktop, its right edge can be dragged (or moved with the arrow keys) to
 * change its width, which is kept in the local storage and given back at the next visit.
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
    '[class.gebo-side-menu-open]': 'mobile && open',
    '[class.gebo-side-menu-resizing]': 'resizing',
    '[style.width.px]': 'resizable ? width : null'
  }
})
export class GeboAISideMenuComponent implements OnInit, OnChanges, AfterViewInit, OnDestroy {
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
  /** The groups and panels open in the expanded menu, by key. */
  public expanded: Set<string> = new Set();
  /** The group open beside the icon strip, by key. */
  public flyoutKey?: string;
  public flyoutTop: number = 0;
  /** The width the user gave the open menu, in pixels; none means the default width. */
  public width?: number;
  /** The edge is being dragged. */
  public resizing: boolean = false;
  private dragStartX: number = 0;
  private dragStartWidth: number = 0;
  private currentPath: string = '';
  private routerSubscription?: Subscription;
  /**
   * An open panel (the chats under Chat) takes the height the other entries leave and
   * scrolls inside, so the menu shows one scrollbar. When that height is too short for
   * its list, the panel is laid out whole and the menu scrolls instead: one scrollbar again.
   */
  public panelFill: boolean = true;
  private fitFrame?: number;
  private fitTimer?: ReturnType<typeof setTimeout>;
  @ViewChild('menuScroll') private menuScroll?: ElementRef<HTMLElement>;

  constructor(private router: Router, private host: ElementRef<HTMLElement>, private changeDetector: ChangeDetectorRef,
    @Optional() @Inject(GEBO_AI_SIDE_MENU_PANEL) private panels?: GeboAISideMenuPanel[] | null) { }

  ngOnInit(): void {
    this.width = this.storedWidth();
    this.currentPath = this.pathOf(this.router.url);
    this.routerSubscription = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(e => {
      this.currentPath = this.pathOf((e as NavigationEnd).urlAfterRedirects);
      this.flyoutKey = undefined;
      this.expandActiveGroup();
      this.fitPanel();
    });
  }

  ngAfterViewInit(): void {
    this.fitPanel();
    // the panel fills its own content in a while (the start buttons, the chats)
    this.fitTimer = setTimeout(() => this.fitPanel(), 1500);
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['items']) {
      this.entries = (this.items ?? []).map((item, index) => this.entryOf(item, index));
      console.debug('[side-menu] ' + this.entries.length + ' entries, '
        + this.entries.filter(e => e.sections).length + ' of them groups, '
        + this.entries.filter(e => e.panel).length + ' with a panel');
      this.expandActiveGroup();
    }
    if (changes['collapsed'] || changes['mobile'] || changes['open']) {
      this.flyoutKey = undefined;
    }
    this.fitPanel();
  }

  ngOnDestroy(): void {
    this.routerSubscription?.unsubscribe();
    if (this.fitFrame !== undefined) cancelAnimationFrame(this.fitFrame);
    if (this.fitTimer !== undefined) clearTimeout(this.fitTimer);
  }

  /** The open panel fills the height left, unless the menu then overflows: see panelFill. */
  public fitPanel(): void {
    if (this.fitFrame !== undefined) cancelAnimationFrame(this.fitFrame);
    // measured in the next frame, before it is painted: never inside a check of this view
    this.fitFrame = requestAnimationFrame(() => {
      this.fitFrame = undefined;
      if (!this.entries.some(e => e.panel && this.expanded.has(e.key))) return;
      const scroll = this.menuScroll?.nativeElement;
      if (!scroll || !scroll.clientHeight) return;
      const wasFill = this.panelFill;
      const scrolledTo = scroll.scrollTop;
      if (!this.panelFill) {
        // try the panel filling the height again: the window may have grown
        this.panelFill = true;
        this.changeDetector.detectChanges();
      }
      const fill = scroll.scrollHeight <= scroll.clientHeight + 1;
      if (fill !== this.panelFill) {
        this.panelFill = fill;
        this.changeDetector.detectChanges();
      }
      if (!fill && !wasFill) {
        // still laid out whole: the menu stays where the user scrolled it
        scroll.scrollTop = scrolledTo;
      }
      if (fill !== wasFill) {
        console.debug('[side-menu] open panel ' + (fill ? 'fills the height left' : 'laid out whole, the menu scrolls')
          + ' (' + scroll.scrollHeight + 'px of ' + scroll.clientHeight + 'px)');
      }
    });
  }

  private pathOf(url: string): string {
    return (url ?? '').split(/[?#]/)[0].replace(/^\/+/, '');
  }

  private entryOf(item: MegaMenuItem, index: number): GeboAISideMenuEntry {
    const key = item.id ?? ('entry' + index);
    if (!item.items || !item.items.length) {
      const panel = item.id ? this.panels?.find(p => p.menuItemId === item.id) : undefined;
      return panel ? { key, item, panel: panel.component } : { key, item };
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

  /** The group holding the screen shown is open, so its link is in sight; so is the panel of the link shown. */
  private expandActiveGroup(): void {
    this.entries.filter(e => this.groupActive(e) || (e.panel && this.isActive(e.item))).forEach(e => this.expanded.add(e.key));
  }

  public toggleGroup(entry: GeboAISideMenuEntry): void {
    if (this.expanded.has(entry.key)) {
      this.expanded.delete(entry.key);
    } else {
      this.expanded.add(entry.key);
    }
    console.debug('[side-menu] group ' + entry.key + (this.expanded.has(entry.key) ? ' opened' : ' closed'));
    this.fitPanel();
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

  /** Only the open menu of a desktop changes its width. */
  public get resizable(): boolean {
    return !this.collapsed && !this.mobile;
  }

  /** The width shown now, in pixels. */
  public get shownWidth(): number {
    return Math.round(this.width ?? this.host.nativeElement.getBoundingClientRect().width);
  }

  public get maxWidth(): number {
    return Math.max(SIDE_MENU_MIN_WIDTH, Math.min(SIDE_MENU_MAX_WIDTH, Math.floor(window.innerWidth / 2)));
  }

  public get minWidth(): number {
    return SIDE_MENU_MIN_WIDTH;
  }

  private clampWidth(width: number): number {
    return Math.round(Math.min(this.maxWidth, Math.max(SIDE_MENU_MIN_WIDTH, width)));
  }

  /** The width kept from an earlier visit, if there is a valid one. */
  private storedWidth(): number | undefined {
    try {
      const kept = Number(localStorage.getItem(GEBO_AI_SIDE_MENU_WIDTH_KEY));
      if (Number.isFinite(kept) && kept > 0) {
        const width = this.clampWidth(kept);
        console.debug('[side-menu] width ' + width + 'px given back from the local storage');
        return width;
      }
    } catch (e) {
      console.debug('[side-menu] the local storage cannot be read', e);
    }
    return undefined;
  }

  private keepWidth(): void {
    try {
      if (this.width === undefined) {
        localStorage.removeItem(GEBO_AI_SIDE_MENU_WIDTH_KEY);
      } else {
        localStorage.setItem(GEBO_AI_SIDE_MENU_WIDTH_KEY, String(this.width));
      }
      console.debug('[side-menu] width ' + (this.width ?? 'default') + ' kept in the local storage');
    } catch (e) {
      console.debug('[side-menu] the local storage cannot be written', e);
    }
  }

  public startResize(event: PointerEvent): void {
    if (!this.resizable || event.button !== 0) return;
    event.preventDefault();
    (event.currentTarget as HTMLElement).setPointerCapture(event.pointerId);
    this.dragStartX = event.clientX;
    this.dragStartWidth = this.host.nativeElement.getBoundingClientRect().width;
    this.resizing = true;
  }

  public moveResize(event: PointerEvent): void {
    if (!this.resizing) return;
    this.width = this.clampWidth(this.dragStartWidth + event.clientX - this.dragStartX);
  }

  public endResize(event: PointerEvent): void {
    if (!this.resizing) return;
    this.resizing = false;
    (event.currentTarget as HTMLElement).releasePointerCapture?.(event.pointerId);
    this.keepWidth();
  }

  /** The arrow keys move the edge, Home and End take it to the narrowest and the widest. */
  public resizeByKey(event: KeyboardEvent): void {
    let width: number | undefined;
    switch (event.key) {
      case 'ArrowLeft': width = this.shownWidth - SIDE_MENU_KEY_STEP; break;
      case 'ArrowRight': width = this.shownWidth + SIDE_MENU_KEY_STEP; break;
      case 'Home': width = SIDE_MENU_MIN_WIDTH; break;
      case 'End': width = this.maxWidth; break;
      default: return;
    }
    event.preventDefault();
    this.width = this.clampWidth(width);
    this.keepWidth();
  }

  /** A double click gives the menu its default width back. */
  public resetWidth(): void {
    this.width = undefined;
    this.keepWidth();
  }

  @HostListener('window:resize')
  onWindowResize(): void {
    // a narrower window never leaves the menu wider than half of it
    if (this.width !== undefined && this.width > this.maxWidth) {
      this.width = this.maxWidth;
    }
    this.fitPanel();
  }

  /** What is shown in a panel can change its height (the choice of a profile, a search). */
  @HostListener('click')
  @HostListener('input')
  onPanelInteraction(): void {
    this.fitPanel();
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
