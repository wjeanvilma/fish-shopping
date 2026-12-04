/**
 * Shared destination nav catalog for WebDestinationShell (Phase 0+).
 */
import { WEB_E2E_IDS } from "../../e2e/webE2eIds";
import type { GameHost } from "../../game/GameHost";
import { t } from "../../i18n/strings";
import type { WebNavLink, WebShellDestination } from "./WebShell";

export interface ShellNavIntents {
  onHarbor: () => void;
  onMap: () => void;
  onBag: () => void;
  onUpgrades: () => void;
  onJobs: () => void;
  onGoals: () => void;
  onStaff: () => void;
  onLedger: () => void;
  onSpeciesBook: () => void;
  onWarehouse?: () => void;
}

export function shellNavFromHost(host: GameHost): ShellNavIntents {
  return {
    onHarbor: () => {
      host.setMapOpen(false);
      host.setBagOpen(false);
      host.setUpgradesOpen(false);
      host.setContractsOpen(false);
      host.setQuestsOpen(false);
      host.setStaffOpen(false);
      host.setDashboardOpen(false);
      host.setSpeciesBookOpen(false);
      host.setWarehouseOpen(false);
      host.setSettingsOpen(false);
      host.setPauseOpen(false);
      host.setStationOpen(false);
    },
    onMap: () => host.setMapOpen(true),
    onBag: () => host.setBagOpen(true),
    onUpgrades: () => host.setUpgradesOpen(true),
    onJobs: () => host.setContractsOpen(true),
    onGoals: () => host.setQuestsOpen(true),
    onStaff: () => host.setStaffOpen(true),
    onLedger: () => host.setDashboardOpen(true),
    onSpeciesBook: () => host.setSpeciesBookOpen(true),
    onWarehouse: () => host.setWarehouseOpen(true),
  };
}

export function buildShellNavGroups(
  intents: ShellNavIntents,
  opts?: {
    bagTrailing?: string;
    upgradesBadge?: number;
    jobsTrailing?: string;
    goalsBadge?: number;
    speciesTrailing?: string;
    active?: WebShellDestination;
  },
): { play: WebNavLink[]; business: WebNavLink[]; collection: WebNavLink[] } {
  const active = opts?.active;
  const play: WebNavLink[] = [
    {
      id: "harbor",
      label: t("menu.harbor"),
      icon: "anchor",
      active: active === "harbor",
      onClick: intents.onHarbor,
    },
    {
      id: "map",
      label: t("menu.harborMap"),
      icon: "map",
      active: active === "map",
      testId: WEB_E2E_IDS.NAV_MAP,
      onClick: intents.onMap,
    },
    {
      id: "bag",
      label: t("menu.bagBait"),
      icon: "bag",
      active: active === "bag",
      trailing: opts?.bagTrailing,
      testId: WEB_E2E_IDS.NAV_BAG,
      onClick: intents.onBag,
    },
  ];
  const business: WebNavLink[] = [
    {
      id: "upgrades",
      label: t("nav.upgrades"),
      icon: "up",
      active: active === "upgrades",
      badge: opts?.upgradesBadge && opts.upgradesBadge > 0 ? opts.upgradesBadge : undefined,
      testId: WEB_E2E_IDS.NAV_UPGRADES,
      onClick: intents.onUpgrades,
    },
    {
      id: "jobs",
      label: t("menu.jobsBoard"),
      icon: "jobs",
      active: active === "jobs",
      trailing: opts?.jobsTrailing,
      testId: WEB_E2E_IDS.NAV_JOBS,
      onClick: intents.onJobs,
    },
    {
      id: "goals",
      label: t("nav.goals"),
      icon: "target",
      active: active === "goals",
      badge: opts?.goalsBadge && opts.goalsBadge > 0 ? opts.goalsBadge : undefined,
      testId: WEB_E2E_IDS.NAV_GOALS,
      onClick: intents.onGoals,
    },
    {
      id: "staff",
      label: t("nav.staff"),
      icon: "users",
      active: active === "staff",
      testId: WEB_E2E_IDS.NAV_STAFF,
      onClick: intents.onStaff,
    },
    {
      id: "ledger",
      label: t("menu.ledger"),
      icon: "chart",
      active: active === "ledger",
      testId: WEB_E2E_IDS.NAV_DASH,
      onClick: intents.onLedger,
    },
  ];
  const collection: WebNavLink[] = [
    {
      id: "species",
      label: t("menu.speciesBook"),
      icon: "book",
      active: active === "species",
      trailing: opts?.speciesTrailing,
      testId: WEB_E2E_IDS.SPECIES_BOOK,
      onClick: intents.onSpeciesBook,
    },
  ];
  return { play, business, collection };
}
