import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import type { WorkerView } from "../src/engine";
import {
  WEB_STAFF_MARKER,
  WEB_STAFF_PHASE,
  avatarTone,
  formatSpeedMult,
  hireDescription,
  staffNickname,
  workerStatTiles,
  workerStatusLabel,
  workerStatusTone,
} from "../src/ui/StaffDestination";
import { destinationTitleKey, usesDesktopShell } from "../src/ui/shell";

const root = resolve(__dirname, "../..");

function worker(partial: Partial<WorkerView>): WorkerView {
  return {
    id: "w1",
    roleId: "role.fisher",
    roleName: "Fisher",
    roleKind: "fisher",
    xMm: 0,
    zMm: 0,
    bagUsedUnits: 0,
    bagCapacityUnits: 3,
    phase: "WORK",
    level: 2,
    xp: 41,
    xpToNext: 20,
    traitNames: [],
    onShift: true,
    equipment: [],
    blockedReason: null,
    activeBranchId: null,
    activeBranchName: null,
    scheduleId: null,
    scheduleName: null,
    branches: [],
    schedules: [],
    ...partial,
  };
}

describe("Web Staff Phase 8", () => {
  it("locks staff helpers", () => {
    expect(WEB_STAFF_PHASE).toBe(8);
    expect(WEB_STAFF_MARKER).toBe("authored-web-staff-phase-8");
    expect(staffNickname("alpha")).toMatch(/^(Rosa|Teo|Mira|Kai|Noa|Luz|Ari|Sol|Niko|Ivy)$/);
    expect(staffNickname("alpha")).toBe(staffNickname("alpha"));
    expect(hireDescription("cashier")).toMatch(/counter/i);
    expect(hireDescription("unknown-role")).toMatch(/crew/i);
    expect(formatSpeedMult(800)).toBe("0.8");
    expect(formatSpeedMult(1000)).toBe("1");
    expect(workerStatusLabel(worker({ onShift: false }))).toMatch(/off/i);
    expect(workerStatusLabel(worker({ phase: "WORK", roleKind: "fisher" }))).toMatch(/fish/i);
    expect(workerStatusTone(worker({ roleKind: "porter" }))).toBe("gold");
    expect(avatarTone("greeter")).toBe("gold");
    const tiles = workerStatTiles(worker({ roleKind: "fisher", bagCapacityUnits: 3, xp: 41 }));
    expect(tiles).toHaveLength(3);
    expect(tiles[0]!.label.toLowerCase()).toMatch(/carr/);
    expect(usesDesktopShell("staff")).toBe(true);
    expect(destinationTitleKey("staff")).toBe("staff.title");
  });

  it("ships staff CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-worker");
    expect(css).toContain(".fs-hire");
    expect(css).toContain(".fs-live-dot");
    expect(css).toContain(".fs-worker-stats");
    const dest = readFileSync(resolve(root, "web/src/ui/StaffDestination.tsx"), "utf8");
    expect(dest).toContain("WebDestinationShell");
    expect(dest).toContain("staff.yourTeam");
    expect(dest).toContain("staff.hire");
    expect(dest).toContain("a11y.staffTrainSection");
    expect(dest).toContain("WEB_E2E_IDS.STAFF_TRAIN");
    expect(dest).toContain("staff.manage");
    const panel = readFileSync(resolve(root, "web/src/ui/StaffPanel.tsx"), "utf8");
    expect(panel).toContain("a11y.staffTrainSection");
    expect(panel).toContain("staff.trainSection");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("StaffPanel");
    expect(app).toContain("host={host}");
    expect(app).toContain("v={v}");
  });

  it("keeps staff e2e ids", () => {
    expect(WEB_E2E_IDS.NAV_STAFF).toBe("nav.staff");
    expect(WEB_E2E_IDS.STAFF_TRAIN).toBe("staff.train");
  });
});
