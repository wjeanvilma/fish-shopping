/**
 * Phase 5 — Upgrades destination matching designs/web/05-upgrades.html.
 * Filter / bucket logic mirrors Android UpgradePanel.kt.
 */
import { useMemo, useState } from "react";
import type { SimView, UpgradeView } from "../engine";
import type { GameHost } from "../game/GameHost";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { formatCoins } from "./hudFormat";
import {
  FsButton,
  FsChip,
  FsCoinIcon,
  FsIcon,
  type FsIconName,
  WebDestinationShell,
  buildShellNavGroups,
  dayWeatherLabel,
  shellNavFromHost,
} from "./shell";
import { harborMenuDay, harborMenuReputationStars } from "./HarborMenuDrawer";
import { harborDockBadgeCount } from "./HarborPlayChrome";

export const WEB_UPGRADES_PHASE = 5;
export const WEB_UPGRADES_MARKER = "authored-web-upgrades-phase-5";

export type UpgradeFilter = "all" | "fishing" | "kitchen" | "carry" | "staff";

export const UPGRADE_FILTERS: UpgradeFilter[] = ["all", "fishing", "kitchen", "carry", "staff"];

export function upgradeFilterLabel(filter: UpgradeFilter): string {
  switch (filter) {
    case "all":
      return t("upgrades.all");
    case "fishing":
      return t("upgrades.fishing");
    case "kitchen":
      return t("upgrades.kitchen");
    case "carry":
      return t("upgrades.carry");
    case "staff":
      return t("upgrades.staff");
  }
}

export function matchesUpgradeFilter(id: string, filter: UpgradeFilter): boolean {
  switch (filter) {
    case "all":
      return true;
    case "fishing":
      return /rod_|timing_|tide_|side_pier|bait_/.test(id);
    case "kitchen":
      return /cutter_|smoker_|harbor_|machine_oil|display_case|fryer|packer|chiller|grill|wholesale/.test(id);
    case "carry":
      return /bag_capacity|ice_box/.test(id);
    case "staff":
      return /staff_|shift_lead/.test(id);
  }
}

export function isUpgradeCoinsShort(reason: string | null | undefined): boolean {
  return !!reason && /more coins/i.test(reason);
}

export function parseMissingCoins(reason: string | null | undefined): number | null {
  if (!reason) return null;
  const m = /Need (\d+) more coins/i.exec(reason);
  if (!m) return null;
  const n = Number(m[1]);
  return Number.isFinite(n) ? n : null;
}

export function pickFeaturedUpgrade(ready: UpgradeView[]): UpgradeView | null {
  return (
    ready.find((u) => u.id === "upgrade.bag_capacity_3" && u.purchasable) ??
    ready.find((u) => u.purchasable) ??
    null
  );
}

export function partitionUpgrades(upgrades: UpgradeView[], filter: UpgradeFilter) {
  const filtered = upgrades.filter((u) => matchesUpgradeFilter(u.id, filter));
  const ready = filtered.filter((u) => !u.owned && (u.purchasable || isUpgradeCoinsShort(u.reason)));
  const coming = filtered.filter((u) => !u.owned && !u.purchasable && !isUpgradeCoinsShort(u.reason));
  const owned = filtered.filter((u) => u.owned);
  const featured = pickFeaturedUpgrade(ready);
  const readyList = ready.filter((u) => u.id !== featured?.id);
  return { ready, coming, owned, featured, readyList };
}

export function upgradeCategoryLabel(id: string): string {
  if (matchesUpgradeFilter(id, "fishing")) return t("upgrades.fishing");
  if (matchesUpgradeFilter(id, "kitchen")) return t("upgrades.kitchen");
  if (matchesUpgradeFilter(id, "carry")) return t("upgrades.carry");
  if (matchesUpgradeFilter(id, "staff")) return t("upgrades.staff");
  return t("upgrades.all");
}

function upgradeIcon(id: string): FsIconName {
  if (/bag_capacity|ice_box/.test(id)) return "box";
  if (/timing/.test(id)) return "target";
  if (/rod|tide|pier/.test(id)) return "anchor";
  if (/staff|shift/.test(id)) return "users";
  if (/cutter|harbor|smoker/.test(id)) return "store";
  return "up";
}

