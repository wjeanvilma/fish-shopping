import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import {
  WEB_BAG_MARKER,
  WEB_BAG_PHASE,
  bagFillRatio,
  bagFreeUnits,
  bagSpoilClock,
  bagSpoilFrac,
  bagWorthEstimate,
} from "../src/ui/BagDestination";
import { destinationTitleKey, usesDesktopShell } from "../src/ui/shell";

const root = resolve(__dirname, "../..");

describe("Web Bag Phase 4", () => {
  it("locks bag helpers", () => {
    expect(WEB_BAG_PHASE).toBe(4);
    expect(WEB_BAG_MARKER).toBe("authored-web-bag-phase-4");
    expect(bagFreeUnits(6, 8)).toBe(2);
    expect(bagFreeUnits(10, 8)).toBe(0);
    expect(bagFillRatio(6, 8)).toBeCloseTo(0.75);
    expect(bagFillRatio(0, 0)).toBe(0);
    expect(bagWorthEstimate(5)).toEqual({ raw: 10, cut: 30 });
    expect(bagSpoilFrac(false, null)).toBeCloseTo(0.86);
    expect(bagSpoilFrac(true, 400)).toBeCloseTo(0.5);
    expect(bagSpoilClock(800)).toBe("0:40");
    expect(usesDesktopShell("bag")).toBe(true);
    expect(destinationTitleKey("bag")).toBe("menu.bagBait");
  });

  it("ships bag CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-bag-cap");
    expect(css).toContain(".fs-bag-ring");
    expect(css).toContain(".fs-bag-crate");
    expect(css).toContain(".fs-cols.c21");
    expect(css).toContain(".fs-toggle");
    expect(css).toContain(".fs-note");
    const bag = readFileSync(resolve(root, "web/src/ui/BagDestination.tsx"), "utf8");
    expect(bag).toContain("WebDestinationShell");
    expect(bag).toContain("bag.catch");
    expect(bag).toContain("bag.autoBait");
    expect(bag).toContain("bag.needRoom");
    expect(bag).toContain("WEB_E2E_IDS.BAG_PANEL");
    expect(bag).toContain("upgrade.bag_capacity_3");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("BagDetailPanel");
    expect(app).toContain("onOpenUpgrades");
    expect(app).toContain("host={host}");
  });

  it("keeps bag e2e id", () => {
    expect(WEB_E2E_IDS.BAG_PANEL).toBe("bag.panel");
  });
});
