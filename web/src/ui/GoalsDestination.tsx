/**
 * Phase 7 — Goals destination helpers + PNG shell pieces (designs/web/07-goals.html).
 * Mirrors Android QuestLogPanel main-quest / daily / streak layout.
 */
import type { DailyGoalView, QuestView } from "../engine";
import { t } from "../i18n/strings";
import { formatCoins } from "./hudFormat";
import { FsButton, FsCoinIcon, FsIcon, type FsIconName } from "./shell";

export const WEB_GOALS_PHASE = 7;
export const WEB_GOALS_MARKER = "authored-web-goals-phase-7";

export function pickMainQuest(quests: QuestView[]): QuestView | null {
  return (
    quests.find((q) => q.status === "active") ??
    quests.find((q) => q.status !== "completed") ??
    quests[0] ??
    null
  );
}

export function goalsClaimables(dailyGoals: DailyGoalView[]): DailyGoalView[] {
  return dailyGoals.filter((g) => g.claimEnabled);
}

export function goalsClaimTotal(dailyGoals: DailyGoalView[]): number {
  return goalsClaimables(dailyGoals).reduce((n, g) => n + g.rewardCoins, 0);
}

export function goalsStreakBonus(dailyLoginStreak: number): number {
  return Math.max(0, dailyLoginStreak) * 10;
}

export function localMidnightResetLabel(now = new Date()): string {
  const midnight = new Date(now);
  midnight.setHours(24, 0, 0, 0);
  const ms = Math.max(0, midnight.getTime() - now.getTime());
  const hours = Math.floor(ms / 3_600_000);
  const minutes = Math.floor((ms % 3_600_000) / 60_000);
  return `${hours}h ${minutes}m`;
}

export function questProgressPct(progress: number, goalAtLeast: number): number {
  const target = Math.max(1, goalAtLeast);
  return Math.min(100, Math.max(0, Math.round((progress / target) * 100)));
}

export function dailyGoalThumb(goal: DailyGoalView): { tone: string; icon: FsIconName } {
  const hay = `${goal.name} ${goal.description}`.toLowerCase();
  if (/catch|fish|haul|dawn|reel|timing/.test(hay)) return { tone: "sea", icon: "fish" };
  if (/stock|counter|pad|portion|sale/.test(hay)) return { tone: "teal", icon: "store" };
  if (/job|contract|deliver/.test(hay)) return { tone: "gold", icon: "jobs" };
  if (/staff|hire|shift/.test(hay)) return { tone: "coral", icon: "users" };
  if (/perfect|target|goal/.test(hay)) return { tone: "leaf", icon: "target" };
  return { tone: "sea", icon: "target" };
}

export function MainQuestCard({
  quest,
  onOpenMap,
}: {
  quest: QuestView;
  onOpenMap: () => void;
}) {
  const pct = questProgressPct(quest.progress, quest.goalAtLeast);
  const mapUnlock = quest.rewardUnlockNames.find((n) =>
    /cove|harbor|map|route/i.test(n),
  );
  const otherUnlock = quest.rewardUnlockNames.find((n) => n !== mapUnlock);
  return (
    <div className="fs-quest">
      <svg className="wave" viewBox="0 0 24 24" aria-hidden="true">
        <path d="M2.5 9c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4 1.5 2-1.5 3-1.5M2.5 15c2 0 2-1.5 4-1.5s2 1.5 4 1.5 2-1.5 4-1.5 2 1.5 4 1.5 2-1.5 3-1.5" />
      </svg>
      <span className="fs-kicker">{t("goals.mainQuest")}</span>
      <h3>{quest.name}</h3>
      <p>{quest.description}</p>
      <div className="fs-quest-bar">
        <i style={{ width: `${pct}%` }} />
      </div>
      <div className="fs-quest-pr">
        <span className="num">
          {t("goals.progressCoins", { progress: quest.progress, target: quest.goalAtLeast })}
        </span>
        <span>{t("goals.percent", { pct })}</span>
      </div>
      <div className="fs-quest-rwl">Rewards</div>
      <div className="fs-quest-rw">
        {quest.rewardCoins > 0 ? (
          <span>
            <FsCoinIcon size={16} /> {formatCoins(quest.rewardCoins)} coins
          </span>
        ) : null}
        {mapUnlock ? (
          <span>
            <FsIcon name="map" size={16} className="sm" /> {mapUnlock}
          </span>
        ) : null}
        {otherUnlock ? (
          <span>
            <FsIcon name="up" size={16} className="sm" /> {otherUnlock}
          </span>
        ) : null}
        {quest.rewardCoins <= 0 && !mapUnlock && !otherUnlock ? (
          <span>
            <FsIcon name="spark" size={16} className="sm" /> {t("goals.reward", { bits: "—" })}
          </span>
        ) : null}
      </div>
      <button type="button" className="fs-quest-map" onClick={onOpenMap}>
        <FsIcon name="map" size={16} className="sm" />
        {t("goals.seeOnMap")}
      </button>
    </div>
  );
}

