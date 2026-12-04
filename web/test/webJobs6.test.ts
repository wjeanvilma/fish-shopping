import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import type { ActiveContractView } from "../src/engine";
import {
  JOBS_MAX_ACTIVE_SLOTS,
  WEB_JOBS_MARKER,
  WEB_JOBS_PHASE,
  formatJobClock,
  jobActionLabel,
  jobProgressDots,
  jobsBoardFull,
} from "../src/ui/JobsDestination";
import { destinationTitleKey, usesDesktopShell } from "../src/ui/shell";

const root = resolve(__dirname, "../..");

function job(partial: Partial<ActiveContractView>): ActiveContractView {
  return {
    contractId: "c1",
    templateId: "t1",
    name: "Sprat crate",
    itemId: "species.sprat",
    itemName: "silver sprat",
    delivered: 0,
    quantity: 5,
    ticksRemaining: 1000,
    payout: 45,
    penalty: 12,
    bagAvailable: 0,
    deliverEnabled: false,
    standing: false,
    standingStreak: 0,
    chainId: null,
    chainStep: 0,
    chainLength: 0,
    ...partial,
  };
}

describe("Web Jobs Phase 6", () => {
  it("locks jobs helpers", () => {
    expect(WEB_JOBS_PHASE).toBe(6);
    expect(WEB_JOBS_MARKER).toBe("authored-web-jobs-phase-6");
    expect(JOBS_MAX_ACTIVE_SLOTS).toBe(2);
    expect(formatJobClock(800)).toBe("0:40");
    expect(formatJobClock(2400)).toBe("2:00");
    expect(jobsBoardFull(2)).toBe(true);
    expect(jobsBoardFull(1)).toBe(false);
    expect(jobProgressDots(3, 5)).toEqual([true, true, true, false, false]);
    expect(jobActionLabel(job({ deliverEnabled: true, bagAvailable: 2, delivered: 3 }))).toContain("2");
    expect(jobActionLabel(job({ deliverEnabled: false, delivered: 1, quantity: 4 }))).toMatch(/3/);
    expect(usesDesktopShell("jobs")).toBe(true);
    expect(destinationTitleKey("jobs")).toBe("jobs.title");
  });

  it("ships jobs CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-job-card");
    expect(css).toContain(".fs-job-dots");
    expect(css).toContain(".fs-job-timer");
    expect(css).toContain(".fs-note.gold");
    const jobs = readFileSync(resolve(root, "web/src/ui/JobsDestination.tsx"), "utf8");
    expect(jobs).toContain("WebDestinationShell");
    expect(jobs).toContain("jobs.active");
    expect(jobs).toContain("jobs.newOffers");
    expect(jobs).toContain("jobs.boardFull");
    expect(jobs).toContain("failStreak");
    expect(jobs).toContain("chainStep");
    expect(jobs).toContain('t("a11y.failStreak"');
    expect(jobs).toContain("WEB_E2E_IDS.CONTRACTS_PANEL");
    const panel = readFileSync(resolve(root, "web/src/ui/ContractsPanel.tsx"), "utf8");
    expect(panel).toContain("failStreak");
    expect(panel).toContain("chainStep");
    expect(panel).toContain('t("a11y.failStreak"');
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("ContractsPanel");
    expect(app).toContain("host={host}");
  });

  it("keeps contracts e2e id", () => {
    expect(WEB_E2E_IDS.CONTRACTS_PANEL).toBe("contracts.panel");
  });
});
