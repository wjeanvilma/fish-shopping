import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import {
  WEB_UPGRADES_MARKER,
  WEB_UPGRADES_PHASE,
  isUpgradeCoinsShort,
  matchesUpgradeFilter,
  parseMissingCoins,
  partitionUpgrades,
  pickFeaturedUpgrade,
  upgradeFilterLabel,
} from "../src/ui/UpgradesDestination";
import { destinationTitleKey, usesDesktopShell } from "../src/ui/shell";
import type { UpgradeView } from "../src/engine";

const root = resolve(__dirname, "../..");

function u(partial: Partial<UpgradeView> & Pick<UpgradeView, "id">): UpgradeView {
  return {
    name: partial.name ?? partial.id,
    description: partial.description ?? "",
    cost: partial.cost ?? 100,
    owned: partial.owned ?? false,
    purchasable: partial.purchasable ?? false,
    reason: partial.reason ?? null,
    ...partial,
  };
}

describe("Web Upgrades Phase 5", () => {
  it("locks upgrades helpers", () => {
    expect(WEB_UPGRADES_PHASE).toBe(5);
    expect(WEB_UPGRADES_MARKER).toBe("authored-web-upgrades-phase-5");
    expect(matchesUpgradeFilter("upgrade.rod_carbon", "fishing")).toBe(true);
    expect(matchesUpgradeFilter("upgrade.bag_capacity_3", "carry")).toBe(true);
    expect(matchesUpgradeFilter("upgrade.cutter_sharp", "kitchen")).toBe(true);
    expect(matchesUpgradeFilter("upgrade.staff_hire", "staff")).toBe(true);
    expect(isUpgradeCoinsShort("Need 16 more coins")).toBe(true);
    expect(isUpgradeCoinsShort("Unlocks with quest")).toBe(false);
    expect(parseMissingCoins("Need 16 more coins")).toBe(16);
    expect(upgradeFilterLabel("all")).toBeTruthy();
    expect(usesDesktopShell("upgrades")).toBe(true);
    expect(destinationTitleKey("upgrades")).toBe("panels.upgrades");

    const list = [
      u({ id: "upgrade.bag_capacity_3", purchasable: true, cost: 150 }),
      u({ id: "upgrade.rod_pro", purchasable: true, cost: 220 }),
      u({ id: "upgrade.tide_chart", reason: "Unlocks with quest" }),
      u({ id: "upgrade.bag_capacity_2", owned: true }),
      u({ id: "upgrade.timing_sights", purchasable: false, reason: "Need 40 more coins", cost: 110 }),
    ];
    const parts = partitionUpgrades(list, "all");
    expect(pickFeaturedUpgrade(parts.ready)?.id).toBe("upgrade.bag_capacity_3");
    expect(parts.readyList.some((x) => x.id === "upgrade.bag_capacity_3")).toBe(false);
    expect(parts.coming.some((x) => x.id === "upgrade.tide_chart")).toBe(true);
    expect(parts.owned).toHaveLength(1);
    expect(parts.ready.some((x) => x.id === "upgrade.timing_sights")).toBe(true);
  });

  it("ships upgrades CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-up-feat");
    expect(css).toContain(".fs-ucard");
    expect(css).toContain(".fs-chip-tab");
    expect(css).toContain(".fs-up-need");
    const dest = readFileSync(resolve(root, "web/src/ui/UpgradesDestination.tsx"), "utf8");
    expect(dest).toContain("WebDestinationShell");
    expect(dest).toContain("upgrades.recommended");
    expect(dest).toContain("upgrades.ready");
    expect(dest).toContain("upgrades.comingUp");
    expect(dest).toContain("a11y.upgradesSection");
    expect(dest).toContain("WEB_E2E_IDS.NAV_UPGRADES");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("UpgradePanel");
    expect(app).toContain("host={host}");
    expect(app).toContain("v={v}");
  });

  it("keeps upgrades e2e id", () => {
    expect(WEB_E2E_IDS.NAV_UPGRADES).toBe("nav.upgrades");
  });
});