export function StreakCard({
  streak,
  bonus,
  claimCount,
  claimCoins,
  onClaimAll,
}: {
  streak: number;
  bonus: number;
  claimCount: number;
  claimCoins: number;
  onClaimAll?: () => void;
}) {
  const days = Math.min(7, Math.max(0, streak));
  return (
    <div className="fs-card fs-streak">
      <span className="fl">
        <FsIcon name="flame" size={22} />
      </span>
      <div style={{ flex: 1, minWidth: 0 }}>
        <div className="t">
          {streak > 0
            ? t("goals.streakTitle", { days: streak })
            : t("a11y.dailyGoalsSection")}
        </div>
        <div className="s">
          {streak > 0
            ? t("goals.streakBonus", { bonus })
            : t("goals.syncClock")}
        </div>
        <div className="fs-days" aria-hidden="true">
          {Array.from({ length: 7 }, (_, i) => (
            <i key={i} className={i < days ? "on" : ""} />
          ))}
        </div>
      </div>
      {claimCount > 0 && onClaimAll ? (
        <FsButton
          label={t("goals.claimAll", { count: claimCount, coins: claimCoins })}
          style="gold"
          onClick={onClaimAll}
          leading={<FsIcon name="gift" size={16} className="sm" />}
          className="fs-streak-claim"
        />
      ) : null}
    </div>
  );
}

export function DailyGoalRow({
  goal,
  onClaim,
}: {
  goal: DailyGoalView;
  onClaim: () => void;
}) {
  const thumb = dailyGoalThumb(goal);
  const fill = Math.min(100, Math.max(0, (goal.progress / Math.max(1, goal.target)) * 100));
  const done = goal.complete || fill >= 100;
  return (
    <div className="fs-list-row fs-goal-row" style={{ padding: "15px 18px" }}>
      <span className={`fs-thumb ${thumb.tone}`}>
        <FsIcon name={thumb.icon} size={20} />
      </span>
      <div className="grow">
        <div className="t">{goal.name}</div>
        <div className="s">{goal.description}</div>
        {!goal.claimed ? (
          <div className="fs-goal-pl">
            <span className={`fs-bar thin ${done ? "gold" : ""}`}>
              <i style={{ width: `${fill}%` }} />
            </span>
            <span className="cnt">
              {t("goals.progress", { progress: goal.progress, target: goal.target })}
            </span>
          </div>
        ) : null}
      </div>
      {goal.claimed ? (
        <span className="s">{t("upgrades.owned")}</span>
      ) : goal.claimEnabled ? (
        <FsButton
          label={t("goals.claimPlus", { amount: goal.rewardCoins })}
          style="gold"
          onClick={onClaim}
          className="fs-goal-claim"
        />
      ) : (
        <span className="fs-price">
          <FsCoinIcon size={14} /> {formatCoins(goal.rewardCoins)}
        </span>
      )}
    </div>
  );
}
