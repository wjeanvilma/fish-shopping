import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { describe, expect, it } from "vitest";
import { WEB_E2E_IDS } from "../src/e2e/webE2eIds";
import {
  WEB_WELCOME_MARKER,
  WEB_WELCOME_PHASE,
  welcomeCtaLayout,
  welcomeShowsSaveCard,
} from "../src/ui/TitlePanels";

const root = resolve(__dirname, "../..");

describe("Web Welcome Phase 1", () => {
  it("locks welcome phase helpers", () => {
    expect(WEB_WELCOME_PHASE).toBe(1);
    expect(WEB_WELCOME_MARKER).toBe("authored-web-welcome-phase-1");
    expect(welcomeShowsSaveCard(true)).toBe(true);
    expect(welcomeShowsSaveCard(false)).toBe(false);
    expect(welcomeCtaLayout(true)).toBe("split");
    expect(welcomeCtaLayout(false)).toBe("single");
  });

  it("ships welcome CSS + TitleScreen wiring", () => {
    const css = readFileSync(resolve(root, "web/src/ui/shell/shell.css"), "utf8");
    expect(css).toContain(".fs-welcome");
    expect(css).toContain(".fs-welcome-art");
    expect(css).toContain(".fs-welcome-panel");
    expect(css).toContain(".fs-welcome-ctas");
    expect(css).toContain(".fs-welcome-keys");
    const title = readFileSync(resolve(root, "web/src/ui/TitlePanels.tsx"), "utf8");
    expect(title).toContain("fs-welcome");
    expect(title).toContain("WelcomeHeroArt");
    expect(title).toContain("landing.tagline");
    expect(title).toContain("WEB_E2E_IDS.TITLE_CONTINUE");
    expect(title).toContain("WEB_E2E_IDS.TITLE_SETTINGS");
    expect(title).toContain("WEB_E2E_IDS.TITLE_HOW_TO_PLAY");
    expect(title).toContain(WEB_WELCOME_MARKER);
  });

  it("extends e2e title ids", () => {
    expect(WEB_E2E_IDS.TITLE_SETTINGS).toBe("title.settings");
    expect(WEB_E2E_IDS.TITLE_HOW_TO_PLAY).toBe("title.howToPlay");
    expect(WEB_E2E_IDS.TITLE_ROOT).toBe("title.root");
    expect(WEB_E2E_IDS.TITLE_BRAND).toBe("title.brand");
  });
});
