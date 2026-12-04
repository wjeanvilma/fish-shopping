import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import type { HarborMapEntryView } from "../src/engine";
import {
  MAP_ANCHORS,
  WEB_MAP_MARKER,
  WEB_MAP_PHASE,
  mapDefaultSelectedId,
  mapHarborStatusLabel,
  mapOpenCount,
  mapQuestRemaining,
} from "../src/ui/MapDestination";
import { destinationTitleKey, usesDesktopShell } from "../src/ui/shell";

const root = resolve(__dirname, "../..");

function harbor(partial: Partial<HarborMapEntryView>): HarborMapEntryView {
  return {
    harborId: "h1",
    name: "Sunrise Pier",
    blockoutAsset: "pier.glb",
    current: false,
    unlocked: false,
    travelEnabled: false,
    reason: "Locked",
    specializationName: null,
    specializationDescription: null,
    ...partial,
  };
}

describe("Web Map Phase 9", () => {
  it("locks map helpers", () => {
    expect(WEB_MAP_PHASE).toBe(9);
    expect(WEB_MAP_MARKER).toBe("authored-web-map-phase-9");
    expect(MAP_ANCHORS.length).toBeGreaterThanOrEqual(4);
    const list = [
      harbor({ harborId: "a", current: true, unlocked: true, travelEnabled: false }),
      harbor({ harborId: "b", name: "Moon Cove", unlocked: false }),
      harbor({ harborId: "c", name: "North", unlocked: true, travelEnabled: true }),
    ];
    expect(mapOpenCount(list)).toBe(2);
    expect(mapDefaultSelectedId(list)).toBe("b");
    expect(mapQuestRemaining(198, 250)).toBe(52);
    expect(mapHarborStatusLabel(list[0]!)).toMatch(/here/i);
    expect(mapHarborStatusLabel(list[1]!)).toMatch(/lock/i);
    expect(usesDesktopShell("map")).toBe(true);
    expect(destinationTitleKey("map")).toBe("map.title");
  });

  it("ships map CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-mapwrap");
    expect(css).toContain(".fs-mapbox");
    expect(css).toContain(".fs-map-detail");
    expect(css).toContain(".fs-map-acts");
    const dest = readFileSync(resolve(root, "web/src/ui/MapDestination.tsx"), "utf8");
    expect(dest).toContain("WebDestinationShell");
    expect(dest).toContain("map.viewQuest");
    expect(dest).toContain("map.travel");
    expect(dest).toContain("map.unlockAll");
    expect(dest).toContain('t("panels.map")');
    expect(dest).toContain("WEB_E2E_IDS.MAP_PANEL");
    const panel = readFileSync(resolve(root, "web/src/ui/MapWarehousePanels.tsx"), "utf8");
    expect(panel).toContain('t("panels.map")');
    expect(panel).toContain("HarborMapPanel");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("HarborMapPanel");
    expect(app).toContain("host={host}");
    expect(app).toContain("v={v}");
    expect(app).toContain("onOpenGoals");
  });

  it("keeps map e2e id", () => {
    expect(WEB_E2E_IDS.MAP_PANEL).toBe("map.panel");
  });
});
