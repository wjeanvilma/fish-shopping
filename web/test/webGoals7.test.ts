import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import type { DailyGoalView, QuestView } from "../src/engine";
import {
  WEB_GOALS_MARKER,
  WEB_GOALS_PHASE,
  goalsClaimTotal,
  goalsClaimables,
  goalsStreakBonus,
  localMidnightResetLabel,
  pickMainQuest,
  questProgressPct,
} from "../src/ui/GoalsDestination";
import { destinationTitleKey, usesDesktopShell } from "../src/ui/shell";

const root = resolve(__dirname, "../..");

describe("Web Goals Phase 7", () => {
  it("locks goals helpers", () => {
    expect(WEB_GOALS_PHASE).toBe(7);
    expect(WEB_GOALS_MARKER).toBe("authored-web-goals-phase-7");
    const quests: QuestView[] = [
      {
        id: "q1",
        name: "Busy harbor",
        description: "Earn coins",
        status: "locked",
        progress: 0,
        goalAtLeast: 250,
        rewardCoins: 120,
        rewardUnlockNames: [],
        reason: null,
      },
      {
        id: "q2",
        name: "Active",
        description: "Go",
        status: "active",
        progress: 198,
        goalAtLeast: 250,
        rewardCoins: 120,
        rewardUnlockNames: ["Moon Cove"],
        reason: null,
      },
    ];
    expect(pickMainQuest(quests)?.id).toBe("q2");
    expect(questProgressPct(198, 250)).toBe(79);
    expect(goalsStreakBonus(5)).toBe(50);
    const dailies: DailyGoalView[] = [
      {
        objectiveId: "a",
        name: "A",
        description: "",
        progress: 5,
        target: 5,
        rewardCoins: 15,
        complete: true,
        claimed: false,
        claimEnabled: true,
      },
      {
        objectiveId: "b",
        name: "B",
        description: "",
        progress: 1,
        target: 3,
        rewardCoins: 18,
        complete: false,
        claimed: false,
        claimEnabled: false,
      },
    ];
    expect(goalsClaimables(dailies)).toHaveLength(1);
    expect(goalsClaimTotal(dailies)).toBe(15);
    expect(localMidnightResetLabel()).toMatch(/\d+h \d+m/);
    expect(usesDesktopShell("goals")).toBe(true);
    expect(destinationTitleKey("goals")).toBe("goals.title");
  });

  it("ships goals CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-quest");
    expect(css).toContain(".fs-streak");
    expect(css).toContain(".fs-days");
    expect(css).toContain(".fs-goal-pl");
    const goals = readFileSync(resolve(root, "web/src/ui/GoalsDestination.tsx"), "utf8");
    expect(goals).toContain("goals.mainQuest");
    expect(goals).toContain("goals.seeOnMap");
    expect(goals).toContain("goals.claimAll");
    const panel = readFileSync(resolve(root, "web/src/ui/QuestLogPanel.tsx"), "utf8");
    expect(panel).toContain("WebDestinationShell");
    expect(panel).toContain("MainQuestCard");
    expect(panel).toContain("a11y.weeklyGoalsSection");
    expect(panel).toContain("a11y.endgameSection");
    expect(panel).toContain("a11y.nestLoanSection");
    expect(panel).toContain("Species journal");
    expect(panel).toContain("goals.more");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("QuestLogPanel");
    expect(app).toContain("onOpenMap");
    expect(app).toContain("host={host}");
  });

  it("keeps goals e2e ids", () => {
    expect(WEB_E2E_IDS.GOALS_WEEKLY).toBe("goals.weekly");
    expect(WEB_E2E_IDS.GOALS_ENDGAME).toBe("goals.endgame");
  });
});
