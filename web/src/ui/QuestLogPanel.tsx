/**
 * Phase 7 — Goals destination matching designs/web/07-goals.html.
 * Main quest + daily board up front; bank / endgame / decor stay under "More".
 */
import { useMemo, useState } from "react";
import type {
  BankView,
  CosmeticIapOfferView,
  DailyGoalView,
  DecorOfferView,
  EndgameChallengeView,
  EndgameTierView,
  PrestigeView,
  QuestView,
  SeasonalEventBannerView,
  SimView,
  TrophySetView,
} from "../engine";
import { cosmeticTitle } from "../engine/cosmeticPresentation";
import type { GameHost } from "../game/GameHost";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";
import { t } from "../i18n/strings";
import { formatCoins, formatRushSeconds, prestigeRewardBits } from "./hudFormat";
import {
  DailyGoalRow,
  MainQuestCard,
  StreakCard,
  WEB_GOALS_MARKER,
  WEB_GOALS_PHASE,
  goalsClaimTotal,
  goalsClaimables,
  goalsStreakBonus,
  localMidnightResetLabel,
  pickMainQuest,
} from "./GoalsDestination";
import {
  FsButton,
  WebDestinationShell,
  buildShellNavGroups,
  dayWeatherLabel,
  shellNavFromHost,
} from "./shell";
import { harborMenuDay, harborMenuReputationStars } from "./HarborMenuDrawer";
import { harborDockBadgeCount } from "./HarborPlayChrome";

export {
  WEB_GOALS_PHASE,
  WEB_GOALS_MARKER,
  pickMainQuest,
  goalsClaimables,
  goalsClaimTotal,
  goalsStreakBonus,
  localMidnightResetLabel,
} from "./GoalsDestination";

