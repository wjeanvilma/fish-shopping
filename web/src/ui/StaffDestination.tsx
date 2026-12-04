/**
 * Phase 8 — Staff destination matching designs/web/08-staff.html.
 * Mirrors Android StaffPanel.kt (roster cards, hire grid, manage drawer).
 */
import { useState } from "react";
import type {
  AutomationIssueView,
  SimView,
  StaffGearView,
  StaffHireView,
  StationView,
  WorkerView,
} from "../engine";
import type { GameHost } from "../game/GameHost";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { formatCoins } from "./hudFormat";
import {
  FsButton,
  FsChip,
  FsCoinIcon,
  FsIcon,
  WebDestinationShell,
  buildShellNavGroups,
  dayWeatherLabel,
  shellNavFromHost,
  type FsChipTone,
} from "./shell";
import { harborMenuDay, harborMenuReputationStars } from "./HarborMenuDrawer";
import { harborDockBadgeCount } from "./HarborPlayChrome";

export const WEB_STAFF_PHASE = 8;
export const WEB_STAFF_MARKER = "authored-web-staff-phase-8";

const STAFF_NICKNAMES = [
  "Rosa",
  "Teo",
  "Mira",
  "Kai",
  "Noa",
  "Luz",
  "Ari",
  "Sol",
  "Niko",
  "Ivy",
];

export function staffNickname(workerId: string): string {
  let hash = 0;
  for (let i = 0; i < workerId.length; i++) hash = (hash * 31 + workerId.charCodeAt(i)) | 0;
  return STAFF_NICKNAMES[Math.abs(hash) % STAFF_NICKNAMES.length]!;
}

export function hireDescription(roleKind: string): string {
  const key = `staff.hireDesc.${roleKind.toLowerCase()}`;
  const value = t(key);
  return value === key ? t("staff.hireDesc.default") : value;
}

export function formatSpeedMult(permille: number): string {
  const v = permille / 1000;
  return Number.isInteger(v) ? String(v) : v.toFixed(1);
}

export function workerStatusLabel(worker: WorkerView): string {
  if (!worker.onShift) return t("staff.statusOff");
  const phase = worker.phase.toUpperCase();
  const kind = worker.roleKind.toLowerCase();
  if (phase === "WORK") {
    return kind === "fisher" ? t("staff.statusFishing") : t("staff.statusWorking");
  }
  if (phase === "PICKUP" || phase === "WALK_TO_DROP" || phase === "DROP" || phase === "WALK_TO_WORK") {
    return kind === "porter" || kind === "fisher"
      ? t("staff.statusCarrying")
      : t("staff.statusWorking");
  }
  return t("staff.statusIdle");
}

export function workerStatusTone(worker: WorkerView): FsChipTone {
  if (!worker.onShift) return "mute";
  const kind = worker.roleKind.toLowerCase();
  if (kind === "porter") return "gold";
  if (kind === "cashier" || kind === "greeter") return "leaf";
  return "teal";
}

export type StaffStatTile = { value: string; label: string };

export function workerStatTiles(worker: WorkerView): StaffStatTile[] {
  const carries = t("staff.units", { n: worker.bagCapacityUnits });
  const active = worker.branches.find((b) => b.active) ?? worker.branches[0];
  const kind = worker.roleKind.toLowerCase();
  if (kind === "fisher") {
    return [
      { value: carries, label: t("staff.carries") },
      {
        value: t("staff.speedMult", {
          n: formatSpeedMult(active?.catchSpeedMultPermille ?? 800),
        }),
        label: t("staff.catchSpeed"),
      },
      {
        value: String(Math.max(worker.xp, worker.level)),
        label: t("staff.fishToday"),
      },
    ];
  }
  if (kind === "porter") {
    const move = active?.moveSpeedMultPermille ?? 1000;
    return [
      { value: carries, label: t("staff.carries") },
      {
        value: move >= 1100 ? t("staff.walkFast") : t("staff.walkSteady"),
        label: t("staff.walk"),
      },
      {
        value: String(Math.max(worker.xp, worker.level)),
        label: t("staff.tripsToday"),
      },
    ];
  }
  return [
    { value: carries, label: t("staff.carries") },
    { value: String(worker.level), label: t("staff.level") },
    { value: worker.xpToNext != null ? String(worker.xpToNext) : "Max", label: "XP" },
  ];
}