function upgradeThumbTone(id: string, muted?: boolean): string {
  if (muted) return "mute";
  if (/timing/.test(id)) return "coral";
  if (/rod|tide|pier/.test(id)) return "sea";
  if (/bag|ice/.test(id)) return "gold";
  if (/staff/.test(id)) return "leaf";
  return "sea";
}

function FeaturedCard({ upgrade, onBuy }: { upgrade: UpgradeView; onBuy: () => void }) {
  return (
    <div className="fs-up-feat">
      <div className="fs-up-feat-art" aria-hidden="true">
        <FsIcon name={upgradeIcon(upgrade.id)} size={56} />
      </div>
      <div style={{ flex: 1, minWidth: 0 }}>
        <span className="fs-kicker">{t("upgrades.recommended")}</span>
        <h3>{upgrade.name}</h3>
        <p>{upgrade.description}</p>
        {upgrade.id.includes("bag_capacity") ? (
          <div style={{ marginTop: 12 }}>
            <FsChip
              tone="coral"
              label={t("upgrades.bagFullHint")}
              leading={<FsIcon name="bag" size={12} className="xs" />}
            />
          </div>
        ) : null}
        <div className="fs-up-feat-buy">
          <FsButton
            label={t("upgrades.buy")}
            style="primary"
            large
            disabled={!upgrade.purchasable}
            onClick={onBuy}
            className="fs-up-feat-cta"
          />
          <span className="fs-price">
            <FsCoinIcon size={22} /> {formatCoins(upgrade.cost)}
          </span>
        </div>
      </div>
    </div>
  );
}

function ReadyCard({ upgrade, onBuy }: { upgrade: UpgradeView; onBuy: () => void }) {
  const missing = parseMissingCoins(upgrade.reason);
  const short = missing != null && !upgrade.purchasable;
  const progress =
    missing != null && upgrade.cost > 0
      ? Math.min(1, Math.max(0, (upgrade.cost - missing) / upgrade.cost))
      : 1;
  return (
    <div className="fs-ucard">
      <div className="top">
        <span className={`fs-thumb ${upgradeThumbTone(upgrade.id, short)}`}>
          <FsIcon name={upgradeIcon(upgrade.id)} size={22} />
        </span>
        <div>
          <h4>{upgrade.name}</h4>
          <div style={{ marginTop: 6 }}>
            <FsChip tone="mute" label={upgradeCategoryLabel(upgrade.id)} />
          </div>
        </div>
      </div>
      <p>{upgrade.description}</p>
      <div className="ft">
        {short && missing != null ? (
          <>
            <div className="fs-up-need">
              <span className="fs-bar thin gold">
                <i style={{ width: `${Math.round(progress * 1000) / 10}%` }} />
              </span>
              <span>{t("upgrades.needMore", { count: missing })}</span>
            </div>
            <span className="fs-btn disabled">
              <FsCoinIcon size={14} /> {formatCoins(upgrade.cost)}
            </span>
          </>
        ) : (
          <>
            <span className="fs-price">
              <FsCoinIcon size={14} /> {formatCoins(upgrade.cost)}
            </span>
            <FsButton
              label={t("common.buy")}
              style="primary"
              disabled={!upgrade.purchasable}
              onClick={onBuy}
            />
          </>
        )}
      </div>
    </div>
  );
}

function ComingRow({ upgrade }: { upgrade: UpgradeView }) {
  return (
    <div className="fs-list-row">
      <span className="fs-thumb mute">
        <FsIcon name="lock" size={20} />
      </span>
      <div className="grow">
        <div className="t" style={{ color: "var(--muted)" }}>
          {upgrade.name}
        </div>
        <div className="s">{upgrade.reason ?? upgrade.description}</div>
      </div>
      <span className="fs-price" style={{ color: "var(--muted)" }}>
        <FsCoinIcon size={14} /> {formatCoins(upgrade.cost)}
      </span>
    </div>
  );
}

function OwnedRow({ upgrade }: { upgrade: UpgradeView }) {
  return (
    <div className="fs-list-row">
      <span className="fs-thumb leaf">
        <FsIcon name="check" size={20} />
      </span>
      <div className="grow">
        <div className="t">{upgrade.name}</div>
        <div className="s">{upgrade.description}</div>
      </div>
    </div>
  );
}

