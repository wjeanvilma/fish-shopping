import { useEffect, useRef, useState, type CSSProperties, type RefObject } from "react";
import type { ActiveContractView, AutomationIssueView, BaitOfferView, BankView, BusinessDashboardView, ContextCard, ContractOfferView, CosmeticIapOfferView, DailyGoalView, DecorOfferView, HarborMapEntryView, OfflineReport, PrestigeView, QuestView, SeasonalEventBannerView, SimView, SpeciesBookView, StaffGearView, StaffHireView, StationView, TrophySetView, UpgradeView, WarehouseView, WorkerView } from "../engine";
import { VOLUME_STEPS } from "../audio/audioBus";
import type { GameSettings, JoystickScale, SaveStatusView } from "../game/settingsStore";
import { t } from "../i18n/strings";
import { GameHost, type HostState } from "../game/GameHost";
import type { CloudConflictView, LocalRecoveryView, SnapshotChoiceRow } from "../game/snapshotChoice";
import {
  accessibilityPreset,
  HUD_TEXT_SCALES,
  hudTextScaleLabel,
  statusShapeFor,
  statusShapeGlyph,
  type HudTextScale,
} from "../presenters/accessibility";
import { controlsHelpLine, desktopKeysHint, tapToMoveHint } from "../presenters/controlQa";
import { PRIVACY_PAGE_PATH, SUPPORT_PAGE_PATH, STORE_SHORT_DESCRIPTION } from "../store/listing";
import { SUPPORT_RESTORE_HELP } from "../engine/supportRunbook";
import {
  LICENSES_SCREEN_INTRO,
  LICENSES_SCREEN_TITLE,
  licensesCatalog,
  ossHeadline,
} from "../store/licenses";
import { formatCoins } from "./hudFormat";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import {
  FsBrandMark,
  FsButton,
  FsChip,
  FsIcon,
  WEB_SHELL_MARKER,
} from "./shell";

export const WEB_WELCOME_PHASE = 1;
export const WEB_WELCOME_MARKER = "authored-web-welcome-phase-1";

