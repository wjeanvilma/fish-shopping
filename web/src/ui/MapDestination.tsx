/**
 * Phase 9 — Harbor map destination matching designs/web/09-map.html.
 * Mirrors Android HarborMapPanel.kt (illustrated map, detail, unlock IAP).
 */
import { useEffect, useMemo, useState } from "react";
import type { HarborMapEntryView, QuestView, SimView } from "../engine";
import type { GameHost } from "../game/GameHost";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import {
  FsButton,
  FsChip,
  FsIcon,
  WebDestinationShell,
  buildShellNavGroups,
  dayWeatherLabel,
  shellNavFromHost,
} from "./shell";
import { harborMenuDay, harborMenuReputationStars } from "./HarborMenuDrawer";
import { harborDockBadgeCount } from "./HarborPlayChrome";
import { pickMainQuest, questProgressPct } from "./GoalsDestination";

export const WEB_MAP_PHASE = 9;
export const WEB_MAP_MARKER = "authored-web-map-phase-9";

/** Soft layout anchors for the illustrated map (fractions of map size). */
export const MAP_ANCHORS: ReadonlyArray<{ x: number; y: number }> = [
  { x: 0.24, y: 0.72 },
  { x: 0.64, y: 0.48 },
  { x: 0.3, y: 0.24 },
  { x: 0.78, y: 0.16 },
  { x: 0.48, y: 0.62 },
  { x: 0.82, y: 0.58 },
  { x: 0.16, y: 0.42 },
  { x: 0.55, y: 0.3 },
];

export function mapOpenCount(harbors: HarborMapEntryView[]): number {
  return harbors.filter((h) => h.unlocked || h.current).length;
}

export function mapDefaultSelectedId(harbors: HarborMapEntryView[]): string | null {
  return (
    harbors.find((h) => !h.current && !h.unlocked)?.harborId ??
    harbors.find((h) => !h.current)?.harborId ??
    harbors[0]?.harborId ??
    null
  );
}

export function mapQuestRemaining(progress: number, target: number): number {
  return Math.max(0, Math.max(1, target) - progress);
}

export function mapHarborStatusLabel(harbor: HarborMapEntryView): string {
  if (harbor.current) return t("map.youAreHere");
  if (harbor.unlocked) return t("map.ready");
  return harbor.reason ?? t("map.locked");
}

export function mapListSubtitle(harbor: HarborMapEntryView, quest: QuestView | null): string {
  if (harbor.current) return t("map.youAreHere");
  if (harbor.unlocked) return t("map.ready");
  if (quest && !harbor.unlocked) return quest.name;
  return harbor.reason ?? t("map.locked");
}

function HarborMapArt() {
  return (
    <svg viewBox="0 0 390 420" preserveAspectRatio="xMidYMid meet" aria-hidden="true">
      <rect width="390" height="420" fill="#CDE9F3" />
      <path d="M40 40 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M300 210 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M180 120 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M60 300 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M320 360 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M200 380 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M150 250 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <path d="M330 60 q6-4 12 0 t12 0" stroke="#fff" strokeWidth="1.8" fill="none" opacity=".7" strokeLinecap="round" />
      <g transform="translate(40,250)">
        <path d="M10 40 C0 15 30 0 60 6 C95 12 110 30 100 55 C90 80 50 88 28 78 C14 70 16 55 10 40Z" fill="#F1E1BF" />
        <path d="M10 40 C0 15 30 0 60 6 C95 12 110 30 100 55 C90 80 50 88 28 78 C14 70 16 55 10 40Z" fill="#B9DBA8" transform="translate(6,5) scale(.84)" />
      </g>
      <g transform="translate(220,170)">
        <path d="M8 30 C4 10 30 0 52 6 C80 14 84 40 70 56 C54 72 20 66 10 50Z" fill="#F1E1BF" />
        <path d="M8 30 C4 10 30 0 52 6 C80 14 84 40 70 56 C54 72 20 66 10 50Z" fill="#B9DBA8" transform="translate(6,5) scale(.84)" />
      </g>
      <g transform="translate(70,60)">
        <path d="M6 26 C2 8 24 -2 46 4 C66 10 70 32 58 46 C44 60 14 56 8 42Z" fill="#F1E1BF" />
        <path d="M6 26 C2 8 24 -2 46 4 C66 10 70 32 58 46 C44 60 14 56 8 42Z" fill="#B9DBA8" transform="translate(6,5) scale(.84)" />
      </g>
      <g transform="translate(270,20)">
        <path d="M6 26 C2 8 24 -2 46 4 C66 10 70 32 58 46 C44 60 14 56 8 42Z" fill="#F1E1BF" />
        <path d="M6 26 C2 8 24 -2 46 4 C66 10 70 32 58 46 C44 60 14 56 8 42Z" fill="#B9DBA8" transform="translate(6,5) scale(.84)" />
      </g>
      <path d="M98 300 C150 290 210 260 262 220" stroke="#2E7FA8" strokeWidth="2.6" fill="none" strokeDasharray="2 7" strokeLinecap="round" />
      <path d="M262 220 C230 160 160 140 118 104" stroke="#8FA6B2" strokeWidth="2.2" fill="none" strokeDasharray="2 7" strokeLinecap="round" />
      <path d="M262 220 C300 160 310 110 312 62" stroke="#8FA6B2" strokeWidth="2.2" fill="none" strokeDasharray="2 7" strokeLinecap="round" />
      <g transform="translate(152,262)">
        <path d="M0 9h22l-3 6H3z" fill="#fff" />
        <path d="M11 -4v13M11 -3l7 10h-7z" fill="#E8AF4A" />
      </g>
      <g transform="translate(346,370)">
        <circle r="20" fill="#fff" opacity=".85" />
        <path d="M0 -14 L5 0 L0 14 L-5 0Z" fill="#E0684F" />
        <path d="M0 0 L5 0 L0 14 L-5 0Z" fill="#153449" opacity=".85" />
        <text y="-21" textAnchor="middle" fontFamily="DM Sans, system-ui" fontSize="9" fontWeight="700" fill="#153449">
          N
        </text>
      </g>
    </svg>
  );
}

