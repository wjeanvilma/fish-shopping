import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import {
  WEB_MENU_MARKER,
  WEB_MENU_PHASE,
  harborMenuDay,
  harborMenuDayMeta,
  harborMenuFill,
  harborMenuReputationStars,
} from "../src/ui/HarborMenuDrawer";

const root = resolve(__dirname, "../..");

describe("Web Menu Phase 3", () => {
  it("locks menu helpers", () => {
    expect(WEB_MENU_PHASE).toBe(3);
    expect(WEB_MENU_MARKER).toBe("authored-web-menu-phase-3");
    expect(harborMenuDay(0)).toBe(1);
    expect(harborMenuDay(4799)).toBe(1);
    expect(harborMenuDay(4800)).toBe(2);
    expect(harborMenuReputationStars(920)).toBe("4.6");
    expect(harborMenuReputationStars(0)).toBe("0.0");
    expect(harborMenuFill(6, 8)).toBe("6/8");
    expect(harborMenuDayMeta("Sunrise Pier", 12)).toContain("Sunrise Pier");
    expect(harborMenuDayMeta("Sunrise Pier", 12)).toContain("12");
  });

  it("ships menu CSS + App wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-menu-scrim");
    expect(css).toContain(".fs-menu-drawer");
    expect(css).toContain(".fs-menu-close");
    const menu = readFileSync(resolve(root, "web/src/ui/HarborMenuDrawer.tsx"), "utf8");
    expect(menu).toContain("fs-menu-drawer");
    expect(menu).toContain("menu.play");
    expect(menu).toContain("menu.business");
    expect(menu).toContain("menu.collection");
    expect(menu).toContain("menu.saveExit");
    expect(menu).toContain("menu.bagBait");
    expect(menu).toContain("menu.harborMap");
    expect(menu).toContain("WEB_E2E_IDS.NAV_UPGRADES");
    expect(menu).toContain("WEB_E2E_IDS.SPECIES_BOOK");
    expect(menu).toContain("WEB_E2E_IDS.PAUSE_SETTINGS");
    expect(menu).toContain("WEB_E2E_IDS.PAUSE_TITLE");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("HarborMenuDrawer");
    expect(app).toContain("WEB_MENU_MARKER");
    expect(app).toContain("data-web-menu-phase");
    expect(app).toContain("harborMenuReputationStars");
    expect(app).toContain("returnToTitle");
  });

  it("keeps menu e2e surfaces", () => {
    expect(WEB_E2E_IDS.NAV_MENU).toBe("nav.menu");
    expect(WEB_E2E_IDS.NAV_MAP).toBe("nav.map");
    expect(WEB_E2E_IDS.NAV_BAG).toBe("nav.bag");
    expect(WEB_E2E_IDS.SPECIES_BOOK).toBe("species.book");
    expect(WEB_E2E_IDS.PAUSE_SETTINGS).toBe("pause.settings");
    expect(WEB_E2E_IDS.PAUSE_TITLE).toBe("pause.titleScreen");
  });
});