export function avatarTone(roleKind: string): string {
  switch (roleKind.toLowerCase()) {
    case "fisher":
      return "teal";
    case "porter":
      return "coral";
    case "cashier":
      return "leaf";
    case "operator":
      return "sea";
    case "greeter":
      return "gold";
    case "supervisor":
      return "mute";
    default:
      return "sea";
  }
}

function StaffAvatar({ roleKind, size = 56 }: { roleKind: string; size?: number }) {
  const tone = avatarTone(roleKind);
  const fill: Record<string, { bg: string; shirt: string; skin: string; hat: string }> = {
    teal: { bg: "#E2F3F3", shirt: "#008F95", skin: "#E6B48C", hat: "#E8AF4A" },
    coral: { bg: "#FCEBE6", shirt: "#E0684F", skin: "#B7825A", hat: "#2E7FA8" },
    leaf: { bg: "#E5F4EA", shirt: "#3E9B63", skin: "#F2C9A0", hat: "#3E9B63" },
    sea: { bg: "#E3F1F8", shirt: "#2E7FA8", skin: "#D9A57A", hat: "#153449" },
    gold: { bg: "#FDF3DF", shirt: "#E8AF4A", skin: "#E6B48C", hat: "#E0684F" },
    mute: { bg: "#EEF2F4", shirt: "#5A6B76", skin: "#E6B48C", hat: "#98A8B2" },
  };
  const c = fill[tone] ?? fill.sea!;
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      aria-hidden="true"
      className="fs-staff-avatar"
    >
      <circle cx="24" cy="24" r="24" fill={c.bg} />
      <path d="M8 48c0-9 7-14.5 16-14.5S40 39 40 48z" fill={c.shirt} />
      <rect x="20.5" y="28" width="7" height="7" rx="3" fill={c.skin} />
      <circle cx="24" cy="21.5" r="9.5" fill={c.skin} />
      <circle cx="20.6" cy="22.5" r="1.2" fill="#153449" />
      <circle cx="27.4" cy="22.5" r="1.2" fill="#153449" />
      <path
        d="M21.5 26.5q2.5 2 5 0"
        stroke="#153449"
        strokeWidth="1.3"
        fill="none"
        strokeLinecap="round"
      />
      <path d="M13 18.5a11 9 0 0 1 22 0z" fill={c.hat} />
      <rect x="11" y="17.2" width="26" height="3" rx="1.5" fill={c.hat} />
    </svg>
  );
}

