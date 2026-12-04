import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import {
  WEB_HARBOR_MARKER,
  WEB_HARBOR_PHASE,
  harborDockBadgeCount,
  parseObjectiveProgress,
} from "../src/ui/HarborPlayChrome";
import { dayWeatherLabel, harborReputationLabel } from "../src/ui/shell";

const root = resolve(__dirname, "../..");

describe("Web Harbor HUD Phase 2", () => {
  it("locks harbor helpers", () => {
    expect(WEB_HARBOR_PHASE).toBe(2);
    expect(WEB_HARBOR_MARKER).toBe("authored-web-harbor-phase-2");
    expect(parseObjectiveProgress("2/4")).toEqual({ label: "2/4", pct: 50 });
    expect(parseObjectiveProgress(null)).toBeNull();
    expect(harborReputationLabel(4)).toBe("4.0");
    expect(harborReputationLabel(4.6)).toBe("4.6");
    expect(dayWeatherLabel("Morning", "Clear", "High tide")).toContain("High tide");
    expect(
      harborDockBadgeCount(
        [
          { purchasable: true, owned: false },
          { purchasable: true, owned: true },
        ],
        "upgrades",
      ),
    ).toBe(1);
    expect(harborDockBadgeCount([{ claimed: false }, { claimed: true }], "goals")).toBe(1);
  });

  it("ships harbor CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-hud-tl");
    expect(css).toContain(".fs-hud-dock");
    expect(css).toContain(".fs-hud-act-btn");
    expect(css).toContain(".fs-hud-objective");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("HarborQuickDock");
    expect(app).toContain("HarborTopLeft");
    expect(app).toContain("HarborContextAction");
    expect(app).toContain("WEB_HARBOR_MARKER");
    expect(app).toContain("data-web-harbor-phase");
    const chrome = readFileSync(resolve(root, "web/src/ui/HarborPlayChrome.tsx"), "utf8");
    expect(chrome).toContain("fs-hud-dock");
    expect(chrome).toContain("NAV_UPGRADES");
  });
});
