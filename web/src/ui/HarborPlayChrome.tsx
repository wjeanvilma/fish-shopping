/**
 * Phase 2 — Harbor play HUD matching designs/web/02-harbor.html.
 */
import { useEffect, useState } from "react";
import type { ContextCard, ObjectiveView, SimView, StationView } from "../engine";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { statusShapeFor, statusShapeGlyph } from "../presenters/accessibility";
import { formatCoins } from "./hudFormat";
import { FsCoinIcon, FsIcon, dayWeatherLabel, harborReputationLabel } from "./shell";

export const WEB_HARBOR_PHASE = 2;
export const WEB_HARBOR_MARKER = "authored-web-harbor-phase-2";

export function HarborTopLeft({
  coins,
  harborRating,
  menuBadge,
  onMenu,
}: {
  coins: number;
  harborRating: number;
  menuBadge?: boolean;
  onMenu: () => void;
}) {
  const [gain, setGain] = useState<number | null>(null);
  const [prevCoins, setPrevCoins] = useState(coins);
  useEffect(() => {
    const delta = coins - prevCoins;
    setPrevCoins(coins);
    if (delta <= 0) return undefined;
    setGain(delta);
    const id = window.setTimeout(() => setGain(null), 2500);
    return () => window.clearTimeout(id);
    // eslint-disable-next-line react-hooks/exhaustive-deps -- only react to coin ticks
  }, [coins]);

  return (
    <div className="fs-hud-tl">
      <div className="fs-hud-row1">
        <button
          type="button"
          className="fs-iconbtn"
          aria-label={t("nav.menu")}
          data-testid={WEB_E2E_IDS.NAV_MENU}
          onClick={onMenu}
        >
          <FsIcon name="menu" size={20} />
          {menuBadge ? <span className="fs-dot" aria-hidden="true" /> : null}
        </button>
        <span className="fs-hud-pill" aria-live="polite">
          <FsCoinIcon size={22} />
          <span className="num">{formatCoins(coins)}</span>
          {gain != null ? <span className="fs-hud-gain">+{formatCoins(gain)}</span> : null}
        </span>
        <span className="fs-hud-pill fs-hud-rep" title={t("hud.reputation")}>
          <FsIcon name="star" size={16} className="sm" />
          {harborReputationLabel(harborRating)}
        </span>
      </div>
    </div>
  );
}

export function HarborObjectiveCard({
  objective,
  frictionNudge,
  onOpenGoals,
}: {
  objective: ObjectiveView;
  frictionNudge?: string | null;
  onOpenGoals: () => void;
}) {
  const progress = parseObjectiveProgress(objective.detail);
  return (
    <button
      type="button"
      className="fs-hud-objective"
      onClick={onOpenGoals}
      aria-label={`${objective.eyebrow}: ${objective.text}`}
    >
      <span className="fs-hud-objective-ico">
        <FsIcon name="target" size={22} />
      </span>
      <span className="fs-hud-objective-body">
        <span className="fs-hud-objective-t">{objective.text}</span>
        {objective.eyebrow || frictionNudge ? (
          <span className="fs-hud-objective-s">
            {objective.eyebrow}
            {frictionNudge ? ` · ${frictionNudge}` : ""}
          </span>
        ) : null}
        {progress ? (
          <span className="fs-bar thin fs-hud-objective-bar" aria-hidden="true">
            <i style={{ width: `${progress.pct}%` }} />
          </span>
        ) : null}
      </span>
      {progress ? <span className="fs-hud-objective-count">{progress.label}</span> : null}
    </button>
  );
}

export function HarborTopRight({
  dayPartName,
  weatherName,
  tidePhaseName,
  harborName,
  onMap,
}: {
  dayPartName: string;
  weatherName: string;
  tidePhaseName: string;
  harborName: string;
  onMap: () => void;
}) {
  return (
    <div className="fs-hud-tr">
      <span className="fs-hud-pill soft">
        <FsIcon name="sun" size={16} className="sm" />
        {dayWeatherLabel(dayPartName, weatherName, tidePhaseName)}
      </span>
      <button
        type="button"
        className="fs-hud-pill soft"
        data-testid={WEB_E2E_IDS.NAV_MAP}
        onClick={onMap}
        aria-label={t("nav.map")}
      >
        <FsIcon name="map" size={16} className="sm" />
        {harborName}
      </button>
    </div>
  );
}