function WorkerManageSection({
  worker,
  freeGear,
  onSetShift,
  onAssignGear,
  onUnequipGear,
  onTrainBranch,
  onSelectBranch,
  onSetSchedule,
}: {
  worker: WorkerView;
  freeGear: StaffGearView[];
  onSetShift: (workerId: string, onShift: boolean) => void;
  onAssignGear: (workerId: string, upgradeId: string) => void;
  onUnequipGear: (workerId: string, slotId: string) => void;
  onTrainBranch: (workerId: string, branchId: string) => void;
  onSelectBranch: (workerId: string, branchId: string | null) => void;
  onSetSchedule: (workerId: string, scheduleId: string | null) => void;
}) {
  return (
    <div className="fs-staff-manage">
      <FsButton
        label={
          worker.onShift
            ? t("staff.statusOff")
            : t("staff.onShift", { count: 1 })
        }
        style="ghost"
        onClick={() => onSetShift(worker.id, !worker.onShift)}
      />
      {worker.equipment.map((eq) => (
        <FsButton
          key={eq.slotId}
          label={`${eq.slotName}: ${eq.upgradeName} ×`}
          style="ghost"
          onClick={() => onUnequipGear(worker.id, eq.slotId)}
        />
      ))}
      {freeGear.map((g) => (
        <FsButton
          key={g.upgradeId}
          label={t("staff.equipSlot", { slot: g.slotName })}
          style="ghost"
          onClick={() => onAssignGear(worker.id, g.upgradeId)}
        />
      ))}
      {worker.branches.length > 0 ? (
        <div
          className="s"
          aria-label={t("a11y.staffTrainSection")}
          data-testid={WEB_E2E_IDS.STAFF_TRAIN}
        >
          {t("staff.trainSection")}
          {worker.activeBranchName ? `: ${worker.activeBranchName}` : ""}
          <div className="fs-staff-manage-row">
            {worker.branches.map((b) => (
              <span key={b.id}>
                <FsButton
                  label={
                    b.active
                      ? `Using ${b.name}`
                      : b.unlocked
                        ? `Use ${b.name}`
                        : `Train ${b.name} · ${formatCoins(b.trainingCostCoins)}`
                  }
                  style="ghost"
                  disabled={b.active || (!b.unlocked && !b.canTrain)}
                  title={b.trainReason ?? b.description}
                  onClick={() => {
                    if (b.unlocked) onSelectBranch(worker.id, b.active ? null : b.id);
                    else onTrainBranch(worker.id, b.id);
                  }}
                />
                {!b.unlocked && !b.canTrain && b.trainReason ? (
                  <div className="s" style={{ color: "var(--danger)" }}>
                    {b.trainReason}
                  </div>
                ) : null}
              </span>
            ))}
          </div>
        </div>
      ) : null}
      {worker.schedules.length > 0 ? (
        <div className="s">
          Schedule{worker.scheduleName ? `: ${worker.scheduleName}` : ""}
          <div className="fs-staff-manage-row">
            {worker.schedules.map((sch) => (
              <FsButton
                key={sch.id}
                label={sch.active ? `Using ${sch.name}` : sch.name}
                style="ghost"
                title={sch.description}
                onClick={() => onSetSchedule(worker.id, sch.active ? null : sch.id)}
              />
            ))}
          </div>
        </div>
      ) : null}
    </div>
  );
}

function WorkerCard({
  worker,
  freeGear,
  onSetShift,
  onAssignGear,
  onUnequipGear,
  onTrainBranch,
  onSelectBranch,
  onSetSchedule,
}: {
  worker: WorkerView;
  freeGear: StaffGearView[];
  onSetShift: (workerId: string, onShift: boolean) => void;
  onAssignGear: (workerId: string, upgradeId: string) => void;
  onUnequipGear: (workerId: string, slotId: string) => void;
  onTrainBranch: (workerId: string, branchId: string) => void;
  onSelectBranch: (workerId: string, branchId: string | null) => void;
  onSetSchedule: (workerId: string, scheduleId: string | null) => void;
}) {
  const [manageOpen, setManageOpen] = useState(false);
  const nickname = staffNickname(worker.id);
  const status = workerStatusLabel(worker);
  const tone = workerStatusTone(worker);
  const tiles = workerStatTiles(worker);

  return (
    <div className="fs-card fs-worker">
      <div className="top">
        <StaffAvatar roleKind={worker.roleKind} />
        <div className="grow">
          <div className="name">{nickname}</div>
          <div className="role">{worker.roleName}</div>
        </div>
        <span className={`fs-chip ${tone} fs-live-chip`}>
          <i className="fs-live-dot" aria-hidden="true" />
          {status}
        </span>
      </div>
      <div className="fs-worker-stats">
        {tiles.map((tile) => (
          <div key={tile.label}>
            <b>{tile.value}</b>
            <span>{tile.label}</span>
          </div>
        ))}
      </div>
      {worker.blockedReason ? (
        <div className="s" style={{ color: "var(--danger)" }}>
          {worker.blockedReason}
        </div>
      ) : null}
      <FsButton
        label={manageOpen ? t("common.close") : t("staff.manage")}
        style="ghost"
        onClick={() => setManageOpen((v) => !v)}
      />
      {manageOpen ? (
        <WorkerManageSection
          worker={worker}
          freeGear={freeGear}
          onSetShift={onSetShift}
          onAssignGear={onAssignGear}
          onUnequipGear={onUnequipGear}
          onTrainBranch={onTrainBranch}
          onSelectBranch={onSelectBranch}
          onSetSchedule={onSetSchedule}
        />
      ) : null}
    </div>
  );
}

