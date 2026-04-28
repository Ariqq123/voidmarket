# Security Audit — VoidMarket
**MC Version:** 1.13 | **Date:** 2026-04-28

## Findings
| ID   | Category   | Exploit              | Severity | Status        |
|------|------------|----------------------|----------|---------------|
| S-01 | Inventory  | Drag-based dupe      | HIGH     | Fixed (Pat-A) |
| S-02 | Economy    | Double-spend race    | HIGH     | Fixed (Pat-G) |
| S-03 | Entity     | Interaction gap bypass| MEDIUM   | Fixed (Pat-I) |
| S-04 | Logic      | Cancellation bypass  | LOW      | Fixed (Pat-L) |

## Severity Scale
| Level | Meaning |
|-------|---------|
| CRITICAL | Crash, RCE, data loss |
| HIGH | Dupe, permission escalation, economy exploit |
| MEDIUM | Game-balance bypass, grief vector |
| LOW | Cosmetic abuse |

## Patches Applied
### Pat-A: Inventory Security
- Implemented `InventoryDragEvent` handling to prevent items from being dragged out of the custom GUI.
- Added `ignoreCancelled = true` and `EventPriority.HIGH` to all inventory handlers.

### Pat-G: Economy Atomicity
- Implemented per-player `synchronized` transaction locks using a `ConcurrentHashMap` to prevent double-spending via rapid packet injection.

### Pat-I: Entity Interaction Gap
- Added `PlayerInteractAtEntityEvent` handler for the Void Merchant to ensure the NPC cannot be bypassed by clicking specific hitboxes.

### Pat-L: Event Integrity
- Ensured all `@EventHandler` annotations include `ignoreCancelled = true` to prevent unauthorized interactions when other plugins have cancelled the event.