export function TitleScreen({ host, state }: { host: GameHost; state: Extract<HostState, { status: "title" }> }) {
  const [titleSettings, setTitleSettings] = useState(false);
  const [showHelp, setShowHelp] = useState(false);

  const startNew = () => {
    if (state.hasSave && !window.confirm(t("title.newGameConfirm"))) return;
    void host.newGame();
  };

  if (state.cloudConflict) {
    return <CloudConflictPanel host={host} conflict={state.cloudConflict} />;
  }
  if (state.localRecovery) {
    return <LocalRecoveryPanel host={host} recovery={state.localRecovery} />;
  }
  if (!state.settings.analyticsConsentDecided) {
    return (
      <div
        className="fs-welcome"
        data-web-welcome-phase={WEB_WELCOME_PHASE}
        data-testid={WEB_E2E_IDS.TITLE_ROOT}
      >
        <WelcomeHeroArt />
        <div className="fs-welcome-panel">
          <div className="fs-welcome-brand">
            <FsBrandMark size={56} />
            <h1 data-testid={WEB_E2E_IDS.TITLE_BRAND}>{t("common.brandName")}</h1>
          </div>
          <p className="fs-welcome-tag">{t("title.analyticsPrompt")}</p>
          <p className="small muted" style={{ marginTop: 12, maxWidth: 440 }}>
            {t("title.analyticsBody")}
          </p>
          <div className="fs-welcome-ctas" style={{ marginTop: 28 }}>
            <FsButton
              label={t("title.allowAnalytics")}
              style="primary"
              large
              data-testid={WEB_E2E_IDS.TITLE_ANALYTICS_ALLOW}
              onClick={() => host.setAnalyticsConsent(true)}
              leading={<FsIcon name="check" size={16} className="sm" />}
            />
            <FsButton
              label={t("title.noThanks")}
              style="ghost"
              large
              data-testid={WEB_E2E_IDS.TITLE_ANALYTICS_DECLINE}
              onClick={() => host.setAnalyticsConsent(false)}
            />
          </div>
        </div>
      </div>
    );
  }

  return (
    <div
      className="fs-welcome"
      data-testid={WEB_E2E_IDS.TITLE_ROOT}
      data-web-welcome-phase={WEB_WELCOME_PHASE}
      data-web-welcome-marker={WEB_WELCOME_MARKER}
      data-web-shell-marker={WEB_SHELL_MARKER}
      role="main"
      aria-label={t("common.brandName")}
    >
      <WelcomeHeroArt />
      <div className="fs-welcome-panel">
        <div className="fs-welcome-brand">
          <FsBrandMark size={56} />
          <h1 data-testid={WEB_E2E_IDS.TITLE_BRAND}>{t("common.brandName")}</h1>
        </div>
        <p className="fs-welcome-tag">{t("landing.tagline")}</p>

        {state.hasSave ? (
          <div className="fs-card fs-welcome-save">
            <div className="fs-welcome-mini" aria-hidden="true">
              <svg viewBox="-4 -8 108 76">
                <path d="M78 30 L99 13 Q94 30 99 47 Z" fill="#1D4F73" />
                <path d="M38 12 Q52 -1 66 12 Z" fill="#1D4F73" />
                <path d="M50 46 Q58 56 64 46 Z" fill="#1D4F73" />
                <path d="M8 30 C22 6 66 4 84 30 C66 56 22 54 8 30 Z" fill="#2F719C" />
                <path d="M14 34 C30 50 62 50 80 33 C60 41 34 42 14 34 Z" fill="#E6EFF4" />
                <circle cx="22" cy="26" r="5" fill="#fff" />
                <circle cx="21" cy="26" r="2.6" fill="#153449" />
              </svg>
            </div>
            <div style={{ flex: 1, minWidth: 0 }}>
              <div className="fs-welcome-t">{t("title.stallName")}</div>
              <div className="fs-welcome-s">
                <FsIcon name="anchor" size={13} className="xs" />
                {t("title.savedHarbor")}
              </div>
            </div>
            {state.settings.cloudSyncEnabled ? (
              <FsChip
                label={t("title.synced")}
                tone="leaf"
                leading={<FsIcon name="cloud" size={13} className="xs" />}
              />
            ) : null}
          </div>
        ) : null}

        <div className={`fs-welcome-ctas${state.hasSave ? "" : " single"}`}>
          {state.hasSave ? (
            <>
              <FsButton
                label={t("common.continue")}
                style="primary"
                large
                data-testid={WEB_E2E_IDS.TITLE_CONTINUE}
                onClick={() => void host.continueGame()}
                leading={<FsIcon name="play" size={16} className="sm" />}
              />
              <FsButton
                label={t("common.newGame")}
                style="ghost"
                large
                data-testid={WEB_E2E_IDS.TITLE_NEW_GAME}
                onClick={startNew}
              />
            </>
          ) : (
            <FsButton
              label={t("common.play")}
              style="primary"
              large
              data-testid={WEB_E2E_IDS.TITLE_PLAY}
              onClick={startNew}
              leading={<FsIcon name="play" size={16} className="sm" />}
            />
          )}
        </div>

        {!state.hasSave ? (
          <p className="fs-welcome-tag" style={{ marginTop: 16, fontSize: 15 }}>
            {t("title.firstSessionHint")}
          </p>
        ) : null}

        <div className="fs-welcome-links">
          <button
            type="button"
            data-testid={WEB_E2E_IDS.TITLE_SETTINGS}
            onClick={() => setTitleSettings(true)}
          >
            <FsIcon name="sliders" size={16} className="sm" />
            {t("nav.settings")}
          </button>
          <button
            type="button"
            data-testid={WEB_E2E_IDS.TITLE_HOW_TO_PLAY}
            onClick={() => setShowHelp((v) => !v)}
          >
            <FsIcon name="help" size={16} className="sm" />
            {t("title.howToPlay")}
          </button>
        </div>

        {showHelp ? <div className="fs-welcome-help">{controlsHelpLine()}</div> : null}

        <div className="fs-welcome-keys">
          <span>
            <kbd>W</kbd>
            <kbd>A</kbd>
            <kbd>S</kbd>
            <kbd>D</kbd>
            {t("title.keysMove")}
          </span>
          <span>
            <kbd>U</kbd>
            {t("title.keysUpgrades")}
          </span>
        </div>
      </div>

      {titleSettings ? (
        <div className="fs-welcome-settings" onClick={() => setTitleSettings(false)}>
          <div className="fs-card" role="dialog" aria-modal="true" aria-label={t("settings.title")} onClick={(e) => e.stopPropagation()}>
            <h2 style={{ margin: 0, font: "700 22px/1.2 var(--display)" }}>{t("settings.title")}</h2>
            <p className="small muted" style={{ margin: 0 }}>{t("title.settingsHint")}</p>
            <div className="fs-row">
              <span>{t("settings.mute")}</span>
              <input
                type="checkbox"
                checked={state.settings.muted}
                onChange={(e) => host.updateSettings({ muted: e.target.checked })}
                aria-label={t("settings.mute")}
              />
            </div>
            <div className="fs-row">
              <span>{t("title.allowAnalytics")}</span>
              <input
                type="checkbox"
                checked={state.settings.analyticsConsent}
                onChange={(e) => host.setAnalyticsConsent(e.target.checked)}
                aria-label={t("title.allowAnalytics")}
              />
            </div>
            <FsButton
              label={t("common.close")}
              style="soft"
              large
              onClick={() => setTitleSettings(false)}
            />
          </div>
        </div>
      ) : null}
    </div>
  );
}

