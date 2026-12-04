/**
 * Phase 4 — Bag & bait destination matching designs/web/04-bag.html.
 * Mirrors Android BagDetailPanel; mounts inside WebDestinationShell.
 */
import type { BaitOfferView, SimView } from "../engine";
import { TICKS_PER_SECOND } from "../engine/foundations";
import type { GameHost } from "../game/GameHost";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { formatCoins } from "./hudFormat";
import {
  FsChip,
  FsCoinIcon,
  FsIcon,
  WebDestinationShell,
  buildShellNavGroups,
  dayWeatherLabel,
  harborReputationLabel,
  shellNavFromHost,
} from "./shell";
import { harborMenuDay, harborMenuReputationStars } from "./HarborMenuDrawer";
import { harborDockBadgeCount } from "./HarborPlayChrome";

export const WEB_BAG_PHASE = 4;
export const WEB_BAG_MARKER = "authored-web-bag-phase-4";

const CIRC = 2 * Math.PI * 54;

export function bagFreeUnits(used: number, capacity: number): number {
  return Math.max(0, capacity - used);
}

export function bagFillRatio(used: number, capacity: number): number {
  if (capacity <= 0) return 0;
  return Math.min(1, Math.max(0, used / capacity));
}

/** Presentation estimate matching Android capacity coaching chips. */
export function bagWorthEstimate(fishCount: number): { raw: number; cut: number } {
  const n = Math.max(0, fishCount);
  return { raw: n * 2, cut: n * 6 };
}

export function bagSpoilFrac(active: boolean, ticksLeft: number | null): number {
  if (!active || ticksLeft == null) return 0.86;
  return Math.min(1, Math.max(0.08, ticksLeft / 800));
}

export function bagSpoilClock(ticksLeft: number): string {
  const sec = Math.max(0, Math.ceil(ticksLeft / TICKS_PER_SECOND));
  const mm = Math.floor(sec / 60);
  const ss = sec % 60;
  return `${mm}:${String(ss).padStart(2, "0")}`;
}

function BagCapacityCard({
  used,
  capacity,
  free,
  fill,
  rawWorth,
  cutWorth,
}: {
  used: number;
  capacity: number;
  free: number;
  fill: number;
  rawWorth: number;
  cutWorth: number;
}) {
  const offset = CIRC * (1 - fill);
  return (
    <div className="fs-card fs-bag-cap">
      <div className="fs-bag-ring" aria-hidden="true">
        <svg width="120" height="120" viewBox="0 0 120 120">
          <circle cx="60" cy="60" r="54" fill="none" stroke="#EEF2F4" strokeWidth="12" />
          <circle
            cx="60"
            cy="60"
            r="54"
            fill="none"
            stroke="var(--teal)"
            strokeWidth="12"
            strokeLinecap="round"
            strokeDasharray={CIRC}
            strokeDashoffset={offset}
            transform="rotate(-90 60 60)"
          />
        </svg>
        <b>
          <span>
            {used}/{capacity}
            <small>{t("bag.units")}</small>
          </span>
        </b>
      </div>
      <div style={{ flex: 1, minWidth: 0 }}>
        <h3>{t("bag.unitsFree", { count: free })}</h3>
        <p className="fs-bag-tip">{t("bag.cutTip")}</p>
        <div className="fs-bag-chips">
          <FsChip
            tone="mute"
            label={`${t("bag.rawChip")} ${rawWorth}`}
            leading={<FsCoinIcon size={12} />}
          />
          <FsChip
            tone="gold"
            label={`${t("bag.cutChip")} ~${cutWorth}`}
            leading={<FsCoinIcon size={12} />}
          />
        </div>
      </div>
    </div>
  );
}

