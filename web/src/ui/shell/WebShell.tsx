/**
 * Web desktop shell primitives — Phase 0.
 * Matches designs/web (sidebar + topbar + shared buttons/chips/icons).
 * Destination screens in later phases mount inside WebDestinationShell.
 */
import {
  useEffect,
  useState,
  type ButtonHTMLAttributes,
  type ReactNode,
} from "react";
import { WEB_E2E_IDS } from "../../e2e/webE2eIds";
import { t } from "../../i18n/strings";
import { formatCoins } from "../hudFormat";

export const WEB_SHELL_PHASE = 0;
export const WEB_SHELL_MARKER = "authored-web-shell-phase-0";

export type FsIconName =
  | "menu"
  | "back"
  | "close"
  | "bag"
  | "up"
  | "jobs"
  | "target"
  | "users"
  | "map"
  | "chart"
  | "book"
  | "box"
  | "sliders"
  | "anchor"
  | "fish"
  | "sun"
  | "star"
  | "logout"
  | "play"
  | "check"
  | "alert"
  | "clock"
  | "refresh"
  | "spark"
  | "boat"
  | "trend"
  | "pause"
  | "warehouse"
  | "photo"
  | "decor"
  | "help"
  | "cloud"
  | "store"
  | "chev"
  | "lock"
  | "flame"
  | "gift";

