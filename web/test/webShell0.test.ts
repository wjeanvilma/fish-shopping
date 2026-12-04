import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import {
  WEB_SHELL_MARKER,
  WEB_SHELL_PHASE,
  buildShellNavGroups,
  destinationTitleKey,
  mapHudIcon,
  usesDesktopShell,
  webShellBreadcrumb,
} from "../src/ui/shell";

const root = resolve(__dirname, "../..");

describe("Web shell Phase 0", () => {
  it("locks phase marker and destination helpers", () => {
    expect(WEB_SHELL_PHASE).toBe(0);
    expect(WEB_SHELL_MARKER).toBe("authored-web-shell-phase-0");
    expect(usesDesktopShell("upgrades")).toBe(true);
    expect(usesDesktopShell("harbor")).toBe(false);
    expect(webShellBreadcrumb("upgrades", "Upgrades")).toBe("Harbor / Upgrades");
    expect(destinationTitleKey("bag")).toBe("menu.bagBait");
    expect(destinationTitleKey("ledger")).toBe("nav.ledger");
    expect(mapHudIcon("upgrades")).toBe("up");
    expect(mapHudIcon("goals")).toBe("target");
    expect(mapHudIcon("map")).toBe("map");
  });

  it("builds nav groups with e2e ids", () => {
    const groups = buildShellNavGroups({
      onHarbor: () => {},
      onMap: () => {},
      onBag: () => {},
      onUpgrades: () => {},
      onJobs: () => {},
      onGoals: () => {},
      onStaff: () => {},
      onLedger: () => {},
      onSpeciesBook: () => {},
    }, { upgradesBadge: 3, bagTrailing: "6/8", active: "upgrades" });
    expect(groups.play.length).toBeGreaterThanOrEqual(3);
    expect(groups.business.some((l) => l.id === "upgrades" && l.active)).toBe(true);
    expect(groups.business.find((l) => l.id === "upgrades")?.badge).toBe(3);
    expect(groups.collection.some((l) => l.id === "species")).toBe(true);
  });

  it("ships shell CSS tokens + App wiring", () => {
    const shellCss = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(shellCss).toContain(".fs-app");
    expect(shellCss).toContain(".fs-side");
    expect(shellCss).toContain(".fs-topbar");
    expect(shellCss).toContain(".fs-btn.primary");
    expect(shellCss).toContain(".fs-menu-drawer");
    const styles = readFileSync(resolve(root, "web/src/ui/styles.css"), "utf8");
    expect(styles).toContain("--display:");
    expect(styles).toContain("Bricolage Grotesque");
    expect(styles).toContain("--teal:");
    expect(styles).toContain("--bg:");
    const main = readFileSync(resolve(root, "web/src/main.tsx"), "utf8");
    expect(main).toContain("./ui/shell/shell.css");
    const indexHtml = readFileSync(resolve(root, "web/index.html"), "utf8");
    expect(indexHtml).toContain("Bricolage+Grotesque");
    expect(indexHtml).toContain("DM+Sans");
    const app = readFileSync(resolve(root, "web/src/ui/App.tsx"), "utf8");
    expect(app).toContain("WEB_SHELL_MARKER");
    expect(app).toContain("data-web-shell-phase");
    const hud = readFileSync(resolve(root, "web/src/ui/HudShell.tsx"), "utf8");
    expect(hud).toContain('from "./shell"');
    expect(hud).toContain("HarborMenuDrawer");
    const menu = readFileSync(resolve(root, "web/src/ui/HarborMenuDrawer.tsx"), "utf8");
    expect(menu).toContain("fs-menu-drawer");
  });
});
