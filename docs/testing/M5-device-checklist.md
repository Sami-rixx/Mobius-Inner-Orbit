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

Final M5 includes the checks below. No M6 settings.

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


## Final live-island acceptance (c) — highest-priority RS4 gate

- [ ] Enable island, create user collection “RS4 custom”, add full text “This is my
      complete custom thought.” / preview “My custom thought.” / optional note/author.
      Save once: island immediately displays that preview without Disable/Enable,
      app restart or service restart. Expanded island shows its full text/collection.
- [ ] Edit the selected thought's preview and full text; Save updates both immediately.
      Move it to another collection; Save follows its new assignment on the island.
- [ ] Delete the current thought: valid next fallback or explicit empty state, never
      the deleted thought. Delete its user collection: built-in safe fallback;
      no crash/orphan. Reopen and repeat in Airplane Mode.
- [ ] “Show on island” from an arbitrary row switches collection/cursor and clears
      favourites-only even for a non-favourite. Save has the same visibility behavior.
      Browsing collections/favourites alone does NOT change island content.
- [ ] Enable favourites-only on home; no matching favourites shows explicit empty
      state, not unfiltered text. Favourite/unfavourite changes island immediately.
      Global all-favourites view includes rows outside active collection. “Use
      collection on island” retains favourites-only; “Show all” clears it.
- [ ] Collapsed stationary hold then release opens Workshop; short tap still expands.
      Hold then move beyond slop remains drag, never Workshop; cancelled/multitouch
      input does not launch. Accessible long-click works when collapsed.
- [ ] Expanded Workshop button opens Workshop, Collapse still collapses; both stay
      within the existing 280x156 dp maximum card. Drag/swipe over either control
      does not accidentally click it; down on one/up on another does not launch.
- [ ] Repeated entry reuses existing Workshop activity/draft. Rotate in editor,
      return through island entry, Back/Cancel discard: no silent draft loss.
- [ ] M1–M4 regressions: notification-denial Continue/Cancel/system-indicator copy,
      Enable/Disable, drag/slop/safe snap, collapsed position after restart/rotation,
      no font/appearance drift, explicit/outside/swipe/navigation collapse and 270ms
      restrained bounds transition. Check shortest/longest previews at device font
      scale and keyboard-adjacent pass-through; no fullscreen interception introduced.
- [ ] Stable-key update over accepted M4 retains overlay/notification grants,
      favourites/current data and saved position. No uninstall/data-clear required.
- [ ] Restart/reboot/manual reopen and Airplane Mode retain all CRUD, favourites,
      active collection/filter and seed overrides/deletions. No auto-start promise.

Record actual pass/fail and reproduction steps; JVM tests/CI are not physical results.
Very long full text/layout, font scales, keyboard resize, touch bounds and firmware
activity-launch restrictions require on-device review; no performance claim is made.