const ICON_PATHS: Record<FsIconName, string> = {
  menu: "M4 7h16M4 12h16M4 17h11",
  back: "M15 5l-7 7 7 7",
  close: "M6 6l12 12M18 6L6 18",
  bag: "M5.5 8h13l-1.2 12.2a1 1 0 0 1-1 .8H7.7a1 1 0 0 1-1-.8L5.5 8zM9 10V6.5a3 3 0 0 1 6 0V10",
  up: "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zM12 16.5v-9M8.3 11.2L12 7.5l3.7 3.7",
  jobs: "M5 4.5h14v16.5H5zM9 3.5h6v3H9zM8.8 12h6.4M8.8 16h4",
  target: "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zM12 7a5 5 0 1 0 0 10 5 5 0 0 0 0-10z",
  users: "M9 11a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7zM2.5 20c0-3.6 2.9-6.2 6.5-6.2s6.5 2.6 6.5 6.2M15.5 4.6a3.5 3.5 0 0 1 0 6.8M18 14.2c2.1.8 3.5 3 3.5 5.8",
  map: "M9 4L3.5 6v14L9 18l6 2 5.5-2V4L15 6 9 4zM9 4v14M15 6v14",
  chart: "M5 19v-7M11 19V6M17 19v-10M3 21h18",
  book: "M5 5.5A2.5 2.5 0 0 1 7.5 3H19v15H7.5A2.5 2.5 0 0 0 5 20.5v-15zM5 20.5A2.5 2.5 0 0 0 7.5 23H19v-5M9 7.5h6",
  box: "M3.5 7.5L12 3l8.5 4.5v9L12 21l-8.5-4.5v-9zM3.5 7.5L12 12l8.5-4.5M12 12v9",
  sliders: "M4 6h9M17 6h3M4 12h3M11 12h9M4 18h11M19 18h1",
  anchor: "M12 5a2 2 0 1 0 0.01 0M12 7v14M5 13H3a9 9 0 0 0 18 0h-2M8.5 10h7",
  fish: "M3 8.5l3 3.5-3 3.5M6 12c2-3.4 5-5 8-5 3.4 0 6 2.4 7 5-1 2.6-3.6 5-7 5-3 0-6-1.6-8-5z",
  sun: "M12 8a4 4 0 1 0 0 8 4 4 0 0 0 0-8zM12 2.5v2M12 19.5v2M2.5 12h2M19.5 12h2M5.3 5.3l1.4 1.4M17.3 17.3l1.4 1.4M5.3 18.7l1.4-1.4M17.3 6.7l1.4-1.4",
  star: "M12 3.5l2.6 5.4 5.9.8-4.3 4.1 1 5.8L12 16.8l-5.2 2.8 1-5.8-4.3-4.1 5.9-.8L12 3.5z",
  logout: "M14 4h4.5A1.5 1.5 0 0 1 20 5.5v13a1.5 1.5 0 0 1-1.5 1.5H14M9.5 8l-4 4 4 4M5.5 12H15",
  play: "M8 5l11 7-11 7V5z",
  check: "M5 12.5l4.5 4.5L19 7.5",
  alert: "M12 3.5l9.5 16.5h-19L12 3.5zM12 10v4.2M12 17.2v.1",
  clock: "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zM12 7.5V12l3 2",
  refresh: "M20 11.5A8 8 0 1 0 17.7 17M20 5v6.5h-6.5",
  spark: "M12 3.5l1.8 5 5 1.8-5 1.8-1.8 5-1.8-5-5-1.8 5-1.8 1.8-5z",
  boat: "M3 14.5h18l-2.2 5H5.2L3 14.5zM12 3.5v11M12 4.5l6 8h-6",
  trend: "M3 17l6-6 4 4 8-8M15 7h6v6",
  pause: "M7 5h3v14H7zM14 5h3v14h-3z",
  warehouse: "M3 9l9-5 9 5v11H3zM7 20v-6h10v6M7 14h10",
  photo: "M4 8h3l2-3h6l2 3h3v11H4zM12 17a4 4 0 1 0 0-8 4 4 0 0 0 0 8z",
  decor: "M12 3v4M12 7c-3 0-5 2-5 5h10c0-3-2-5-5-5zM9 12v3l3 6 3-6v-3",
  help: "M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18zM9.6 9.4a2.5 2.5 0 1 1 3.6 2.3c-.7.3-1.2 1-1.2 1.7v.6M12 17.2v.1",
  cloud: "M7 18.5a4.5 4.5 0 0 1-.6-9 6 6 0 0 1 11.5 1.6A3.8 3.8 0 0 1 17.5 18.5H7z",
  store: "M3.5 9.5L5.5 4h13l2 5.5M4.5 9.5V20h15V9.5M3.5 9.5h17M9.5 20v-5.5h5V20",
  chev: "M9 6l6 6-6 6",
  lock: "M8.5 10.5V8a3.5 3.5 0 0 1 7 0v2.5M5 10.5h14v10a2.5 2.5 0 0 1-2.5 2.5h-9A2.5 2.5 0 0 1 5 20.5v-10z",
  flame: "M12 3c.8 3.2 5 5 5 10a5 5 0 0 1-10 0c0-2.2 1.1-3.7 2.2-4.7.1 2 1 3.2 2.1 3.2-.3-3.1-.6-5.3.7-8.5z",
  gift: "M3.5 8h17v4H3.5zM5 12v8.5h14V12M12 8v12.5M12 8C10.5 4.5 6.5 4 6.5 6.5 6.5 8 9 8 12 8zm0 0c1.5-3.5 5.5-4 5.5-1.5C17.5 8 15 8 12 8z",
};

/** Map HudShell legacy icon ids → FsIconName. */
export function mapHudIcon(name: string): FsIconName {
  const aliases: Record<string, FsIconName> = {
    upgrades: "up",
    goals: "target",
    staff: "users",
    dash: "chart",
    coin: "star",
  };
  if (aliases[name]) return aliases[name];
  if (name in ICON_PATHS) return name as FsIconName;
  return "anchor";
}

export function FsIcon({
  name,
  size = 22,
  className,
}: {
  name: FsIconName | string;
  size?: number;
  className?: string;
}) {
  const resolved = mapHudIcon(name);
  return (
    <svg
      className={["fs-i", className].filter(Boolean).join(" ")}
      width={size}
      height={size}
      viewBox="0 0 24 24"
      aria-hidden="true"
      focusable="false"
    >
      <path d={ICON_PATHS[resolved]} />
    </svg>
  );
}

export function FsCoinIcon({ size = 15 }: { size?: number }) {
  return (
    <svg className="fs-coin" width={size} height={size} viewBox="0 0 20 20" aria-hidden="true">
      <circle cx="10" cy="10" r="9.2" fill="#E8AF4A" />
      <circle cx="10" cy="10" r="9.2" fill="none" stroke="#C88E2C" strokeWidth="1.2" />
      <circle cx="10" cy="10" r="6.2" fill="#F2C66C" />
      <path d="M6.3 10.2c1.3-1.8 3.3-2.3 5.1-1.4l1.6-1.2v4.8l-1.6-1.2c-1.8.9-3.8.4-5.1-1z" fill="#8A5A10" />
    </svg>
  );
}