/** Hero art matching designs/web/01-welcome.html pier sunrise. */
export function WelcomeHeroArt() {
  return (
    <div className="fs-welcome-art" aria-hidden="true">
      <svg className="fs-hero-art" viewBox="0 0 390 480" preserveAspectRatio="xMidYMax slice">
        <defs>
          <linearGradient id="wsky" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0" stopColor="#BFE4F3" />
            <stop offset=".62" stopColor="#FFE6C8" />
          </linearGradient>
          <linearGradient id="wsea" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0" stopColor="#7CC4DD" />
            <stop offset="1" stopColor="#3F9CC2" />
          </linearGradient>
          <linearGradient id="wfade" x1="0" y1="0" x2="0" y2="1">
            <stop offset="0" stopColor="#F6F8F9" stopOpacity="0" />
            <stop offset="1" stopColor="#F6F8F9" />
          </linearGradient>
        </defs>
        <rect width="390" height="300" fill="url(#wsky)" />
        <circle cx="285" cy="258" r="78" fill="#FFD9A0" opacity=".35" />
        <circle cx="285" cy="258" r="46" fill="#FFC978" />
        <path d="M0 268 C60 240 120 250 170 262 S270 246 390 262 V300 H0Z" fill="#A9D3C7" />
        <path d="M180 280 C240 262 300 272 390 266 V300 H180Z" fill="#8CC2B5" />
        <rect y="290" width="390" height="190" fill="url(#wsea)" />
        <path d="M200 330 q8-5 16 0 t16 0M330 380 q8-5 16 0 t16 0M240 420 q8-5 16 0 t16 0" stroke="#fff" strokeWidth="2" fill="none" opacity=".6" strokeLinecap="round" />
        <path d="M90 70 q6-6 12 0 q6-6 12 0M250 110 q5-5 10 0 q5-5 10 0M150 140 q4-4 8 0 q4-4 8 0" stroke="#153449" strokeWidth="2.2" fill="none" strokeLinecap="round" opacity=".55" />
        <rect x="18" y="340" width="7" height="140" fill="#8D6237" />
        <rect x="80" y="340" width="7" height="140" fill="#8D6237" />
        <rect x="142" y="340" width="7" height="140" fill="#8D6237" />
        <rect x="204" y="340" width="7" height="140" fill="#8D6237" />
        <rect x="0" y="328" width="232" height="16" rx="3" fill="#B9864F" />
        <rect x="0" y="340" width="232" height="5" fill="#946535" />
        <rect x="44" y="254" width="160" height="76" rx="6" fill="#FFFFFF" />
        <rect x="58" y="274" width="132" height="40" rx="5" fill="#E7F2F6" />
        <rect x="52" y="312" width="144" height="10" rx="3" fill="#F2E6D2" />
        <rect x="34" y="232" width="20" height="24" fill="#E0684F" />
        <rect x="54" y="232" width="20" height="24" fill="#FFFFFF" />
        <rect x="74" y="232" width="20" height="24" fill="#E0684F" />
        <rect x="94" y="232" width="20" height="24" fill="#FFFFFF" />
        <rect x="114" y="232" width="20" height="24" fill="#E0684F" />
        <rect x="134" y="232" width="20" height="24" fill="#FFFFFF" />
        <rect x="154" y="232" width="20" height="24" fill="#E0684F" />
        <rect x="174" y="232" width="20" height="24" fill="#FFFFFF" />
        <rect x="194" y="232" width="20" height="24" fill="#E0684F" />
        <rect x="30" y="226" width="188" height="9" rx="4.5" fill="#B3412E" />
        <rect x="74" y="190" width="100" height="32" rx="10" fill="#153449" />
        <text x="124" y="212" textAnchor="middle" fontFamily="Bricolage Grotesque, DM Sans, system-ui" fontWeight="800" fontSize="16" letterSpacing="2" fill="#F2C66C">FISH</text>
        <g transform="translate(296,338)">
          <path d="M0 18h70l-9 15H9z" fill="#FFFFFF" />
          <path d="M0 18h70l-3 5H3z" fill="#008F95" />
          <path d="M34 -14v32M34 -12l22 26H34z" fill="#FFF7E8" stroke="#153449" strokeWidth="1.6" strokeLinejoin="round" />
        </g>
        <rect y="400" width="390" height="80" fill="url(#wfade)" />
      </svg>
    </div>
  );
}

