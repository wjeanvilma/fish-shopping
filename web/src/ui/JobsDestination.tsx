/**
 * Phase 6 — Jobs board destination matching designs/web/06-jobs.html.
 * Mirrors Android ContractsPanel.kt (slots, dots, deliver/catch CTAs).
 */
import type { ActiveContractView, ContractOfferView, SimView } from "../engine";
import type { GameHost } from "../game/GameHost";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { formatCoins, formatRushSeconds } from "./hudFormat";
import {
  FsButton,
  FsChip,
  FsCoinIcon,
  FsIcon,
  WebDestinationShell,
  buildShellNavGroups,
  dayWeatherLabel,
  shellNavFromHost,
} from "./shell";
import { harborMenuDay, harborMenuReputationStars } from "./HarborMenuDrawer";
import { harborDockBadgeCount } from "./HarborPlayChrome";

export const WEB_JOBS_PHASE = 6;
export const WEB_JOBS_MARKER = "authored-web-jobs-phase-6";

/** Content-pack contracts.maxActive — presentation soft floor for slot meta. */
export const JOBS_MAX_ACTIVE_SLOTS = 2;

export function formatJobClock(ticks: number): string {
  const sec = Math.max(0, formatRushSeconds(ticks));
  const mm = Math.floor(sec / 60);
  const ss = sec % 60;
  return `${mm}:${String(ss).padStart(2, "0")}`;
}

export function jobsBoardFull(activeCount: number, maxSlots = JOBS_MAX_ACTIVE_SLOTS): boolean {
  return activeCount >= maxSlots;
}

export function jobActionLabel(job: ActiveContractView): string {
  const remaining = Math.max(0, job.quantity - job.delivered);
  if (job.deliverEnabled) {
    const n = Math.max(1, Math.min(job.bagAvailable, remaining));
    return t("jobs.deliverN", { count: n });
  }
  return t("jobs.catchN", { count: remaining, item: job.itemName });
}

export function jobProgressDots(delivered: number, quantity: number): boolean[] {
  const count = Math.min(12, Math.max(1, quantity));
  return Array.from({ length: count }, (_, i) => i < delivered);
}

function offerThumbTone(itemId: string): string {
  if (itemId.includes("fillet") || itemId.includes("portion")) return "coral";
  if (itemId.includes("smoked") || itemId.includes("grill")) return "gold";
  return "sea";
}

function ActiveJobCard({
  job,
  onDeliver,
}: {
  job: ActiveContractView;
  onDeliver: () => void;
}) {
  const urgent = job.ticksRemaining <= 200;
  const dots = jobProgressDots(job.delivered, job.quantity);
  return (
    <div className="fs-job-card">
      <div className="top">
        <span className="fs-thumb sea">
          <FsIcon name="fish" size={22} />
        </span>
        <div style={{ flex: 1, minWidth: 0 }}>
          <h3>{job.name}</h3>
          <p>
            {job.itemName}
            {job.standing
              ? ` · ${t("contracts.standingStreak", { streak: job.standingStreak })}`
              : ""}
            {job.chainId
              ? ` · ${t("contracts.chainStep", { step: job.chainStep, length: job.chainLength })}`
              : ""}
          </p>
        </div>
      </div>
      <div className="deliver">
        <span className="fs-job-dots" aria-hidden="true">
          {dots.map((on, i) => (
            <i key={i} className={on ? "on" : ""} />
          ))}
        </span>
        <b className="num">{t("jobs.progress", { delivered: job.delivered, quantity: job.quantity })}</b>
      </div>
      <div className="terms">
        <FsChip
          tone="gold"
          label={`Pays ${formatCoins(job.payout)}`}
          leading={<FsCoinIcon size={12} />}
        />
        <FsChip tone="mute" label={`Penalty ${formatCoins(job.penalty)}`} />
      </div>
      <div className="foot">
        <span className="fs-job-timer" style={urgent ? { color: "var(--danger)" } : undefined}>
          <FsIcon name="clock" size={16} className="sm" />
          {t("jobs.left", { time: formatJobClock(job.ticksRemaining) })}
        </span>
        <FsButton
          label={jobActionLabel(job)}
          style="primary"
          disabled={!job.deliverEnabled}
          onClick={onDeliver}
          className="fs-job-cta"
        />
      </div>
    </div>
  );
}

function OfferRow({
  offer,
  onAccept,
}: {
  offer: ContractOfferView;
  onAccept: () => void;
}) {
  return (
    <div className="fs-list-row" style={{ padding: 16 }}>
      <span className={`fs-thumb ${offerThumbTone(offer.itemId)}`}>
        <FsIcon name="fish" size={20} />
      </span>
      <div className="grow">
        <div className="t">{offer.name}</div>
        <div className="s">
          {t("jobs.offerMeta", {
            quantity: offer.quantity,
            item: offer.itemName,
            time: formatJobClock(offer.durationTicks),
          })}
        </div>
        {offer.standing ? (
          <div className="s">
            {t("contracts.standingStreak", { streak: offer.standingStreak })}
          </div>
        ) : null}
        {offer.chainId ? (
          <div className="s">
            {t("contracts.deliveryChain", { length: offer.chainLength })}
          </div>
        ) : null}
        {offer.requiresReputationBand != null ? (
          <div className="s">
            {t("contracts.needsRep", { band: offer.requiresReputationBand })}
          </div>
        ) : null}
        {offer.reason ? <div className="s" style={{ color: "var(--danger)" }}>{offer.reason}</div> : null}
      </div>
      <div style={{ textAlign: "right" }}>
        <span className="fs-price">
          +<FsCoinIcon size={14} /> {formatCoins(offer.payout)}
        </span>
        <div style={{ marginTop: 8 }}>
          <FsButton
            label={t("jobs.accept")}
            style="primary"
            disabled={!offer.acceptEnabled}
            onClick={onAccept}
            className="fs-job-accept"
          />
        </div>
      </div>
    </div>
  );
}