function CatchRow({
  name,
  count,
  unitValue,
  freshFrac,
  urgent,
  spoilTicks,
}: {
  name: string;
  count: number;
  unitValue: number;
  freshFrac: number;
  urgent: boolean;
  spoilTicks: number | null;
}) {
  const status =
    urgent && spoilTicks != null
      ? t("bag.spoilsIn", { time: bagSpoilClock(spoilTicks) })
      : t("bag.fresh");
  return (
    <div className="fs-list-row" style={{ padding: "16px 18px" }}>
      <span className="fs-thumb sea">
        <FsIcon name="fish" size={22} />
      </span>
      <div className="grow">
        <div className="t">{name}</div>
        <div className="fs-fresh">
          <span className={`fs-bar thin ${urgent ? "coral" : "leaf"}`}>
            <i style={{ width: `${Math.round(freshFrac * 100)}%` }} />
          </span>
          <span style={{ color: urgent ? "var(--danger)" : "#2C7A4B" }}>{status}</span>
        </div>
      </div>
      <span className="fs-val">
        <FsCoinIcon size={14} /> {unitValue}
      </span>
      <span className="fs-qty">{t("bag.qty", { count })}</span>
    </div>
  );
}

function BaitOwnedRow({
  name,
  casts,
  inUse,
  onPrefer,
}: {
  name: string;
  casts: number;
  inUse: boolean;
  onPrefer: () => void;
}) {
  return (
    <button type="button" className="fs-list-row" onClick={onPrefer}>
      <span className="fs-thumb coral">
        <FsIcon name="spark" size={20} />
      </span>
      <div className="grow">
        <div className="t">{name}</div>
        <div className="s">{t("bag.castsLeft", { count: casts })}</div>
      </div>
      {inUse ? (
        <FsChip
          tone="teal"
          label={t("bag.inUse")}
          leading={<FsIcon name="check" size={12} className="xs" />}
        />
      ) : (
        <span className="s" style={{ color: "var(--teal-press)", fontWeight: 600 }}>
          {t("common.prefer")}
        </span>
      )}
    </button>
  );
}

function BaitOfferRow({ offer, onBuy }: { offer: BaitOfferView; onBuy: () => void }) {
  return (
    <button type="button" className="fs-list-row" onClick={onBuy} disabled={!offer.purchasable}>
      <span className="fs-thumb gold">
        <FsIcon name="spark" size={20} />
      </span>
      <div className="grow">
        <div className="t">{offer.name}</div>
        <div className="s">
          {offer.description || `Pack of ${offer.packQuantity}`}
        </div>
      </div>
      <span className="fs-price">
        <FsCoinIcon size={14} /> {formatCoins(offer.cost)}
      </span>
    </button>
  );
}

