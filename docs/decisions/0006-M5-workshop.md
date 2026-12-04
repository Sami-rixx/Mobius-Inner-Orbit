# 0006 — Native Workshop and durable editing (M5 only)

Status: implemented for founder RS4 verification; not device-accepted by the agent.
M4 was physically accepted by founder before M5 authorization.

## UI and ownership

Native Android Views, no Compose/new runtime dependency. MainActivity retains a
context-free WorkshopStore across configuration changes, cancels view collectors
while stopped and restores routes/drafts from instance state after process death.
The store owns dirty/busy/error state, not widgets; active editor Views survive
repository emissions to preserve typing/focus. Back asks before discarding dirty
input. Enable/Disable/notification-denial Continue/Cancel remain intact.

The repository owns IDs, timestamps, validation and built-in protection. Only user
collections may be renamed/deleted. Deleting a user collection explicitly cascades
its rows (including favourites) after UI confirmation. Seeded affirmations may be
edited, moved and deleted; built-in collection protection is not affirmation lockout.

## Schema migration

Domain Collection/Affirmation fields remain architecture-exact. JSON envelope
schema 2 adds seedOverrides and seedDeletions, validated for duplicates/conflicts/
orphans and legitimate seed IDs. Schema 1 is migrated in memory on read; next
content write emits schema 2. Seed upgrades preserve explicitly edited/moved rows
and omit deliberately deleted rows. Cascading a moved seed records its deletion.
Unknown newer schemas fail closed. Existing atomic temp/fsync/rename, backup,
quarantine and publish-after-commit semantics are unchanged. Do not downgrade a
schema-2 installation to the old M4 app; its unknown-schema guard will refuse it.

## Live island and entry points

Saving a thought selects it, activates its collection and clears favourites-only
so the save is visible immediately. Other rows have explicit Show on island;
merely browsing a list never changes island selection. Collection activation keeps
the existing favourites-only filter; an empty filtered collection is explicitly
empty. Global favourites list is independent of the active island collection.

Content and preferences use separate durable stores, not one cross-file
transaction. Partial settings failure is reported, keeps the draft and durable row
identity, and retry edits that row rather than duplicating it. The running service
collects observeContent(repository, settings), the same pure flow covered by tests.
No service restart, broadcast refresh or runtime network is needed. Updates remain
deferred during island gestures/270ms transitions to protect accepted mechanics.

Expanded card adds Workshop alongside Collapse without enlarging its bounds.
Collapsed stationary hold opens Workshop on release (Android long-press threshold);
movement beyond slop remains drag. Expanded holds remain inert, swipe-down remains
collapse, and controls require down/up on the same control. Workshop launch first
collapses, uses explicit MainActivity + NEW_TASK/CLEAR_TOP/SINGLE_TOP and retains
any existing editor/draft rather than silently discarding it. Firmware launch
restrictions are logged without tearing down the working island; launcher remains
available. Native control accessibility clicks and collapsed accessibility long-click
are supported. Actual touch bounds/launch behavior remain RS4 acceptance items.

No M6 appearance/behavior settings, timers, opacity/font/size controls, themes,
import/export, network permission, analytics, Room or accessibility service added.