function HarborPinGlyph({ harbor }: { harbor: HarborMapEntryView }) {
  if (harbor.current) {
    return (
      <span className="fs-map-pin current" aria-hidden="true">
        <i className="ring" />
        <i className="drop" />
      </span>
    );
  }
  if (harbor.unlocked) {
    return (
      <span className="fs-map-pin unlocked" aria-hidden="true">
        <i className="drop" />
      </span>
    );
  }
  return (
    <span className="fs-map-pin locked" aria-hidden="true">
      <i className="dot" />
    </span>
  );
}

function HarborMapCanvas({
  harbors,
  selectedId,
  openCount,
  onSelect,
}: {
  harbors: HarborMapEntryView[];
  selectedId: string | null;
  openCount: number;
  onSelect: (id: string) => void;
}) {
  const points = harbors.slice(0, MAP_ANCHORS.length).map((harbor, index) => ({
    harbor,
    anchor: MAP_ANCHORS[index]!,
  }));

  return (
    <div className="fs-mapbox">
      <HarborMapArt />
      <span className="count">
        {t("map.openCount", { open: openCount, total: Math.max(1, harbors.length) })}
      </span>
      {points.map(({ harbor, anchor }) => {
        const selected = harbor.harborId === selectedId;
        return (
          <button
            key={harbor.harborId}
            type="button"
            className={`fs-map-marker${selected ? " on" : ""}`}
            style={{ left: `${anchor.x * 100}%`, top: `${anchor.y * 100}%` }}
            onClick={() => onSelect(harbor.harborId)}
            aria-label={harbor.name}
            aria-pressed={selected}
          >
            <HarborPinGlyph harbor={harbor} />
            <span className={`fs-map-label${harbor.current ? " here" : ""}${!harbor.unlocked && !harbor.current ? " muted" : ""}`}>
              {!harbor.unlocked && !harbor.current ? (
                <FsIcon name="lock" size={12} className="xs" />
              ) : null}
              {harbor.name}
            </span>
          </button>
        );
      })}
    </div>
  );
}

function HarborDetailCard({
  harbor,
  quest,
  onOpenGoals,
  onTravel,
}: {
  harbor: HarborMapEntryView;
  quest: QuestView | null;
  onOpenGoals: () => void;
  onTravel: () => void;
}) {
  const locked = !harbor.unlocked && !harbor.current;
  const showQuest = locked && quest != null;
  const target = Math.max(1, quest?.goalAtLeast ?? 1);
  const progress = quest?.progress ?? 0;
  const pct = questProgressPct(progress, target);
  const remaining = mapQuestRemaining(progress, target);

  return (
    <div className="fs-card fs-map-detail">
      <div className="head">
        <span className="fs-kicker">Selected harbor</span>
        <FsChip
          tone={locked ? "mute" : harbor.current ? "teal" : "leaf"}
          label={
            harbor.current
              ? t("map.youAreHere")
              : harbor.unlocked
                ? t("map.ready")
                : t("map.locked")
          }
          leading={locked ? <FsIcon name="lock" size={12} className="xs" /> : undefined}
        />
      </div>
      <h3>{harbor.name}</h3>
      <p>
        {harbor.specializationDescription ??
          harbor.specializationName ??
          harbor.reason ??
          t("map.blurb")}
      </p>

      {showQuest && quest ? (
        <div className="fs-map-req">
          <div className="l">
            <span>{quest.name}</span>
            <span className="num" style={{ color: "var(--teal-press)" }}>
              {t("map.questProgress", { progress, target })}
            </span>
          </div>
          <div className="fs-bar">
            <i style={{ width: `${pct}%` }} />
          </div>
          <div className="s" style={{ marginTop: 9 }}>
            {t("map.earnMore", { amount: remaining })}
          </div>
        </div>
      ) : harbor.unlocked || harbor.current ? (
        <p className="s" style={{ marginTop: 12 }}>
          {t("map.routeOpen")}
        </p>
      ) : harbor.reason ? (
        <p className="s" style={{ marginTop: 12, color: "var(--danger)" }}>
          {harbor.reason}
        </p>
      ) : null}

      <div className="fs-map-acts">
        <FsButton
          label={t("map.viewQuest")}
          style="soft"
          large
          leading={<FsIcon name="target" size={16} className="sm" />}
          onClick={onOpenGoals}
        />
        <FsButton
          label={harbor.current ? t("map.here") : t("map.travel")}
          style="primary"
          large
          disabled={!harbor.travelEnabled}
          leading={<FsIcon name="boat" size={16} className="sm" />}
          onClick={onTravel}
        />
      </div>
    </div>
  );
}

