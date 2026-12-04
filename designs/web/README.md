# Fish Shopping: web screen designs

Open `index.html` to see all 10 screens. Open any single screen to click through the flow. The screens are designed for 1440×900 and work from 1200px wide.

These use the same design system as `../mobile`: the same tokens, card style, buttons and illustrations. `assets/styles.css` is shared, and `assets/web.css` adds the desktop layout.

## Screens
| # | File | Desktop layout |
|---|------|----------------|
| 01 | `01-welcome.html` | Harbor art on one side; save card, Continue and keyboard basics on the other |
| 02 | `02-harbor.html` | The hub: full-screen game with menu, coins, objective, a quick dock (U for Upgrades), WASD hint and Serve |
| 03 | `03-menu.html` | The hamburger opens the sidebar over the game |
| 04 | `04-bag.html` | Capacity and catch on the left; bait, next step and the crate upgrade on the right |
| 05 | `05-upgrades.html` | Recommended upgrade, a 3-column grid of buyable upgrades, then coming up and owned |
| 06 | `06-jobs.html` | Active contracts side by side; offers in a column |
| 07 | `07-goals.html` | Main quest and its rewards beside the daily goals and streak |
| 08 | `08-staff.html` | Team cards and a four-role hire grid |
| 09 | `09-map.html` | Large map with the selected harbor and the full list of harbors |
| 10 | `10-ledger.html` | Key numbers, profit by hour, the biggest problem today, best sellers |

## Navigation
- **Harbor is the full-screen hub.** Its hamburger opens the menu as an overlay sidebar (03).
- **Every other screen keeps the sidebar alongside the content.** The hamburger in the top bar collapses or expands it, and this works in the prototype.
- **Top bar on every sub-screen:** hamburger, back (returns to Harbor), title with a "Harbor / Section" breadcrumb, then weather and the coin balance on the right.
- **The same links between screens as on mobile:** Goals and Map, Ledger and Staff, Bag and Upgrades, and locked upgrades link to the quest that unlocks them.

## PNG exports
`png/` holds a 2x render of each screen, plus `00-overview.png` with all 10 together.