export function QuestLogPanel({
  v,
  host,
  quests,
  prestigeUnlocked,
  prestigeLockedReason,
  harborRating,
  prestige,
  unlockedCosmetics,
  seasonalEvent,
  bank,
  coins,
  decorOffers,
  cosmeticIapOffers,
  decorPatienceBonusTicks,
  trophySets,
  trophiesCount,
  speciesDiscovered,
  speciesTotal,
  onOpenSpeciesBook,
  onPurchaseDecor,
  onPurchaseIapCosmetic,
  onRestorePurchases,
  equippedCosmeticId,
  previewCosmeticId,
  onEquipCosmetic,
  onUnequipCosmetic,
  onPreviewCosmetic,
  onClearPreview,
  onTakeLoan,
  onRepayLoan,
  onSetCoinGoal,
  dailyLoginStreak,
  dailyGoals,
  onClaimDailyGoal,
  weeklyGoals,
  onClaimWeeklyGoal,
  endgameUnlocked,
  endgameLockedReason,
  endgameMarkCount,
  endgameCrestCount,
  endgameTiers,
  endgameChallenges,
  onClose,
  onOpenMap,
}: {
  v: SimView;
  host: GameHost;
  quests: QuestView[];
  prestigeUnlocked: boolean;
  prestigeLockedReason: string | null;
  harborRating: number;
  prestige: PrestigeView[];
  unlockedCosmetics: string[];
  seasonalEvent: SeasonalEventBannerView | null;
  bank: BankView;
  coins: number;
  decorOffers: DecorOfferView[];
  cosmeticIapOffers: CosmeticIapOfferView[];
  decorPatienceBonusTicks: number;
  trophySets: TrophySetView[];
  trophiesCount: number;
  speciesDiscovered: number;
  speciesTotal: number;
  onOpenSpeciesBook: () => void;
  onPurchaseDecor: (decorId: string) => void;
  onPurchaseIapCosmetic: (sku: string) => void;
  onRestorePurchases: () => void;
  equippedCosmeticId: string | null;
  previewCosmeticId: string | null;
  onEquipCosmetic: (cosmeticId: string) => void;
  onUnequipCosmetic: () => void;
  onPreviewCosmetic: (cosmeticId: string) => void;
  onClearPreview: () => void;
  onTakeLoan: (productId?: string | null) => void;
  onRepayLoan: () => void;
  onSetCoinGoal: (amount: number) => void;
  dailyLoginStreak: number;
  dailyGoals: DailyGoalView[];
  onClaimDailyGoal: (objectiveId: string) => void;
  weeklyGoals: DailyGoalView[];
  onClaimWeeklyGoal: (objectiveId: string) => void;
  endgameUnlocked: boolean;
  endgameLockedReason: string | null;
  endgameMarkCount: number;
  endgameCrestCount: number;
  endgameTiers: EndgameTierView[];
  endgameChallenges: EndgameChallengeView[];
  onClose: () => void;
  onOpenMap: () => void;
}) {
  const [moreOpen, setMoreOpen] = useState(false);
  const mainQuest = useMemo(() => pickMainQuest(quests), [quests]);
  const claimable = useMemo(() => goalsClaimables(dailyGoals), [dailyGoals]);
  const claimTotal = goalsClaimTotal(dailyGoals);
  const streakBonus = goalsStreakBonus(dailyLoginStreak);
  const resetMeta = t("goals.resetsIn", { time: localMidnightResetLabel() });

  const upgradesBadge = harborDockBadgeCount(v.upgrades, "upgrades");
  const goalsBadge = harborDockBadgeCount(v.dailyGoals, "goals");
  const jobsActive = v.activeContracts.length;
  const groups = buildShellNavGroups(shellNavFromHost(host), {
    active: "goals",
    bagTrailing: t("menu.fill", { used: v.bagUsedUnits, total: v.bagCapacityUnits }),
    upgradesBadge,
    goalsBadge,
    jobsTrailing: jobsActive > 0 ? t("menu.jobsActive", { count: jobsActive }) : undefined,
    speciesTrailing: t("menu.fill", {
      used: v.speciesBook.discovered,
      total: v.speciesBook.total,
    }),
  });

  const title = t("goals.title");
  const weather = dayWeatherLabel(v.dayPartName, v.weatherName, v.tidePhaseName);

  return (
    <div
      className="fs-shell-root"
      data-web-goals-phase={WEB_GOALS_PHASE}
      data-web-goals-marker={WEB_GOALS_MARKER}
      role="dialog"
      aria-modal="true"
      aria-label={title}
    >
      <WebDestinationShell
        destination="goals"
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
        <div className="fs-cols c12">
          {mainQuest ? <MainQuestCard quest={mainQuest} onOpenMap={onOpenMap} /> : null}
          <div>
            <div className="fs-section-head">
              <h2>{t("goals.daily")}</h2>
              <span className="meta">{resetMeta}</span>
            </div>
            <StreakCard
              streak={dailyLoginStreak}
              bonus={streakBonus}
              claimCount={claimable.length}
              claimCoins={claimTotal}
              onClaimAll={() => claimable.forEach((g) => onClaimDailyGoal(g.objectiveId))}
            />
            <div className="fs-list" style={{ marginTop: 12 }} aria-label={t("a11y.dailyGoalsSection")}>
              {dailyGoals.length === 0 ? (
                <div className="fs-list-row">
                  <div className="grow s">{t("goals.syncClock")}</div>
                </div>
              ) : (
                dailyGoals.map((g) => (
                  <DailyGoalRow
                    key={g.objectiveId}
                    goal={g}
                    onClaim={() => onClaimDailyGoal(g.objectiveId)}
                  />
                ))
              )}
            </div>
          </div>
        </div>

        <div style={{ marginTop: 24 }}>
          <FsButton
            label={moreOpen ? t("common.close") : t("goals.more")}
            style="ghost"
            onClick={() => setMoreOpen((o) => !o)}
          />
        </div>

        {moreOpen ? (
          <ul className="upgrade-list" style={{ marginTop: 16 }}>
            <li
              aria-label={t("a11y.weeklyGoalsSection")}
              aria-live="polite"
              data-testid={WEB_E2E_IDS.GOALS_WEEKLY}
            >
              <div className="grow">
                <strong>{t("a11y.weeklyGoalsSection")}</strong>
                <div className="small muted">{t("goals.weeklyEmpty")}</div>
                <div className="small muted">{t("a11y.weeklyGoalsLive")}</div>
              </div>
              <span className="num">{weeklyGoals.length > 0 ? weeklyGoals.length : "—"}</span>
            </li>
            {weeklyGoals.map((g) => (
              <li key={`weekly:${g.objectiveId}`}>
                <div className="grow">
                  <strong>{g.name}</strong>
                  <div className="small">{g.description}</div>
                  <div className="small reward">Reward: {formatCoins(g.rewardCoins)}</div>
                </div>
                {g.claimed ? (
                  <span className="owned">Claimed</span>
                ) : g.claimEnabled ? (
                  <button className="button" onClick={() => onClaimWeeklyGoal(g.objectiveId)}>
                    Claim
                  </button>
                ) : (
                  <span className="num">
                    {g.progress}/{g.target}
                  </span>
                )}
              </li>
            ))}
            <li aria-label={t("a11y.endgameSection")} data-testid={WEB_E2E_IDS.GOALS_ENDGAME}>
              <div className="grow">
                <strong>{t("a11y.endgameSection")}</strong>
                {!endgameUnlocked ? (
                  <div className="small danger">{endgameLockedReason ?? t("endgame.locked")}</div>
                ) : (
                  <div className="small reward">
                    {t("endgame.marks")} {endgameMarkCount} · {t("endgame.crests")} {endgameCrestCount}
                  </div>
                )}
              </div>
              <span className={endgameUnlocked ? "owned" : "muted"}>
                {endgameUnlocked ? "Open" : "Locked"}
              </span>
            </li>
            {endgameUnlocked &&
              endgameTiers.map((tier) => (
                <li key={tier.id}>
                  <div className="grow">
                    <strong>{tier.name}</strong>
                    <div className="small">{tier.description}</div>
                  </div>
                  <span className="num">{tier.status}</span>
                </li>
              ))}
            {endgameUnlocked &&
              endgameChallenges.map((ch) => (
                <li key={ch.id}>
                  <div className="grow">
                    <strong>{ch.name}</strong>
                    <div className="small">{ch.description}</div>
                    <div className="small reward">Reward: {formatCoins(ch.rewardCoins)}</div>
                  </div>
                  <span className="num">
                    {ch.status === "completed" ? "Done" : `${ch.progress}/${ch.goalAtLeast}`}
                  </span>
                </li>
              ))}
            {seasonalEvent ? (
              <li aria-label={t("a11y.festivalSection")}>
                <div className="grow">
                  <strong>{seasonalEvent.name}</strong>
                  <div className="small muted">{t("a11y.festivalSection")}</div>
                  <div className="small">{seasonalEvent.description}</div>
                  <div className="small reward">
                    {formatRushSeconds(seasonalEvent.ticksRemaining)}s left
                    {seasonalEvent.banner ? ` · ${seasonalEvent.banner}` : ""}
                    {` · Crowd ×${(seasonalEvent.customerSpawnMultPermille / 1000).toFixed(2)}`}
                    {` · Prices ×${(seasonalEvent.priceMultPermille / 1000).toFixed(2)}`}
                  </div>
                </div>
                <span className="num">Event</span>
              </li>
            ) : null}
            <li aria-label={t("a11y.bankSection")} data-testid={WEB_E2E_IDS.NEST_LOANS}>
              <div className="grow">
                <strong>{t("bank.title")}</strong>
                {!bank.unlocked ? (
                  <div className="small danger">{bank.lockedReason ?? "Locked"}</div>
                ) : bank.loanOwed > 0 ? (
                  <>
                    <div className="small">
                      Owed {formatCoins(bank.loanOwed)}
                      {bank.loanOverdue
                        ? " · overdue (auto-collect)"
                        : ` · due in ${formatRushSeconds(bank.loanDueTicksLeft)}s`}
                    </div>
                    <button className="button" disabled={!bank.canRepayLoan} onClick={onRepayLoan}>
                      Repay · up to {formatCoins(Math.min(coins, bank.loanOwed))}
                    </button>
                  </>
                ) : (
                  (bank.loanProducts?.length
                    ? bank.loanProducts
                    : [
                        {
                          id: "loan.legacy",
                          name: "Pier loan",
                          description: "",
                          principal: bank.loanPrincipal,
                          repayAmount: bank.repayAmount,
                          termTicks: bank.termTicks,
                          unlocked: bank.canTakeLoan,
                          lockedReason: null,
                          canTake: bank.canTakeLoan,
                        },
                      ]
                  ).map((product) => {
                    const nestLoan =
                      product.id === "loan.nest_ember" || product.id === "loan.saffron_crest";
                    return (
                      <div
                        key={product.id}
                        style={{ marginTop: 6 }}
                        data-nest-loan={nestLoan ? product.id : undefined}
                        aria-label={nestLoan ? t("a11y.nestLoanSection") : undefined}
                      >
                        <div className="small">
                          <strong>{product.name}</strong>
                          {" · "}Borrow {formatCoins(product.principal)} · repay{" "}
                          {formatCoins(product.repayAmount)} in {formatRushSeconds(product.termTicks)}s
                          {nestLoan ? (
                            <span className="small muted"> · {t("bank.nestLoanBadge")}</span>
                          ) : null}
                        </div>
                        {product.lockedReason ? (
                          <div className="small danger">{product.lockedReason}</div>
                        ) : null}
                        <button
                          className="button"
                          disabled={!product.canTake}
                          onClick={() => onTakeLoan(product.id)}
                        >
                          Take {product.name} · {formatCoins(product.principal)}
                        </button>
                      </div>
                    );
                  })
                )}
              </div>
              <span className="num">Bank</span>
            </li>
            <li>
              <div className="grow">
                <strong>Coin goal</strong>
                <div className="small">
                  {bank.coinGoal > 0
                    ? bank.coinGoalCelebrated
                      ? `Reached ${formatCoins(bank.coinGoal)}`
                      : `${formatCoins(coins)} / ${formatCoins(bank.coinGoal)}`
                    : "Pick a savings target"}
                </div>
                <div className="row wrap" style={{ gap: 6, marginTop: 6 }}>
                  {bank.goalPresets.map((amount) => (
                    <button
                      key={amount}
                      className={`button ghost${bank.coinGoal === amount ? " active" : ""}`}
                      onClick={() => onSetCoinGoal(amount)}
                    >
                      {formatCoins(amount)}
                    </button>
                  ))}
                  {bank.coinGoal > 0 ? (
                    <button className="button ghost" onClick={() => onSetCoinGoal(0)}>
                      Clear
                    </button>
                  ) : null}
                </div>
              </div>
              <span className="num">Goal</span>
            </li>
            <li>
              <div className="grow">
                <strong>Species journal</strong>
                <div className="small">
                  {speciesDiscovered}/{speciesTotal} discovered
                </div>
                <button className="button" onClick={onOpenSpeciesBook}>
                  Open journal <kbd>B</kbd>
                </button>
              </div>
              <span className="num">
                {speciesDiscovered}/{speciesTotal}
              </span>
            </li>
            <li aria-label={t("a11y.trophySection")}>
              <div className="grow">
                <strong>{t("trophy.title")}</strong>
                <div className="small">{trophiesCount} species mounted</div>
              </div>
              <span className="num">{trophiesCount}</span>
            </li>
            {trophySets.map((set) => (
              <li key={set.id}>
                <div className="grow">
                  <strong>{set.name}</strong>
                  <div className="small">{set.description}</div>
                </div>
                <span className={set.completed ? "owned" : "num"}>
                  {set.completed ? "Done" : `${set.mounted}/${set.total}`}
                </span>
              </li>
            ))}
            {quests.map((q) => {
              const rewardBits = [
                ...(q.rewardCoins > 0 ? [`${formatCoins(q.rewardCoins)} coins`] : []),
                ...q.rewardUnlockNames.map((n) => `Unlock ${n}`),
              ];
              return (
                <li key={q.id}>
                  <div className="grow">
                    <strong>{q.name}</strong>
                    <div className="small">{q.description}</div>
                    {rewardBits.length > 0 ? (
                      <div className="small reward">Reward: {rewardBits.join(" · ")}</div>
                    ) : null}
                  </div>
                  <span className={q.status === "completed" ? "owned" : "num"}>
                    {q.status === "completed"
                      ? "Done"
                      : q.status === "locked"
                        ? "Locked"
                        : `${q.progress}/${q.goalAtLeast}`}
                  </span>
                </li>
              );
            })}
            <li>
              <div className="grow">
                <strong>Prestige</strong>
                {!prestigeUnlocked ? (
                  <div className="small danger">{prestigeLockedReason ?? "Locked"}</div>
                ) : (
                  <div className="small reward">
                    Harbor rating {"★".repeat(Math.max(0, Math.min(5, harborRating)))}
                  </div>
                )}
              </div>
            </li>
            {prestigeUnlocked &&
              prestige.map((p) => {
                const rewardBits = prestigeRewardBits(p);
                return (
                  <li key={p.id}>
                    <div className="grow">
                      <strong>{p.name}</strong>
                      <div className="small">{p.description}</div>
                      {rewardBits.length > 0 ? (
                        <div className="small reward">Reward: {rewardBits.join(" · ")}</div>
                      ) : null}
                    </div>
                    <span className={p.status === "completed" ? "owned" : "num"}>
                      {p.status === "completed"
                        ? "Done"
                        : p.status === "locked"
                          ? "Locked"
                          : `${p.progress}/${p.goalAtLeast}`}
                    </span>
                  </li>
                );
              })}
            <li aria-label={t("a11y.decorSection")}>
              <div className="grow">
                <strong>{t("decor.title")}</strong>
                <div className="small muted">
                  Placable cosmetics
                  {decorPatienceBonusTicks > 0
                    ? ` · +${decorPatienceBonusTicks} customer patience`
                    : ""}
                </div>
              </div>
            </li>
            {decorOffers.map((d) => (
              <li key={d.id}>
                <div className="grow">
                  <strong>{d.name}</strong>
                  <div className="small">{d.description}</div>
                  <div className="small reward">
                    +{d.patienceBonusTicks} patience · {formatCoins(d.cost)} coins
                  </div>
                </div>
                {d.status === "owned" ? (
                  <span className="owned">Owned</span>
                ) : (
                  <button
                    className="button"
                    disabled={!d.canAfford}
                    onClick={() => onPurchaseDecor(d.id)}
                  >
                    Buy
                  </button>
                )}
              </li>
            ))}
            <li>
              <div className="grow">
                <strong>Harbor cosmetics</strong>
                <div className="small muted">
                  Optional paid banners · visual only · never change rates
                </div>
                <button className="button ghost" onClick={onRestorePurchases} style={{ marginTop: 6 }}>
                  Restore purchases
                </button>
              </div>
              <span className="num">IAP</span>
            </li>
            {cosmeticIapOffers.map((c) => {
              const owned = c.status === "owned";
              const equipped = equippedCosmeticId === c.grantsCosmetic;
              const previewing = previewCosmeticId === c.grantsCosmetic;
              return (
                <li key={c.id}>
                  <div className="grow">
                    <strong>{c.title}</strong>
                    <div className="small">{c.description}</div>
                    <div className="quality-row" style={{ marginTop: 6, flexWrap: "wrap", gap: 6 }}>
                      <button
                        className="button ghost"
                        onClick={() =>
                          previewing ? onClearPreview() : onPreviewCosmetic(c.grantsCosmetic)
                        }
                      >
                        {previewing ? "Clear preview" : "Preview"}
                      </button>
                      {owned ? (
                        <button
                          className="button"
                          onClick={() =>
                            equipped ? onUnequipCosmetic() : onEquipCosmetic(c.grantsCosmetic)
                          }
                        >
                          {equipped ? "Unequip" : "Equip"}
                        </button>
                      ) : (
                        <button className="button" onClick={() => onPurchaseIapCosmetic(c.sku)}>
                          Buy
                        </button>
                      )}
                    </div>
                  </div>
                  <span className={owned ? "owned" : "num"}>{owned ? "Owned" : "IAP"}</span>
                </li>
              );
            })}
            {unlockedCosmetics
              .filter((id) => !cosmeticIapOffers.some((c) => c.grantsCosmetic === id))
              .map((id) => {
                const equipped = equippedCosmeticId === id;
                const previewing = previewCosmeticId === id;
                return (
                  <li key={id}>
                    <div className="grow">
                      <strong>{cosmeticTitle(id)}</strong>
                      <div className="small muted">Unlocked banner · visual only</div>
                      <div className="quality-row" style={{ marginTop: 6, flexWrap: "wrap", gap: 6 }}>
                        <button
                          className="button ghost"
                          onClick={() => (previewing ? onClearPreview() : onPreviewCosmetic(id))}
                        >
                          {previewing ? "Clear preview" : "Preview"}
                        </button>
                        <button
                          className="button"
                          onClick={() => (equipped ? onUnequipCosmetic() : onEquipCosmetic(id))}
                        >
                          {equipped ? "Unequip" : "Equip"}
                        </button>
                      </div>
                    </div>
                    <span className="owned">Owned</span>
                  </li>
                );
              })}
          </ul>
        ) : null}
      </WebDestinationShell>
    </div>
  );
}