export function HarborMapPanel({
  v,
  host,
  harbors,
  fullHarborUnlock,
  onTravel,
  onUnlockAll,
  onRestoreUnlock,
  onClose,
  onOpenGoals,
}: {
  v: SimView;
  host: GameHost;
  harbors: HarborMapEntryView[];
  fullHarborUnlock: boolean;
  onTravel: (harborId: string) => void;
  onUnlockAll: () => void;
  onRestoreUnlock: () => void;
  onClose: () => void;
  onOpenGoals: () => void;
}) {
  const openCount = mapOpenCount(harbors);
  const defaultId = useMemo(() => mapDefaultSelectedId(harbors), [harbors]);
  const [selectedId, setSelectedId] = useState<string | null>(defaultId);
  useEffect(() => {
    setSelectedId(defaultId);
  }, [defaultId]);
  const selected =
    harbors.find((h) => h.harborId === (selectedId ?? defaultId)) ??
    harbors.find((h) => h.harborId === defaultId) ??
    harbors[0] ??
    null;
  const quest = pickMainQuest(v.quests);

  const upgradesBadge = harborDockBadgeCount(v.upgrades, "upgrades");
  const goalsBadge = harborDockBadgeCount(v.dailyGoals, "goals");
  const jobsActive = v.activeContracts.length;
  const groups = buildShellNavGroups(shellNavFromHost(host), {
    active: "map",
    bagTrailing: t("menu.fill", { used: v.bagUsedUnits, total: v.bagCapacityUnits }),
    upgradesBadge,
    goalsBadge,
    jobsTrailing: jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : undefined,
    speciesTrailing: t("menu.fill", {
      used: v.speciesBook.discovered,
      total: v.speciesBook.total,
    }),
  });

  const title = t("map.title");
  const weather = dayWeatherLabel(v.dayPartName, v.weatherName, v.tidePhaseName);

  return (
    <div
      className="fs-shell-root"
      data-testid={WEB_E2E_IDS.MAP_PANEL}
      data-web-map-phase={WEB_MAP_PHASE}
      data-web-map-marker={WEB_MAP_MARKER}
      role="dialog"
      aria-modal="true"
      aria-label={t("panels.map")}
    >
      <WebDestinationShell
        destination="map"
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
        <div className="fs-mapwrap">
          <HarborMapCanvas
            harbors={harbors}
            selectedId={selected?.harborId ?? null}
            openCount={openCount}
            onSelect={setSelectedId}
          />

          <div className="fs-map-side">
            {selected ? (
              <HarborDetailCard
                harbor={selected}
                quest={quest}
                onOpenGoals={onOpenGoals}
                onTravel={() => onTravel(selected.harborId)}
              />
            ) : null}

            <div>
              <div className="fs-section-head">
                <h2>All harbors</h2>
              </div>
              <div className="fs-list">
                {harbors.map((h) => {
                  const active = h.harborId === selected?.harborId;
                  return (
                    <button
                      key={h.harborId}
                      type="button"
                      className={`fs-list-row fs-map-row${active ? " on" : ""}`}
                      onClick={() => setSelectedId(h.harborId)}
                    >
                      <span className={`fs-thumb ${h.current ? "teal" : "mute"}`}>
                        <FsIcon name={h.current ? "map" : "lock"} size={18} />
                      </span>
                      <div className="grow" style={{ textAlign: "left" }}>
                        <div className="t" style={!h.unlocked && !h.current ? { color: "var(--muted)" } : undefined}>
                          {h.name}
                        </div>
                        <div className="s">{mapListSubtitle(h, quest)}</div>
                      </div>
                      {h.current ? (
                        <FsChip tone="teal" label={t("map.youAreHere")} />
                      ) : h.unlocked ? (
                        <FsChip tone="leaf" label={t("map.ready")} />
                      ) : (
                        <FsIcon name="chev" size={16} className="sm" />
                      )}
                    </button>
                  );
                })}
              </div>
            </div>

            <p className="s" style={{ color: "var(--muted)" }}>
              {t("map.blurb")}
            </p>
            <div className="fs-map-iap">
              {fullHarborUnlock ? (
                <span className="s" style={{ color: "var(--teal-press)", fontWeight: 600 }}>
                  {t("map.allUnlocked")}
                </span>
              ) : (
                <FsButton label={t("map.unlockAll")} style="primary" onClick={onUnlockAll} />
              )}
              <FsButton label={t("common.restore")} style="ghost" onClick={onRestoreUnlock} />
            </div>
          </div>
        </div>
      </WebDestinationShell>
    </div>
  );
}