function HireCard({
  row,
  onHire,
}: {
  row: StaffHireView;
  onHire: () => void;
}) {
  const locked = !row.purchasable;
  return (
    <div className={`fs-card fs-hire${locked ? " locked" : ""}`}>
      <div className="top">
        {locked ? (
          <span className="fs-thumb mute" style={{ borderRadius: "50%" }}>
            <FsIcon name="lock" size={22} />
          </span>
        ) : (
          <StaffAvatar roleKind={row.roleKind} size={52} />
        )}
        <div>
          <h4>{row.name}</h4>
          <FsChip tone="mute" label={`${row.hired} of ${row.maxHired}`} />
        </div>
      </div>
      <p>{row.reason ?? hireDescription(row.roleKind)}</p>
      <div className="ft">
        {locked ? (
          <>
            <span className="s" style={{ display: "inline-flex", gap: 6, alignItems: "center" }}>
              <FsIcon name="lock" size={14} className="sm" />
              {row.reason ?? t("common.locked")}
            </span>
            <span className="fs-price" style={{ color: "var(--muted)" }}>
              <FsCoinIcon size={14} /> {formatCoins(row.cost)}
            </span>
          </>
        ) : (
          <>
            <span className="fs-price">
              <FsCoinIcon size={14} /> {formatCoins(row.cost)}
            </span>
            <FsButton label={t("staff.hire")} style="primary" onClick={onHire} />
          </>
        )}
      </div>
    </div>
  );
}