export function UpgradePanel({
  v,
  host,
  onBuy,
  onClose,
}: {
  v: SimView;
  host: GameHost;
  onBuy: (id: string) => void;
  onClose: () => void;
}) {
  const [filter, setFilter] = useState<UpgradeFilter>("all");
  const { coming, owned, featured, readyList } = useMemo(
    () => partitionUpgrades(v.upgrades, filter),
    [v.upgrades, filter],
  );

  const upgradesBadge = harborDockBadgeCount(v.upgrades, "upgrades");
  const goalsBadge = harborDockBadgeCount(v.dailyGoals, "goals");
  const jobsActive = v.activeContracts.length;
  const groups = buildShellNavGroups(shellNavFromHost(host), {
    active: "upgrades",
    bagTrailing: t("menu.fill", { used: v.bagUsedUnits, total: v.bagCapacityUnits }),
    upgradesBadge,
    goalsBadge,
    jobsTrailing: jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : undefined,
    speciesTrailing: t("menu.fill", {
      used: v.speciesBook.discovered,
      total: v.speciesBook.total,
    }),
  });

  const title = t("panels.upgrades");
  const weather = dayWeatherLabel(v.dayPartName, v.weatherName, v.tidePhaseName);

  return (
    <div
      className="fs-shell-root"
      data-testid={WEB_E2E_IDS.NAV_UPGRADES}
      data-web-upgrades-phase={WEB_UPGRADES_PHASE}
      data-web-upgrades-marker={WEB_UPGRADES_MARKER}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <WebDestinationShell
        destination="upgrades"
        title={title}
        coins={v.coins}
        stallName={t("title.stallName")}
        harborName={v.harborName}
        day={harborMenuDay(v.tick)}
        reputationLabel={harborMenuReputationStars(v.reputationScorePermille)}
        speciesDiscovered={v.speciesBook.discovered}
        weatherLabel={weather}
        playLinks={groups.play}
        businessLinks={groups.business}
        collectionLinks={groups.collection}
        onBack={onClose}
        onSettings={() => host.setSettingsOpen(true)}
        onSaveExit={() => void host.returnToTitle()}
      >
        <div className="fs-chips" role="tablist" aria-label={t("panels.upgrades")}>
          {UPGRADE_FILTERS.map((tab) => (
            <button
              key={tab}
              type="button"
              role="tab"
              aria-selected={filter === tab}
              className={`fs-chip-tab${filter === tab ? " on" : ""}`}
              onClick={() => setFilter(tab)}
            >
              {upgradeFilterLabel(tab)}
            </button>
          ))}
        </div>

        {featured ? (
          <FeaturedCard upgrade={featured} onBuy={() => onBuy(featured.id)} />
        ) : null}

        {readyList.length > 0 ? (
          <div className="fs-up-section" aria-label={t("a11y.upgradesSection")}>
            <div className="fs-section-head">
              <h2>{t("upgrades.ready")}</h2>
              <span className="meta">
                {t("upgrades.youHave")} <FsCoinIcon size={14} /> {formatCoins(v.coins)}
              </span>
            </div>
            <div className="fs-cols c3" style={{ gap: 16 }}>
              {readyList.map((u) => (
                <ReadyCard key={u.id} upgrade={u} onBuy={() => onBuy(u.id)} />
              ))}
            </div>
          </div>
        ) : null}

        <div className="fs-cols c2 fs-up-section">
          <div>
            <div className="fs-section-head">
              <h2>{t("upgrades.comingUp")}</h2>
            </div>
            <div className="fs-list">
              {coming.length === 0 ? (
                <div className="fs-list-row">
                  <div className="grow s">{t("common.empty")}</div>
                </div>
              ) : (
                coming.map((u) => <ComingRow key={u.id} upgrade={u} />)
              )}
            </div>
          </div>
          <div>
            <div className="fs-section-head">
              <h2>{t("upgrades.owned")}</h2>
              <span className="meta">{owned.length}</span>
            </div>
            <div className="fs-list">
              {owned.length === 0 ? (
                <div className="fs-list-row">
                  <div className="grow s">{t("common.empty")}</div>
                </div>
              ) : (
                owned.map((u) => <OwnedRow key={u.id} upgrade={u} />)
              )}
            </div>
          </div>
        </div>
      </WebDestinationShell>
    </div>
  );
}
