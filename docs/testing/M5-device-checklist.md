# M5 founder RS4 testing — pending

M4 is accepted by founder report: seeded preview/full text, offline/restart
persistence, stable-key update and intact M1–M3 drag/snap/expansion/pass-through.
That does not automatically accept M5 changes. No agent device test is claimed.

Incremental (a): native Workshop home, collections and all-favourites read views;
accepted enable/disable/permissions remain available. (b) adds editor/CRUD; (c)
adds island entry points and final live-update integration. Use the final APK.

Record source/run/checksum, firmware, font/display scale, navigation mode, results.
- [ ] Update M4 in place WITHOUT uninstall/clearing app data; grants/content/position retained.
- [ ] Home shows actual island/service/permission summary and active thought/collection.
- [ ] Built-in and user collections route correctly; all-favourites list is independent
      of the island's active collection/filter. Back returns to home; rotation safe.
- [ ] Enable/Disable and Android 13 denied-notification Continue/Cancel still work.

Full editor/live-island checklist accompanies later M5 commits. No M6 settings.

## Editor/CRUD (b), physical results pending

- [ ] Create user collection; rename persists with stable identity. Built-in collection
      has no rename/delete controls; repository also rejects those operations.
- [ ] Add a thought with full text, concise preview, note, attribution and assignment.
      Blank required fields, over-wide preview and invalid assignments reject safely.
- [ ] Edit every field/move collection; favourite flag and identity persist.
- [ ] Rotate while typing, background/return and restore process-saved instance state:
      draft/assignment retained; incoming repository updates do not reset typing.
- [ ] Back from dirty editor asks to discard; Cancel keeps all input. Failed saves
      keep draft/error, don't navigate or claim success; rapid Save doesn't duplicate.
- [ ] Favourite/unfavourite from lists; global favourites includes all collections.
- [ ] Delete thought/collection requires confirmation; cancel changes nothing.
      User collection deletion cascades its thoughts/favourites, with no dangling current ID.
- [ ] Edit/delete a seeded affirmation then restart: edit persists, deleted seed does
      not reappear. Built-in collection itself remains protected.
- [ ] Install over M4 without uninstall: schema-1 content migrates to schema 2 on
      subsequent write, retaining existing cursor/favourites/notes/position/grants.

Schema 2 adds only envelope seedOverrides/seedDeletions (domain fields unchanged),
so legitimate edits/deletions are not undone by idempotent first-launch seeding.
Future schemas still fail closed; atomic backup/recovery remains in place.