export function StaffPanel({
  v,
  host,
  staff,
  workers,
  staffGear,
  automationIssues,
  stations,
  onShiftCount,
  freeOnShiftSlots,
  overtimeOnShiftCount,
  wagePerWorkerPerHour,
  maintenanceCoinsPerStation,
  economyUnlocked,
  bagFishSpoilActive,
  coins,
  onOpenDashboard,
  onHire,
  onSetShift,
  onAssignGear,
  onUnequipGear,
  onTrainBranch,
  onSelectBranch,
  onSetSchedule,
  onRepair,
  onClose,
}: {
  v: SimView;
  host: GameHost;
  staff: StaffHireView[];
  workers: WorkerView[];
  staffGear: StaffGearView[];
  automationIssues: AutomationIssueView[];
  stations: StationView[];
  onShiftCount: number;
  freeOnShiftSlots: number;
  overtimeOnShiftCount: number;
  wagePerWorkerPerHour: number;
  maintenanceCoinsPerStation: number;
  economyUnlocked: boolean;
  bagFishSpoilActive: boolean;
  coins: number;
  onOpenDashboard: () => void;
  onHire: (roleId: string) => void;
  onSetShift: (workerId: string, onShift: boolean) => void;
  onAssignGear: (workerId: string, upgradeId: string) => void;
  onUnequipGear: (workerId: string, slotId: string) => void;
  onTrainBranch: (workerId: string, branchId: string) => void;
  onSelectBranch: (workerId: string, branchId: string | null) => void;
  onSetSchedule: (workerId: string, scheduleId: string | null) => void;
  onRepair: (stationId: string) => void;
  onClose: () => void;
}) {
  const freeGear = staffGear.filter((g) => !g.equippedOnWorkerId);
  const upgradesBadge = harborDockBadgeCount(v.upgrades, "upgrades");
  const goalsBadge = harborDockBadgeCount(v.dailyGoals, "goals");
  const jobsActive = v.activeContracts.length;
  const groups = buildShellNavGroups(shellNavFromHost(host), {
    active: "staff",
    bagTrailing: t("menu.fill", { used: v.bagUsedUnits, total: v.bagCapacityUnits }),
    upgradesBadge,
    goalsBadge,
    jobsTrailing: jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : undefined,
    speciesTrailing: t("menu.fill", {
      used: v.speciesBook.discovered,
      total: v.speciesBook.total,
    }),
  });

  const title = t("staff.title");
  const weather = dayWeatherLabel(v.dayPartName, v.weatherName, v.tidePhaseName);
  const metaBits = [
    freeOnShiftSlots > 0 ? `${freeOnShiftSlots} free` : null,
    overtimeOnShiftCount > 0 ? `${overtimeOnShiftCount} OT` : null,
    wagePerWorkerPerHour > 0 ? `${wagePerWorkerPerHour}/hr` : null,
  ].filter(Boolean);

  return (
    <div
      className="fs-shell-root"
      data-testid={WEB_E2E_IDS.NAV_STAFF}
      data-web-staff-phase={WEB_STAFF_PHASE}
      data-web-staff-marker={WEB_STAFF_MARKER}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <WebDestinationShell
        destination="staff"
        title={title}
        coins={coins}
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
        <div className="fs-page-head">
          <p>
            {t("staff.onShiftHint")}
            {metaBits.length > 0 ? ` · ${metaBits.join(" · ")}` : ""}
            {economyUnlocked && maintenanceCoinsPerStation > 0
              ? ` · upkeep ${maintenanceCoinsPerStation}/station`
              : ""}
            {bagFishSpoilActive ? " · bag fish spoil" : ""}
          </p>
          <FsButton
            label={t("nav.ledger")}
            style="soft"
            leading={<FsIcon name="chart" size={16} className="sm" />}
            onClick={onOpenDashboard}
          />
        </div>

        <div className="fs-section-head">
          <h2>{t("staff.yourTeam")}</h2>
          <span className="meta">{t("staff.onShift", { count: onShiftCount })}</span>
        </div>

        {workers.length === 0 ? (
          <p className="s" style={{ color: "var(--muted)" }}>
            {t("common.empty")}
          </p>
        ) : (
          <div className="fs-cols c2" style={{ gap: 16 }}>
            {workers.map((w) => (
              <WorkerCard
                key={w.id}
                worker={w}
                freeGear={freeGear}
                onSetShift={onSetShift}
                onAssignGear={onAssignGear}
                onUnequipGear={onUnequipGear}
                onTrainBranch={onTrainBranch}
                onSelectBranch={onSelectBranch}
                onSetSchedule={onSetSchedule}
              />
            ))}
          </div>
        )}

        {staffGear.length > 0 ? (
          <div className="s" style={{ marginTop: 14, color: "var(--muted)" }}>
            Gear:{" "}
            {staffGear
              .map((g) =>
                g.equippedOnRoleName
                  ? `${g.name} → ${g.equippedOnRoleName}`
                  : `${g.name} (free)`,
              )
              .join(" · ")}
          </div>
        ) : null}

        {automationIssues.length > 0 ? (
          <div className="fs-list" style={{ marginTop: 16 }}>
            {automationIssues.map((issue) => {
              const station =
                issue.kind === "machine"
                  ? stations.find((s) => s.stationId === issue.id)
                  : undefined;
              const canRepair = !!station?.needsRepair;
              return (
                <div className="fs-list-row" key={`${issue.kind}:${issue.id}`}>
                  <div className="grow">
                    <div className="t">{issue.label}</div>
                    <div className="s" style={{ color: "var(--danger)" }}>
                      {issue.reason}
                    </div>
                  </div>
                  {canRepair ? (
                    <FsButton
                      label={`Repair · ${formatCoins(station!.repairCost)}`}
                      style="primary"
                      disabled={coins < (station?.repairCost ?? 0)}
                      onClick={() => onRepair(issue.id)}
                    />
                  ) : (
                    <span className="s">{issue.kind}</span>
                  )}
                </div>
              );
            })}
          </div>
        ) : null}

        <div className="fs-section" style={{ marginTop: 30 }}>
          <div className="fs-section-head">
            <h2>{t("staff.hire")}</h2>
            <span className="meta" style={{ display: "inline-flex", alignItems: "center", gap: 6 }}>
              <FsCoinIcon size={14} />
              <span className="num">{formatCoins(coins)}</span>
            </span>
          </div>
          <div className="fs-cols c4" style={{ gap: 16 }}>
            {staff.map((row) => (
              <HireCard key={row.roleId} row={row} onHire={() => onHire(row.roleId)} />
            ))}
          </div>
        </div>
      </WebDestinationShell>
    </div>
  );
}