export function HarborQuickDock({
  bagUsed,
  bagCap,
  jobsBadge,
  goalsBadge,
  upgradesBadge,
  controlsHelp,
  toolbarLabel,
  onBag,
  onJobs,
  onGoals,
  onLedger,
  onUpgrades,
}: {
  bagUsed: number;
  bagCap: number;
  jobsBadge: number;
  goalsBadge: number;
  upgradesBadge: number;
  controlsHelp?: string;
  toolbarLabel?: string;
  onBag: () => void;
  onJobs: () => void;
  onGoals: () => void;
  onLedger: () => void;
  onUpgrades: () => void;
}) {
  return (
    <nav
      className="fs-hud-dock"
      aria-label={toolbarLabel ?? t("hud.toolbar")}
      title={controlsHelp}
      data-testid={WEB_E2E_IDS.HUD_TOOLBAR}
    >
      <button type="button" data-testid={WEB_E2E_IDS.NAV_BAG} onClick={onBag}>
        <FsIcon name="bag" size={20} />
        {t("nav.bag")}
        <span className="fs-chip mute">{bagUsed}/{bagCap}</span>
      </button>
      <button type="button" data-testid={WEB_E2E_IDS.NAV_JOBS} onClick={onJobs}>
        <FsIcon name="jobs" size={20} />
        {t("nav.jobs")}
        {jobsBadge > 0 ? <span className="fs-badge teal">{jobsBadge}</span> : null}
      </button>
      <button type="button" data-testid={WEB_E2E_IDS.NAV_GOALS} onClick={onGoals}>
        <FsIcon name="target" size={20} />
        {t("nav.goals")}
        {goalsBadge > 0 ? <span className="fs-badge">{goalsBadge}</span> : null}
      </button>
      <button type="button" data-testid={WEB_E2E_IDS.NAV_DASH} onClick={onLedger}>
        <FsIcon name="chart" size={20} />
        {t("nav.ledger")}
      </button>
      <button type="button" className="main" data-testid={WEB_E2E_IDS.NAV_UPGRADES} onClick={onUpgrades}>
        <FsIcon name="up" size={20} />
        {t("nav.upgrades")}
        {upgradesBadge > 0 ? <span className="fs-badge">{upgradesBadge}</span> : null}
        <kbd>U</kbd>
      </button>
    </nav>
  );
}

export function HarborKeysHint({
  side,
  title,
}: {
  side: "left" | "right";
  title?: string;
}) {
  return (
    <div className={`fs-hud-hint fs-hud-hint-${side}`} title={title}>
      <kbd>W</kbd>
      <kbd>A</kbd>
      <kbd>S</kbd>
      <kbd>D</kbd>
      {t("hud.keysMoveShort")}
    </div>
  );
}

export function HarborContextAction({
  card,
  stations,
  customersWaiting,
  shapeCues,
  onOpen,
  onCycleRecipe,
}: {
  card: ContextCard;
  stations: StationView[];
  customersWaiting: number;
  shapeCues: boolean;
  onOpen: () => void;
  onCycleRecipe?: () => void;
}) {
  const station = card.stationId ? stations.find((s) => s.stationId === card.stationId) : undefined;
  const shape = station && shapeCues ? statusShapeGlyph(statusShapeFor(station.status)) : null;
  const serveLike = /serve|counter|customer/i.test(card.title) || customersWaiting > 0;
  const label = serveLike ? t("hud.serve") : card.title;
  return (
    <div className="fs-hud-act">
      {customersWaiting > 0 ? (
        <span className="fs-hud-wait">{t("hud.waitingCount", { count: customersWaiting })}</span>
      ) : null}
      <button type="button" className="fs-hud-act-btn" onClick={onOpen} aria-label={card.title}>
        <FsIcon name={serveLike ? "store" : "anchor"} size={32} />
        <span>
          {shape ? <span aria-hidden="true">{shape} </span> : null}
          {label}
        </span>
      </button>
      {onCycleRecipe && card.recipeModeLabel ? (
        <button
          type="button"
          className="fs-hud-recipe"
          onClick={(e) => {
            e.stopPropagation();
            onCycleRecipe();
          }}
        >
          {card.recipeModeLabel} <kbd>R</kbd>
        </button>
      ) : null}
    </div>
  );
}

/** Parse "2/4" style detail into progress. */
export function parseObjectiveProgress(detail?: string | null): { label: string; pct: number } | null {
  if (!detail) return null;
  const m = /^(\d+)\s*\/\s*(\d+)$/.exec(detail.trim());
  if (!m) return null;
  const cur = Number(m[1]);
  const max = Number(m[2]);
  if (!Number.isFinite(cur) || !Number.isFinite(max) || max <= 0) return null;
  return { label: `${cur}/${max}`, pct: Math.min(100, Math.max(0, (cur / max) * 100)) };
}

export function harborDockBadgeCount(items: { purchasable?: boolean; owned?: boolean; claimed?: boolean }[], mode: "upgrades" | "goals"): number {
  if (mode === "upgrades") return items.filter((u) => u.purchasable && !u.owned).length;
  return items.filter((g) => !g.claimed).length;
}