export function FsBrandMark({ size = 44 }: { size?: number }) {
  return (
    <svg className="fs-brand-mark" width={size} height={size} viewBox="0 0 48 48" aria-hidden="true">
      <rect width="48" height="48" rx="14" fill="var(--teal)" />
      <g transform="translate(5,11) scale(.38)">
        <path d="M78 30 L99 13 Q94 30 99 47 Z" fill="#E8AF4A" />
        <path d="M8 30 C22 6 66 4 84 30 C66 56 22 54 8 30 Z" fill="#FFFFFF" />
        <circle cx="22" cy="26" r="4.5" fill="#153449" />
      </g>
    </svg>
  );
}

export type FsButtonStyle = "primary" | "gold" | "soft" | "ghost";

export function FsButton({
  label,
  style = "primary",
  large = false,
  leading,
  className,
  ...rest
}: {
  label: string;
  style?: FsButtonStyle;
  large?: boolean;
  leading?: ReactNode;
} & ButtonHTMLAttributes<HTMLButtonElement>) {
  return (
    <button
      type="button"
      className={["fs-btn", style, large ? "lg" : "", className].filter(Boolean).join(" ")}
      {...rest}
    >
      {leading}
      {label}
    </button>
  );
}

export type FsChipTone = "teal" | "gold" | "coral" | "leaf" | "mute";

export function FsChip({
  label,
  tone = "leaf",
  leading,
}: {
  label: string;
  tone?: FsChipTone;
  leading?: ReactNode;
}) {
  return (
    <span className={`fs-chip ${tone}`}>
      {leading}
      {label}
    </span>
  );
}

export function FsIconButton({
  label,
  onClick,
  badge,
  children,
  ...rest
}: {
  label: string;
  onClick: () => void;
  badge?: boolean;
  children: ReactNode;
} & Omit<ButtonHTMLAttributes<HTMLButtonElement>, "children" | "onClick">) {
  return (
    <button type="button" className="fs-iconbtn" aria-label={label} onClick={onClick} {...rest}>
      {children}
      {badge ? <span className="fs-dot" aria-hidden="true" /> : null}
    </button>
  );
}

export type WebShellDestination =
  | "harbor"
  | "bag"
  | "upgrades"
  | "jobs"
  | "goals"
  | "staff"
  | "map"
  | "ledger"
  | "species"
  | "warehouse"
  | "settings"
  | "pause"
  | "station"
  | "offline";

export interface WebNavLink {
  id: WebShellDestination | string;
  label: string;
  icon: FsIconName;
  active?: boolean;
  badge?: number | string;
  trailing?: string;
  testId?: string;
  onClick: () => void;
}

export interface WebSideNavProps {
  stallName: string;
  harborName: string;
  day: number;
  coins: number;
  reputationLabel: string;
  speciesDiscovered: number;
  playLinks: WebNavLink[];
  businessLinks: WebNavLink[];
  collectionLinks: WebNavLink[];
  onSettings: () => void;
  onSaveExit: () => void;
}

function NavLinkRow({ link }: { link: WebNavLink }) {
  return (
    <button
      type="button"
      className={["fs-nav-link", link.active ? "on" : ""].filter(Boolean).join(" ")}
      data-testid={link.testId}
      onClick={link.onClick}
    >
      <FsIcon name={link.icon} size={20} />
      {link.label}
      {link.badge != null && link.badge !== "" ? (
        <span className="fs-r">
          <span className="fs-badge teal">{link.badge}</span>
        </span>
      ) : link.trailing ? (
        <span className="fs-r txt">{link.trailing}</span>
      ) : null}
    </button>
  );
}

