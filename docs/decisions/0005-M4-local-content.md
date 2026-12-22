# ADR 0005 — M4 local content engine (incremental)

M3 was accepted by the founder on RS4 before M4. Stable development signing was
approved/provisioned and its foundation APK passed CI before content code began.

Stage (a): Architecture Collection/Affirmation fields are unchanged; timestamps
are UTC epoch milliseconds, optional notes/attribution nullable, origin enum
BUILT_IN/USER. The separate schema-1 JSON envelope holds seed version and current
ID. Repository boundary contains no JSON/file/Android types, permitting later Room
replacement without overlay changes. No Room, runtime JSON dependency, editing UI
or network. org.json is platform-provided; its JVM implementation is test-only.

Validate IDs/slugs, relationships, required strings/one-line preview, ordering,
timestamps and current reference. Explicit unsupported schemas fail closed without
downgrade. Schema 1 is first storage version, not a fictional historical migration.

Single application-owned repository serializes transactions under a coroutine
Mutex on Dispatchers.IO. Writes validate and complete before StateFlow publication.
AtomicContentFile fsyncs a same-directory temp then uses ATOMIC_MOVE/REPLACE_EXISTING;
no unsafe fallback if unsupported. Preserve a last-valid previous document as .bak.
Invalid primary restores valid backup; both invalid are quarantined in private
storage before reseeding. I/O failures propagate instead of masquerading as empty
data. Future schema never overwritten by older code. Atomic rename + file fsync
protects completed writes, not a promise against all power-loss/filesystem failures;
Android filesystem behavior remains a physical-device verification requirement.

No user-facing editing, import/export or collection CRUD is implemented in M4.

Stage (b): Seed one normal BUILT_IN collection, The Seven Chakras, and seven ordinary
Affirmation rows with stable semantic IDs. Seed on Application first launch off the
main thread; the singleton repository also initializes safely on demand under its
mutex. Same seed version is byte-stable on reopen. Repair missing known rows;
upgrades merge by ID, preserving favourites, notes/attribution and createdAt.
Unknown newer seed version is not downgraded. Colliding user IDs fail rather than
silently overwrite user content. No built-in deletion API is exposed.

Seed copy is provisional bundled reflective text (architecture gives no exact copy),
not founder-approved scripture or therapeutic guidance, and no AI content-generation
feature. Root short preview is `I am grounded.`. Other previews: I welcome creativity.;
I act with courage.; I choose kindness.; I speak with clarity.; I reflect with care.;
I live with purpose. Founder may review wording separately without changing model.

SettingsRepository stores activeCollectionId/favouritesOnly in a new Preferences
DataStore (content_settings), leaving M2's position file/schema untouched. Missing/
wrong-type keys use defaults; initialization persists defaults without resetting
choices. Corrupt DataStore is replaced with empty preferences. I/O failures surface,
not a claim of durable successful setting storage.

Stage (c): Domain-only current/next/previous/toggleFavourite APIs. Deterministic
sortOrder then ID, collection scoped, wrap-around, unavailable cursor → first (or
last for previous). Unknown active collection falls back deterministically without
disabling favouritesOnly. Empty filter returns explicit empty selection, never a
non-favourite fallback. Cursor/favourite changes commit atomically before returning;
concurrent toggles serialize. Clock reversal cannot invalidate timestamps.

The island constructor now requires an IslandContent projection supplied from the
repository. No hardcoded thought/collection resources remain as source fallback.
Expanded view uses full text and actual collection name; collapsed uses shortText.
Existing dimensions/gestures/controls/color are unchanged. combine of repository
snapshot and settings observes changes without timers/polling. Defer updates while
a gesture or transition is active, then remeasure/clamp collapsed geometry without
persisting expanded dimensions or inventing content actions. Disable cancels the
service's collector/attachment; application-owned repository and writes survive
service disable. Load failure safely stops overlay and leaves control screen usable.

No Workshop, editing, favorites/navigation UI, user collection CRUD or future timer.
Provisional seed copy is bundled and available offline, not fetched or generated
at runtime. Review wording on RS4; all seven are unit-tested, only initial root is
reachable on-device with this unchanged UI until future navigation controls.