export function BagDetailPanel({
  v,
  host,
  onSelectBait,
  onSelectTechnique,
  onClose,
  onOpenUpgrades,
}: {
  v: SimView;
  host: GameHost;
  onSelectBait: (baitId: string | null) => void;
  onSelectTechnique: (techniqueId: string | null) => void;
  onClose: () => void;
  onOpenUpgrades: () => void;
}) {
  const catchItems = v.bag.filter((i) => i.itemId.startsWith("species."));
  const baitItems = v.bag.filter((i) => i.itemId.startsWith("bait."));
  const otherItems = v.bag.filter(
    (i) => !i.itemId.startsWith("species.") && !i.itemId.startsWith("bait."),
  );
  const free = bagFreeUnits(v.bagUsedUnits, v.bagCapacityUnits);
  const fill = bagFillRatio(v.bagUsedUnits, v.bagCapacityUnits);
  const fishCount = catchItems.reduce((n, i) => n + i.count, 0);
  const worth = bagWorthEstimate(fishCount);
  const spoilTicks = v.ticksUntilBagSpoil;
  const spoilFrac = bagSpoilFrac(v.bagFishSpoilActive, spoilTicks);
  const crateUpgrade = v.upgrades.find((u) => u.id === "upgrade.bag_capacity_3" && !u.owned);
  const preferredBait =
    baitItems.find((i) => i.itemId === v.preferredBaitId) ?? baitItems[0] ?? null;
  const autoBait = v.preferredBaitId == null;
  const unitRaw = fishCount > 0 ? Math.max(1, Math.round(worth.raw / fishCount)) : 2;

  const ownedBaitIds = new Set(baitItems.map((i) => i.itemId));
  const shopOffers = v.baitOffers.filter((o) => o.ownedCount <= 0 || !ownedBaitIds.has(o.id));

  const upgradesBadge = harborDockBadgeCount(v.upgrades, "upgrades");
  const goalsBadge = harborDockBadgeCount(v.dailyGoals, "goals");
  const jobsActive = v.activeContracts.length;
  const groups = buildShellNavGroups(shellNavFromHost(host), {
    active: "bag",
    bagTrailing: t("menu.fill", { used: v.bagUsedUnits, total: v.bagCapacityUnits }),
    upgradesBadge,
    goalsBadge,
    jobsTrailing: jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : undefined,
    speciesTrailing: t("menu.fill", {
      used: v.speciesBook.discovered,
      total: v.speciesBook.total,
    }),
  });

  const title = t("menu.bagBait");
  const weather = dayWeatherLabel(v.dayPartName, v.weatherName, v.tidePhaseName);

  return (
    <div
      className="fs-shell-root"
      data-testid={WEB_E2E_IDS.BAG_PANEL}
      data-web-bag-phase={WEB_BAG_PHASE}
      data-web-bag-marker={WEB_BAG_MARKER}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <WebDestinationShell
        destination="bag"
        title={title}
        coins={v.coins}
        stallName={t("title.stallName")}
        harborName={v.harborName}
        day={harborMenuDay(v.tick)}
        reputationLabel={
          harborMenuReputationStars(v.reputationScorePermille) ||
          harborReputationLabel(v.harborRating)
        }
        speciesDiscovered={v.speciesBook.discovered}
        weatherLabel={weather}
        playLinks={groups.play}
        businessLinks={groups.business}
        collectionLinks={groups.collection}
        onBack={onClose}
        onSettings={() => host.setSettingsOpen(true)}
        onSaveExit={() => void host.returnToTitle()}
      >
        <div className="fs-cols c21">
          <div className="fs-stack">
            <BagCapacityCard
              used={v.bagUsedUnits}
              capacity={v.bagCapacityUnits}
              free={free}
              fill={fill}
              rawWorth={worth.raw}
              cutWorth={worth.cut}
            />
            <div>
              <div className="fs-section-head">
                <h2>{t("bag.catch")}</h2>
                <span className="meta">{t("bag.catchMeta", { count: fishCount })}</span>
              </div>
              <div className="fs-list">
                {catchItems.length === 0 ? (
                  <div className="fs-list-row">
                    <div className="grow s">{t("common.empty")}</div>
                  </div>
                ) : (
                  catchItems.map((item, index) => {
                    const urgent =
                      v.bagFishSpoilActive &&
                      spoilTicks != null &&
                      (spoilTicks < 400 || v.bagSpoilPressurePermille > 1100) &&
                      index === 0;
                    return (
                      <CatchRow
                        key={item.itemId}
                        name={item.name}
                        count={item.count}
                        unitValue={unitRaw}
                        freshFrac={urgent ? Math.min(spoilFrac, 0.4) : spoilFrac}
                        urgent={!!urgent}
                        spoilTicks={spoilTicks}
                      />
                    );
                  })
                )}
                {otherItems.map((item) => (
                  <div key={item.itemId} className="fs-list-row">
                    <div className="grow">
                      <div className="t">{item.name}</div>
                    </div>
                    <span className="fs-qty">{t("bag.qty", { count: item.count })}</span>
                  </div>
                ))}
              </div>
            </div>
          </div>

          <div className="fs-stack">
            <div className="fs-note">
              <FsIcon name="fish" size={20} />
              <span>
                {(() => {
                  const full = t("bag.nextStop");
                  const lead = t("bag.nextStopLead");
                  const rest = full.startsWith(lead) ? full.slice(lead.length).trim() : full;
                  return (
                    <>
                      <b>{lead}</b> {rest}
                    </>
                  );
                })()}
              </span>
            </div>

            <div>
              <div className="fs-section-head">
                <h2>{t("bag.bait")}</h2>
                <span className="meta">{t("bag.baitMeta")}</span>
              </div>
              <div className="fs-list">
                {preferredBait ? (
                  <BaitOwnedRow
                    name={preferredBait.name}
                    casts={preferredBait.count}
                    inUse={
                      v.preferredBaitId === preferredBait.itemId ||
                      (autoBait && preferredBait === baitItems[0])
                    }
                    onPrefer={() => onSelectBait(preferredBait.itemId)}
                  />
                ) : null}
                {baitItems
                  .filter((i) => i.itemId !== preferredBait?.itemId)
                  .map((item) => (
                    <BaitOwnedRow
                      key={item.itemId}
                      name={item.name}
                      casts={item.count}
                      inUse={v.preferredBaitId === item.itemId}
                      onPrefer={() => onSelectBait(item.itemId)}
                    />
                  ))}
                {baitItems.length === 0 ? (
                  <div className="fs-list-row">
                    <div className="grow s">{t("common.empty")}</div>
                  </div>
                ) : null}
                <div className="fs-list-row">
                  <div className="grow">
                    <div className="t">{t("bag.autoBait")}</div>
                    <div className="s">{t("bag.autoBaitHint")}</div>
                  </div>
                  <button
                    type="button"
                    className={`fs-toggle${autoBait ? " on" : ""}`}
                    role="switch"
                    aria-checked={autoBait}
                    aria-label={t("bag.autoBait")}
                    onClick={() => {
                      if (autoBait) baitItems[0] && onSelectBait(baitItems[0].itemId);
                      else onSelectBait(null);
                    }}
                  />
                </div>
                {shopOffers.slice(0, 2).map((offer) => (
                  <BaitOfferRow
                    key={offer.id}
                    offer={offer}
                    onBuy={() => host.buyBait(offer.id)}
                  />
                ))}
              </div>
            </div>

            {crateUpgrade ? (
              <button type="button" className="fs-bag-crate" onClick={onOpenUpgrades}>
                <span className="fs-thumb gold">
                  <FsIcon name="box" size={22} />
                </span>
                <div className="grow">
                  <div className="t">{t("bag.needRoom")}</div>
                  <div className="s">{t("bag.crateBlurb")}</div>
                </div>
                <span className="fs-price">
                  <FsCoinIcon size={14} /> {formatCoins(crateUpgrade.cost)}
                </span>
                <FsIcon name="chev" size={16} className="sm" />
              </button>
            ) : null}

            {v.techniques.length > 0 ? (
              <div>
                <div className="s" style={{ marginBottom: 8 }}>
                  {t("bag.rodTechnique", { level: v.masteryGlobalLevel })}
                </div>
                <div className="fs-list">
                  {v.techniques
                    .filter((tech) => tech.unlocked || tech.active)
                    .slice(0, 3)
                    .map((tech) => (
                      <div key={tech.id} className="fs-list-row">
                        <div className="grow">
                          <div className="t">{tech.name}</div>
                        </div>
                        {tech.active ? (
                          <FsChip tone="teal" label={t("common.active")} />
                        ) : tech.unlocked ? (
                          <button
                            type="button"
                            className="fs-btn soft"
                            style={{ height: 32, padding: "0 12px" }}
                            onClick={() => onSelectTechnique(tech.id)}
                          >
                            {t("common.use")}
                          </button>
                        ) : null}
                      </div>
                    ))}
                </div>
              </div>
            ) : null}
          </div>
        </div>
      </WebDestinationShell>
    </div>
  );
}