export function WebSideNav({
  stallName,
  harborName,
  day,
  coins,
  reputationLabel,
  speciesDiscovered,
  playLinks,
  businessLinks,
  collectionLinks,
  onSettings,
  onSaveExit,
}: WebSideNavProps) {
  return (
    <aside className="fs-side" aria-label={t("nav.menu")}>
      <div className="fs-dh">
        <FsBrandMark />
        <div>
          <div className="fs-n">{stallName}</div>
          <div className="fs-p">
            {t("menu.dayMeta", { harbor: harborName, day })}
          </div>
        </div>
      </div>
      <div className="fs-stats">
        <div>
          <b>
            <FsCoinIcon />
            <span className="num">{formatCoins(coins)}</span>
          </b>
          <span>{t("hud.coins")}</span>
        </div>
        <div>
          <b style={{ color: "var(--gold-ink)" }}>
            <FsIcon name="star" size={13} className="xs" /> {reputationLabel}
          </b>
          <span>{t("menu.reputation")}</span>
        </div>
        <div>
          <b>
            <FsIcon name="fish" size={13} className="xs" /> {speciesDiscovered}
          </b>
          <span>{t("menu.species")}</span>
        </div>
      </div>
      <nav>
        <div className="fs-grp">{t("menu.play")}</div>
        {playLinks.map((link) => (
          <NavLinkRow key={link.id} link={link} />
        ))}
        <div className="fs-grp">{t("menu.business")}</div>
        {businessLinks.map((link) => (
          <NavLinkRow key={link.id} link={link} />
        ))}
        <div className="fs-grp">{t("menu.collection")}</div>
        {collectionLinks.map((link) => (
          <NavLinkRow key={link.id} link={link} />
        ))}
      </nav>
      <div className="fs-foot">
        <button type="button" onClick={onSettings}>
          <FsIcon name="sliders" size={16} className="sm" />
          {t("nav.settings")}
        </button>
        <button type="button" onClick={onSaveExit}>
          <FsIcon name="logout" size={16} className="sm" />
          {t("menu.saveExit")}
        </button>
      </div>
    </aside>
  );
}

export interface WebTopBarProps {
  title: string;
  crumbLabel?: string;
  coins: number;
  weatherLabel?: string;
  menuBadge?: boolean;
  onToggleNav: () => void;
  onBack: () => void;
  onHarbor?: () => void;
}

export function WebTopBar({
  title,
  crumbLabel,
  coins,
  weatherLabel,
  menuBadge,
  onToggleNav,
  onBack,
  onHarbor,
}: WebTopBarProps) {
  return (
    <header className="fs-topbar">
      <FsIconButton
        label={t("nav.menu")}
        onClick={onToggleNav}
        badge={menuBadge}
        data-testid={WEB_E2E_IDS.NAV_MENU}
      >
        <FsIcon name="menu" size={20} />
      </FsIconButton>
      <FsIconButton label={t("common.back")} onClick={onBack}>
        <FsIcon name="back" size={20} />
      </FsIconButton>
      <span className="fs-vr" aria-hidden="true" />
      <div className="fs-ttl">
        <h1>{title}</h1>
        <div className="fs-crumb">
          <button type="button" onClick={onHarbor ?? onBack}>
            {t("nav.harbor")}
          </button>
          {" / "}
          {crumbLabel ?? title}
        </div>
      </div>
      <div className="fs-right">
        {weatherLabel ? (
          <span className="fs-pillw soft">
            <FsIcon name="sun" size={18} />
            {weatherLabel}
          </span>
        ) : null}
        <span className="fs-pillw">
          <FsCoinIcon size={20} />
          <span className="num">{formatCoins(coins)}</span>
        </span>
      </div>
    </header>
  );
}

export interface WebAppShellProps {
  navCollapsed?: boolean;
  navOpenMobile?: boolean;
  side: ReactNode;
  topbar: ReactNode;
  children: ReactNode;
  className?: string;
}