/** Helpers for Phase 1 tests. */
export function welcomeShowsSaveCard(hasSave: boolean): boolean {
  return hasSave;
}

export function welcomeCtaLayout(hasSave: boolean): "split" | "single" {
  return hasSave ? "split" : "single";
}

export function SnapshotChoiceCard({ row }: { row: SnapshotChoiceRow }) {
  return (
    <div className={`snapshot-choice${row.recommended ? " recommended" : ""}`}>
      <div className="snapshot-choice-head">
        <strong>{row.sourceLabel}</strong>
        {row.recommended ? <span className="small muted">Recommended</span> : null}
      </div>
      <div className="num">{row.harborName}</div>
      <div className="num">{formatCoins(row.coins)} coins · {row.playtimeLabel} play</div>
      <div className="small muted">{row.savedAtLabel}</div>
    </div>
  );
}

export function CloudConflictPanel({ host, conflict }: { host: GameHost; conflict: CloudConflictView }) {
  const recommendedRemote = conflict.recommended === "remote";
  const reasonLabel = conflict.reasonCode
    ? `${conflict.reason} · ${conflict.reasonCode}`
    : conflict.reason;
  return (
    <div className="center">
      <div
        className="panel center-card"
        role="dialog"
        aria-modal="true"
        aria-label={t("cloud.chooseSave")}
        aria-describedby="cloud-conflict-live"
      >
        <h2>{t("cloud.chooseSave")}</h2>
        <p
          id="cloud-conflict-live"
          className="small muted"
          role="alert"
          aria-live="assertive"
          aria-label={t("a11y.cloudConflictLive")}
        >
          {t("cloud.differsHint", { reason: reasonLabel })}
        </p>
        {conflict.diffHints.length > 0 ? (
          <ul className="small muted conflict-diff-hints" aria-label={t("a11y.cloudConflictSection")}>
            {conflict.diffHints.map((hint) => (
              <li key={hint}>{hint}</li>
            ))}
          </ul>
        ) : null}
        <p className="small muted">
          {t("cloud.severity")}: {conflict.severity}
          {conflict.ageSkewMs > 0
            ? ` · ${t("cloud.ageSkew")} ${Math.trunc(conflict.ageSkewMs / 1000)}s`
            : ""}
        </p>
        <p className="small muted" aria-label={t("a11y.nestConflictSection")}>
          {t("cloud.preferredSide")}: {conflict.preferredSide}
          {` · ${t("cloud.conflictScore")} ${conflict.conflictScore}`}
        </p>
        {conflict.nestConflictHint ? (
          <p className="small muted" aria-live="polite" aria-label={t("a11y.nestConflictLive")}>
            {t("cloud.nestConflictHint")}: {conflict.nestConflictHint}
          </p>
        ) : null}
        {conflict.syncDiagnostics.length > 0 ? (
          <ul className="small muted conflict-sync-diagnostics" aria-label={t("cloud.syncDiagnostics")}>
            {conflict.syncDiagnostics.map((line) => (
              <li key={line}>{line}</li>
            ))}
          </ul>
        ) : null}
        <div className="snapshot-choice-list">
          <SnapshotChoiceCard row={conflict.local} />
          <SnapshotChoiceCard row={conflict.remote} />
        </div>
        <div className="title-actions">
          <button
            className="button"
            onClick={() => void host.resolveCloudConflict(recommendedRemote ? "remote" : "local")}
          >
            {recommendedRemote ? t("cloud.useCloudRecommended") : t("cloud.useDeviceRecommended")}
          </button>
          <button
            className="button ghost"
            onClick={() => void host.resolveCloudConflict(recommendedRemote ? "local" : "remote")}
          >
            {recommendedRemote ? t("cloud.useDeviceInstead") : t("cloud.useCloudInstead")}
          </button>
        </div>
      </div>
    </div>
  );
}

export function LocalRecoveryPanel({ host, recovery }: { host: GameHost; recovery: LocalRecoveryView }) {
  return (
    <div className="center">
      <div className="panel center-card" role="dialog" aria-modal="true" aria-label="Recover save">
        <h2>Recover save</h2>
        <p className="small muted">{recovery.reason}</p>
        <div className="snapshot-choice-list">
          <SnapshotChoiceCard row={recovery.previous} />
        </div>
        <div className="title-actions">
          <button className="button" onClick={() => void host.confirmLocalRecovery()}>
            Recover previous backup
          </button>
          <button className="button ghost" onClick={() => host.dismissLocalRecovery()}>
            Cancel
          </button>
        </div>
      </div>
    </div>
  );
}

