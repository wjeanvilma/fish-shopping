/**
 * Phase 3 — Harbor overlay menu matching designs/web/03-menu.html.
 * Mirrors Android HarborMenuDrawer (Play / Business / Collection + footer).
 */
import { useEffect, useRef } from "react";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { formatCoins } from "./hudFormat";
import { FsBrandMark, FsCoinIcon, FsIcon, FsIconButton } from "./shell";

export const WEB_MENU_PHASE = 3;
export const WEB_MENU_MARKER = "authored-web-menu-phase-3";

/** Match Android harborDayNumber (default dayLengthTicks = 4800). */
export function harborMenuDay(tick: number, dayLengthTicks = 4800): number {
  const len = Math.max(1, dayLengthTicks);
  return Math.max(0, Math.floor(tick / len)) + 1;
}

/** Match Android harborReputationStars from reputationScorePermille. */
export function harborMenuReputationStars(reputationScorePermille: number): string {
  const stars = Math.min(5, Math.max(0, reputationScorePermille / 200));
  return (Math.round(stars * 10) / 10).toFixed(1);
}

export function harborMenuFill(used: number, total: number): string {
  return t("menu.fill", { used, total });
}

export function harborMenuDayMeta(harborName: string, day: number): string {
  return t("menu.dayMeta", { harbor: harborName, day });
}

export interface HarborMenuDrawerProps {
  stallName: string;
  harborName: string;
  day: number;
  coins: number;
  reputationLabel: string;
  speciesDiscovered: number;
  bagUsed: number;
  bagCap: number;
  upgradesBadge: number;
  jobsActive: number;
  goalsBadge: number;
  speciesTotal: number;
  onClose: () => void;
  onMap: () => void;
  onBag: () => void;
  onUpgrades: () => void;
  onJobs: () => void;
  onGoals: () => void;
  onStaff: () => void;
  onLedger: () => void;
  onSpeciesBook: () => void;
  onSettings: () => void;
  onSaveExit: () => void;
}

function MenuNavRow({
  icon,
  label,
  selected,
  trailing,
  badge,
  badgeTeal,
  testId,
  onClick,
  autoFocus,
}: {
  icon: string;
  label: string;
  selected?: boolean;
  trailing?: string | null;
  badge?: number | null;
  badgeTeal?: boolean;
  testId?: string;
  onClick: () => void;
  autoFocus?: boolean;
}) {
  const ref = useRef<HTMLButtonElement>(null);
  useEffect(() => {
    if (autoFocus) ref.current?.focus();
  }, [autoFocus]);
  return (
    <button
      ref={ref}
      type="button"
      className={["fs-nav-link", selected ? "on" : ""].filter(Boolean).join(" ")}
      data-testid={testId}
      onClick={onClick}
    >
      <FsIcon name={icon} size={20} />
      {label}
      {badge != null && badge > 0 ? (
        <span className="fs-r">
          <span className={badgeTeal ? "fs-badge teal" : "fs-badge"}>{badge}</span>
        </span>
      ) : trailing ? (
        <span className="fs-r txt">{trailing}</span>
      ) : null}
    </button>
  );
}

export function HarborMenuDrawer({
  stallName,
  harborName,
  day,
  coins,
  reputationLabel,
  speciesDiscovered,
  bagUsed,
  bagCap,
  upgradesBadge,
  jobsActive,
  goalsBadge,
  speciesTotal,
  onClose,
  onMap,
  onBag,
  onUpgrades,
  onJobs,
  onGoals,
  onStaff,
  onLedger,
  onSpeciesBook,
  onSettings,
  onSaveExit,
}: HarborMenuDrawerProps) {
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key === "Escape") {
        e.stopPropagation();
        e.preventDefault();
        onClose();
      }
    };
    window.addEventListener("keydown", onKey, true);
    return () => window.removeEventListener("keydown", onKey, true);
  }, [onClose]);

  const go = (action: () => void) => {
    onClose();
    action();
  };

  return (
    <div
      className="scrim menu-scrim fs-menu-scrim"
      onClick={onClose}
      data-web-menu-phase={WEB_MENU_PHASE}
      data-web-menu-marker={WEB_MENU_MARKER}
    >
      <aside
        className="panel menu-drawer fs-menu-drawer fs-side"
        role="dialog"
        aria-modal="true"
        aria-label={t("nav.menu")}
        data-testid={WEB_E2E_IDS.HUD_TOOLBAR}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="fs-dh">
          <FsBrandMark />
          <div>
            <div className="fs-n">{stallName}</div>
            <div className="fs-p">{harborMenuDayMeta(harborName, day)}</div>
          </div>
          <FsIconButton
            label={t("common.close")}
            onClick={onClose}
            className="fs-menu-close"
            style={{ width: 38, height: 38, marginLeft: "auto" }}
          >
            <FsIcon name="close" size={18} />
          </FsIconButton>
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
          <MenuNavRow
            icon="anchor"
            label={t("menu.harbor")}
            selected
            autoFocus
            onClick={onClose}
          />
          <MenuNavRow
            icon="map"
            label={t("menu.harborMap")}
            testId={WEB_E2E_IDS.NAV_MAP}
            onClick={() => go(onMap)}
          />
          <MenuNavRow
            icon="bag"
            label={t("menu.bagBait")}
            trailing={harborMenuFill(bagUsed, bagCap)}
            testId={WEB_E2E_IDS.NAV_BAG}
            onClick={() => go(onBag)}
          />

          <div className="fs-grp">{t("menu.business")}</div>
          <MenuNavRow
            icon="up"
            label={t("nav.upgrades")}
            badge={upgradesBadge}
            badgeTeal
            testId={WEB_E2E_IDS.NAV_UPGRADES}
            onClick={() => go(onUpgrades)}
          />
          <MenuNavRow
            icon="jobs"
            label={t("menu.jobsBoard")}
            trailing={jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : null}
            testId={WEB_E2E_IDS.NAV_JOBS}
            onClick={() => go(onJobs)}
          />
          <MenuNavRow
            icon="target"
            label={t("nav.goals")}
            badge={goalsBadge}
            testId={WEB_E2E_IDS.NAV_GOALS}
            onClick={() => go(onGoals)}
          />
          <MenuNavRow
            icon="users"
            label={t("nav.staff")}
            testId={WEB_E2E_IDS.NAV_STAFF}
            onClick={() => go(onStaff)}
          />
          <MenuNavRow
            icon="chart"
            label={t("menu.ledger")}
            testId={WEB_E2E_IDS.NAV_DASH}
            onClick={() => go(onLedger)}
          />

          <div className="fs-grp">{t("menu.collection")}</div>
          <MenuNavRow
            icon="book"
            label={t("menu.speciesBook")}
            trailing={harborMenuFill(speciesDiscovered, speciesTotal)}
            testId={WEB_E2E_IDS.SPECIES_BOOK}
            onClick={() => go(onSpeciesBook)}
          />
        </nav>

        <div className="fs-foot">
          <button
            type="button"
            data-testid={WEB_E2E_IDS.PAUSE_SETTINGS}
            onClick={() => go(onSettings)}
          >
            <FsIcon name="sliders" size={16} className="sm" />
            {t("nav.settings")}
          </button>
          <button
            type="button"
            data-testid={WEB_E2E_IDS.PAUSE_TITLE}
            onClick={() => go(onSaveExit)}
          >
            <FsIcon name="logout" size={16} className="sm" />
            {t("menu.saveExit")}
          </button>
        </div>
      </aside>
    </div>
  );
}
