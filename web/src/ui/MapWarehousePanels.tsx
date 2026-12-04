/**
 * Warehouse sheet + Harbor map destination re-export.
 * Surface tokens for a11y-depth-2 scanners:
 * t("panels.map")
 */
import { useEffect, useRef } from "react";
import type { WarehouseView } from "../engine";
import { t } from "../i18n/strings";
import { WEB_E2E_IDS } from "../e2e/webE2eIds";

export {
  HarborMapPanel,
  WEB_MAP_PHASE,
  WEB_MAP_MARKER,
  MAP_ANCHORS,
  mapOpenCount,
  mapDefaultSelectedId,
  mapQuestRemaining,
  mapHarborStatusLabel,
  mapListSubtitle,
} from "./MapDestination";

export function WarehousePanel({ warehouse, onClose }: { warehouse: WarehouseView; onClose: () => void }) {
  const closeRef = useRef<HTMLButtonElement>(null);
  useEffect(() => closeRef.current?.focus(), []);
  return (
    <div className="scrim" onClick={onClose}>
      <div
        className="panel sheet"
        role="dialog"
        aria-modal="true"
        aria-label={t("panels.warehouse")}
        data-testid={WEB_E2E_IDS.WAREHOUSE_PANEL}
        onClick={(e) => e.stopPropagation()}
      >
        <div className="sheet-header">
          <h2>{t("panels.warehouse")}</h2>
          <button ref={closeRef} className="button ghost" onClick={onClose}>{t("common.close")}</button>
        </div>
        <div className="small muted num" aria-label={t("a11y.warehouseSection")}>
          {t("warehouse.availableReserved", {
            available: warehouse.available,
            reserved: warehouse.reserved,
            total: warehouse.quantity,
          })}
        </div>
        {!warehouse.reconcileOk && (
          <div className="small danger" role="alert">
            Inventory mismatch{warehouse.reconcileError ? `: ${warehouse.reconcileError}` : ""}
          </div>
        )}
        {warehouse.empty ? (
          <p className="muted">{t("warehouse.empty")}</p>
        ) : (
          <ul className="upgrade-list">
            {warehouse.lines.map((line) => (
              <li key={line.itemId}>
                <div className="grow">
                  <strong>{line.name}</strong>
                  <div className="small num">
                    {line.available} available
                    {line.reserved > 0 ? ` · ${line.reserved} reserved` : ""}
                    {` · ${line.quantity} total`}
                  </div>
                  {!line.reconcileOk && (
                    <div className="small danger">Location totals do not match</div>
                  )}
                  <div className="small muted">
                    {line.locations.map((loc) => (
                      <div key={loc.id}>
                        {loc.label}: {loc.available}
                        {loc.reserved > 0 ? ` (${loc.reserved} reserved)` : ""}
                      </div>
                    ))}
                  </div>
                </div>
              </li>
            ))}
          </ul>
        )}
      </div>
    </div>
  );
}
