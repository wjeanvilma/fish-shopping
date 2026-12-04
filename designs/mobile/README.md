# Fish Shopping: mobile screen designs

Open `index.html` to see all 10 screens side by side. Open any single screen to click through the flow.

## Screens
| # | File | Purpose |
|---|------|---------|
| 01 | `01-welcome.html` | Continue your save or start a new game |
| 02 | `02-harbor.html` | The hub: game view, hamburger, coins, objective, joystick, context action, quick dock |
| 03 | `03-menu.html` | Hamburger drawer with every destination, grouped Play / Business / Collection |
| 04 | `04-bag.html` | Bag capacity, how fresh each fish is, bait, what to do next |
| 05 | `05-upgrades.html` | One recommended upgrade, then ready to buy / coming up / owned |
| 06 | `06-jobs.html` | Active contracts with deadlines, then new offers |
| 07 | `07-goals.html` | Main quest, daily goals, streak, claim all |
| 08 | `08-staff.html` | Current team and their live status, then who to hire |
| 09 | `09-map.html` | Harbor routes, locked harbors and what unlocks each one |
| 10 | `10-ledger.html` | Net profit, sales by hour, KPIs, top bottleneck, best sellers |

## Navigation
- **Harbor is the hub.** Its hamburger (top left) opens the menu. The bottom dock gives one tap to Bag, Jobs, Goals and Upgrades.
- **Every other screen uses the same top bar:** back on the left (returns to Harbor), the title with your coin balance in the middle, and the hamburger on the right. The menu is never more than one tap away.
- **Screens link to each other where it helps:** Goals links to the Map, the Map links back to the quest, the Ledger bottleneck links to Staff, Bag links to the Fish crate upgrade, and locked upgrades link to the quest that unlocks them.

## Design system (`assets/styles.css`)
- **Canvas:** `#F6F8F9` (white-ish), white cards with radius 22 and a soft shadow.
- **Colors** (from `shared/tokens/design-tokens.json`):
  - Ink `#153449`
  - Action teal `#008F95` (primary buttons, current state)
  - Reward gold `#E8AF4A` (coins, claims)
  - Coral `#E0684F` (urgency, spoilage, problems)
- **Type:** Bricolage Grotesque for headings, DM Sans for text.
- **One button set:**
  - primary (teal)
  - gold (claiming rewards)
  - soft
  - ghost
  - disabled (says what's missing, e.g. "Catch 3 herring")
- **The same row pattern everywhere:** picture tile, title, one-line detail, then the action on the right.

All screens show one consistent game state: Sunrise Pier, Day 12, 284 coins, working on the Busy harbor quest. The species, upgrades, contracts, staff and harbors come from `shared/content/content-pack.json`.

## PNG exports
`png/` holds a 2x render of each screen, plus `00-overview.png` with all 10 together.