export function ContractsPanel({
  v,
  host,
  onAccept,
  onDeliver,
  onClose,
}: {
  v: SimView;
  host: GameHost;
  onAccept: (offerId: string) => void;
  onDeliver: (contractId: string) => void;
  onClose: () => void;
}) {
  const unlocked = v.contractsUnlocked;
  const lockedReason = v.contractsLockedReason;
  const offers = v.contractOffers;
  const active = v.activeContracts;
  const refreshTicksLeft = v.contractRefreshTicksLeft;
  const failStreak = v.contractFailStreak;
  const failStreakThreshold = v.contractFailStreakThreshold;
  const ticksUntilNearestContractDeadline = v.ticksUntilNearestContractDeadline;
  const contractBoardPressurePermille = v.contractBoardPressurePermille;

  const boardFull = unlocked && jobsBoardFull(active.length);
  const penaltyDetails = active
    .map((job) => t("jobs.penaltyItem", { amount: job.penalty, name: job.name }))
    .join(", ");

  const upgradesBadge = harborDockBadgeCount(v.upgrades, "upgrades");
  const goalsBadge = harborDockBadgeCount(v.dailyGoals, "goals");
  const jobsActive = active.length;
  const groups = buildShellNavGroups(shellNavFromHost(host), {
    active: "jobs",
    bagTrailing: t("menu.fill", { used: v.bagUsedUnits, total: v.bagCapacityUnits }),
    upgradesBadge,
    goalsBadge,
    jobsTrailing: jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : undefined,
    speciesTrailing: t("menu.fill", {
      used: v.speciesBook.discovered,
      total: v.speciesBook.total,
    }),
  });

  const title = t("jobs.title");
  const weather = dayWeatherLabel(v.dayPartName, v.weatherName, v.tidePhaseName);

  return (
    <div
      className="fs-shell-root"
      data-testid={WEB_E2E_IDS.CONTRACTS_PANEL}
      data-web-jobs-phase={WEB_JOBS_PHASE}
      data-web-jobs-marker={WEB_JOBS_MARKER}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <WebDestinationShell
        destination="jobs"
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
        {!unlocked ? (
          <p style={{ color: "var(--danger)", font: "500 15px/1.4 var(--text)" }}>
            {lockedReason ?? t("common.locked")}
          </p>
        ) : (
          <div className="fs-cols c21">
            <div>
              <div className="fs-section-head">
                <h2>{t("jobs.active")}</h2>
                <span className="meta">
                  {t("jobs.slots", { used: active.length, max: JOBS_MAX_ACTIVE_SLOTS })}
                </span>
              </div>
              {active.length === 0 ? (
                <p className="s" style={{ color: "var(--muted)" }}>
                  {t("common.empty")}
                </p>
              ) : (
                <div className="fs-cols c2" style={{ gap: 16 }}>
                  {active.map((job) => (
                    <ActiveJobCard
                      key={job.contractId}
                      job={job}
                      onDeliver={() => onDeliver(job.contractId)}
                    />
                  ))}
                </div>
              )}
              {penaltyDetails ? (
                <div className="fs-note" style={{ marginTop: 16 }}>
                  <FsIcon name="help" size={20} />
                  <span>{t("jobs.penaltyNote", { details: penaltyDetails })}</span>
                </div>
              ) : null}
              {ticksUntilNearestContractDeadline != null ? (
                <div
                  className="s"
                  style={{
                    marginTop: 10,
                    color:
                      ticksUntilNearestContractDeadline <= 200
                        ? "var(--danger)"
                        : "var(--muted)",
                  }}
                  role="status"
                >
                  {t("jobs.left", { time: formatJobClock(ticksUntilNearestContractDeadline) })}
                </div>
              ) : null}
            </div>

            <div>
              <div className="fs-section-head">
                <h2>{t("jobs.newOffers")}</h2>
                {refreshTicksLeft > 0 ? (
                  <span className="meta" style={{ display: "inline-flex", alignItems: "center", gap: 4 }}>
                    <FsIcon name="refresh" size={13} className="xs" />
                    {t("jobs.refreshIn", { time: formatJobClock(refreshTicksLeft) })}
                  </span>
                ) : null}
              </div>

              {boardFull ? (
                <div className="fs-note gold" style={{ marginBottom: 12 }}>
                  <FsIcon name="alert" size={20} />
                  <span>{t("jobs.boardFull")}</span>
                </div>
              ) : null}

              {failStreak > 0 ? (
                <div
                  className="s"
                  style={{
                    marginBottom: 10,
                    color:
                      failStreak >= failStreakThreshold || contractBoardPressurePermille >= 1000
                        ? "var(--danger)"
                        : "var(--muted)",
                  }}
                  role="status"
                  aria-label={t("a11y.failStreak", { count: failStreak })}
                >
                  {t("a11y.failStreak", { count: failStreak })}
                  {failStreak >= failStreakThreshold || contractBoardPressurePermille >= 1000
                    ? " · board pressure on"
                    : ""}
                </div>
              ) : null}

              <div className="fs-list">
                {offers.length === 0 ? (
                  <div className="fs-list-row">
                    <div className="grow s">{t("contracts.noOffers")}</div>
                  </div>
                ) : (
                  offers.map((offer) => (
                    <OfferRow
                      key={offer.offerId}
                      offer={offer}
                      onAccept={() => onAccept(offer.offerId)}
                    />
                  ))
                )}
              </div>
            </div>
          </div>
        )}
      </WebDestinationShell>
    </div>
  );
}