export function WebAppShell({
  navCollapsed = false,
  navOpenMobile = false,
  side,
  topbar,
  children,
  className,
}: WebAppShellProps) {
  return (
    <div
      className={[
        "fs-shell-root",
        className,
      ].filter(Boolean).join(" ")}
      data-web-shell-phase={WEB_SHELL_PHASE}
      data-web-shell-marker={WEB_SHELL_MARKER}
    >
      <div
        className={[
          "fs-app",
          navCollapsed ? "nav-collapsed" : "",
          navOpenMobile ? "nav-open" : "",
        ].filter(Boolean).join(" ")}
      >
        {side}
        <div className="fs-main">
          {topbar}
          <div className="fs-content">{children}</div>
        </div>
      </div>
    </div>
  );
}

export interface WebDestinationShellProps {
  destination: WebShellDestination;
  title: string;
  coins: number;
  stallName: string;
  harborName: string;
  day: number;
  reputationLabel: string;
  speciesDiscovered: number;
  weatherLabel?: string;
  playLinks: WebNavLink[];
  businessLinks: WebNavLink[];
  collectionLinks: WebNavLink[];
  onBack: () => void;
  onSettings: () => void;
  onSaveExit: () => void;
  children: ReactNode;
}

export function WebDestinationShell({
  destination,
  title,
  coins,
  stallName,
  harborName,
  day,
  reputationLabel,
  speciesDiscovered,
  weatherLabel,
  playLinks,
  businessLinks,
  collectionLinks,
  onBack,
  onSettings,
  onSaveExit,
  children,
}: WebDestinationShellProps) {
  const [navCollapsed, setNavCollapsed] = useState(false);
  const [navOpenMobile, setNavOpenMobile] = useState(false);

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        e.stopPropagation();
        onBack();
      }
    };
    window.addEventListener("keydown", onKey, true);
    return () => window.removeEventListener("keydown", onKey, true);
  }, [onBack]);

  return (
    <WebAppShell
      navCollapsed={navCollapsed}
      navOpenMobile={navOpenMobile}
      side={
        <WebSideNav
          stallName={stallName}
          harborName={harborName}
          day={day}
          coins={coins}
          reputationLabel={reputationLabel}
          speciesDiscovered={speciesDiscovered}
          playLinks={markActive(playLinks, destination)}
          businessLinks={markActive(businessLinks, destination)}
          collectionLinks={markActive(collectionLinks, destination)}
          onSettings={onSettings}
          onSaveExit={onSaveExit}
        />
      }
      topbar={
        <WebTopBar
          title={title}
          coins={coins}
          weatherLabel={weatherLabel}
          onToggleNav={() => {
            setNavCollapsed((c) => !c);
            setNavOpenMobile((o) => !o);
          }}
          onBack={onBack}
        />
      }
    >
      {children}
    </WebAppShell>
  );
}

function markActive(links: WebNavLink[], destination: WebShellDestination): WebNavLink[] {
  return links.map((l) => ({ ...l, active: l.id === destination }));
}

/** Destination breadcrumb helper used by later phases + tests. */
export function webShellBreadcrumb(destination: WebShellDestination, title: string): string {
  return `Harbor / ${title || destination}`;
}

/** True when a destination should use the desktop sidebar shell (not Harbor overlay). */
export function usesDesktopShell(destination: WebShellDestination): boolean {
  return destination !== "harbor";
}

export function destinationTitleKey(destination: WebShellDestination): string {
  const keys: Record<WebShellDestination, string> = {
    harbor: "nav.harbor",
    bag: "menu.bagBait",
    upgrades: "panels.upgrades",
    jobs: "jobs.title",
    goals: "goals.title",
    staff: "staff.title",
    map: "map.title",
    ledger: "nav.ledger",
    species: "nav.speciesBook",
    warehouse: "nav.warehouse",
    settings: "settings.title",
    pause: "pause.title",
    station: "station.titleFallback",
    offline: "offline.title",
  };
  return keys[destination];
}

/** Harbor HUD helpers (Phase 2). */
export function harborReputationLabel(harborRating: number): string {
  const n = Number.isFinite(harborRating) ? harborRating : 0;
  return n % 1 === 0 ? n.toFixed(1) : (Math.round(n * 10) / 10).toFixed(1);
}

export function dayWeatherLabel(dayPartName: string, weatherName: string, tidePhaseName: string): string {
  const clock = dayPartName || weatherName;
  return tidePhaseName ? `${clock} · ${tidePhaseName}` : clock;
}
