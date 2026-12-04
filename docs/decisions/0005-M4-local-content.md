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
