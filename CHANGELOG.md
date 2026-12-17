# Changelog

All notable changes to Stela are documented here. This project adheres to
[Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.8.2] - 2026-12-18

### Fixed
- "Hide on lock screen" is now always respected. A pinned note that came back after being swiped away
  could reappear on the lock screen if Android had closed Stela in the background. "Swipe to remove" and
  the remove action could be ignored in the same situation.
- Fixed a crash when a note was pinned and then immediately unpinned with the quick-add notification
  turned off.
- Stela no longer risks crashing if Android restarts it in the background but refuses to let it keep
  running. Your pinned notes are re-posted either way.

### Changed
- The APK no longer contains the encrypted dependency list that Android's build tools add by default,
  which only Google can read.

## [1.8.1] - 2026-09-18

### Fixed
- The scheduled-note label in the list no longer reads "Pins In 2 hours" with a stray capital; it now
  reads "Pins in 2 hours", as does the matching line in the quick-note popup.

## [1.8.0] - 2026-09-18

### Added
- Settings now shows a hint (below the Quick-add toggle, when it is off) explaining how to hide
  the persistent "Stela is running" notification. Tapping the hint opens the system notification
  channel settings directly.
- Quick notes can now be scheduled without saving first: the overflow (⋮) menu of a brand-new note can
  set when it will first pin, instead of pinning it straight away. The note's card shows a line stating
  the pending pin (for example "Pins in 3 hours") with a button to clear it.
- Share is now available for a brand-new note too, so a note can be shared before it is saved.

### Fixed
- Opening a note from the quick-note popup's "Open in full editor", the home-screen widget or a
  notification now always lands on that note, instead of occasionally showing whichever screen the app
  was left on. This only happened when Stela hadn't been opened for a while, so the app had to start
  itself up again before it could act on where you asked to go.

### Changed
- Setting when a note pins is now always available from the overflow (⋮) menu, and says what it does.
  When the note is pinned the options read "Snooze for..." and "Snooze until...", because that is what
  they do — put off a pin you already have. When it isn't, they read "Pin in..." and "Pin at...", and
  simply set the time it will pin. Previously they greyed out for any note that wasn't pinned, so turning
  the pin off — the obvious way to say "not now" — also took away the ability to say "later", and the
  only way back was the editor's Advanced section. A note already waiting to pin can be retimed the same
  way, with the picker opening on the time it is currently waiting for.
- Stela no longer asks for the "view network connections" permission. The app never used it — it came in
  with a library behind the home-screen widget — so it has been stripped from the build. As ever, Stela
  has no internet permission and does no networking whatsoever.
- Stela no longer takes part in Android's automatic backup, so your notes are never uploaded to cloud
  storage — they stay on the device, which is what the app has always promised. To move notes to a new
  phone, use Settings → Export notes to save them to a file, then Import notes on the new device.

## [1.7.0] - 2026-06-21

### Added
- Snooze until: pinned notes can now be snoozed until a specific date and time (via a "Snooze until..."
  option in the overflow menu), in addition to the existing relative duration picker (now labelled
  "Snooze for...").

### Changed
- Share to Stela now pre-fills the title instead of leaving it empty when the sharing app doesn't
  provide a subject. A short, single-line share becomes the title directly; multi-line text uses
  the first line as the title (if it's 80 characters or fewer) with the rest as the description;
  very long text gets a truncated title with the full text preserved in the description. Shares
  that include a subject (such as from email) keep the existing behaviour.

## [1.6.0] - 2026-06-17

### Added
- Share to Stela: Stela now appears in the system share sheet when you share plain text from another app
  (for example a selection in your browser). Sharing text opens a new note prefilled with it — the shared
  title becomes the note's title and the text becomes its description — ready to tweak and save. Like
  everything else in Stela, this stays offline.
- First-run onboarding: a short, skippable welcome on first launch explains how Stela pins notes as
  notifications, asks for notification permission with context, and points you to the battery setting that
  helps pinned notes survive in the background. You can replay it any time from Settings → Show intro again.
- Scheduled notes now show a small clock and a relative time in the list (for example "Pins in 3h" or
  "Unpins tomorrow"), so a note set to auto-pin or auto-unpin is recognisable at a glance.
- Duplicate a note: the editor's overflow (⋮) menu now has a Duplicate action that creates an
  independent copy (unpinned, unscheduled) and offers Undo. Handy for spinning a variant off an
  existing note.
- Material You: a new "Use system colours" option (Settings → Theme, Android 12+) themes the app from
  your wallpaper's palette. Off by default — the indigo brand stays unless you turn it on.
- Pinning a note now gives a light haptic tick (on the list and in the editor), with a distinct cue for
  pin vs unpin. Respects your system haptics setting.

### Changed
- The note editor now asks before discarding unsaved changes: pressing Back with edits in progress shows
  a "Discard changes?" confirmation, while leaving an unchanged note exits straight away. Saving a note
  you haven't actually changed no longer updates its modified time (so it won't jump to the top of the list).

### Fixed
- The relative times in the note list and archive (such as "Pins in 30 minutes" or "2 hours ago") now
  keep current — they update when you return to the app and once a minute while you're looking at the
  list — instead of staying frozen until you left and re-opened the screen.
- Deleting or archiving a note no longer leaves its notification stranded in the status bar in the rare
  case where the note auto-pinned (a scheduled "pin at" time elapsed) while you had it open in the editor.
- The "Pin at" / "Unpin at" date picker no longer opens with a greyed-out past day pre-selected for users
  in time zones ahead of UTC; it now reliably defaults to the correct, selectable day.
- The editor now stays in sync with a note that pins or unpins itself in the background (a scheduled time
  elapsing while you have it open): the Pin toggle and schedule rows update live, and saving an edit no
  longer reverts that change. If the note is deleted from elsewhere while open, the editor closes itself.

## [1.5.0] - 2026-06-14

### Added
- Scheduled pins: a new **Advanced** section in the note editor lets you set a note to **pin at** a chosen
  time and/or **unpin at** a later time (a temporary pin). Timing is approximate (no exact-alarm permission
  is needed) and best-effort across reboots and battery saving. Editor only — not the quick-note popup.
- Snooze: a **Snooze** action (in the note's overflow menu) hides a pinned note now and re-pins it later —
  pick **30 minutes / 1 hour / 3 hours / 1 day** or a custom duration. The return time appears as the
  note's "Pin at", so you can change or cancel it there.
- The description field now shows a slim scroll indicator on its right edge when it holds more text than
  fits, making it clear you can scroll within the field.
- When you save a note whose title starts with an emoji and you haven't chosen one, that emoji automatically
  becomes the note's emoji. Tip: start the title with a space to keep the emoji as part of the text instead.

### Changed
- Opening a note from its notification (or the widget / Quick Settings tile) while Stela is already on
  screen now opens the full editor in the app, instead of floating the quick-note popup over it. This
  avoids two editors being open for the same note at once. The popup still appears when you trigger it
  from another app.
- The description field is now a compact, fixed height (about two to six lines) that scrolls within itself
  as you write more, rather than growing to fill the screen. This leaves more of the page free to scroll
  and keeps the field from dominating the editor.
- Opening the quick-note popup to edit an existing note now places the cursor in the title (keyboard ready,
  at the end of the text) so you can start typing straight away. The full editor is unchanged.

### Fixed
- A pinned note with a very long description no longer fills the whole notification shade when expanded;
  the description is now trimmed to a compact length with an ellipsis, and the full note is a tap away.
- Quickly pressing Back twice on a screen such as Settings, Archived, About, or the note editor no longer
  leaves the app on a blank screen that needed a restart.
- Tapping a control on a screen that is sliding away no longer takes effect. Previously, pressing Back and
  then quickly tapping (for example) a theme option in Settings or "Set" on a time picker could apply that
  action to the screen mid-exit; taps are now ignored while a screen is animating in or out. Screen
  transitions are also a little quicker.
- Opening Stela from the "View notes" shortcut, the quick-add notification, or the running-service
  notification — then opening a note and leaving it — no longer closes the app. It now returns you to your
  note list as expected.
- In the note editor, the on-screen keyboard no longer covers the description while you type a longer note,
  and the toolbar across the top stays in place instead of scrolling off-screen.
- Closing the quick-note popup now hides the keyboard at the same time as the popup, instead of letting it
  linger for a moment over the app behind.
- Opening the overflow (⋮) menu while editing a note no longer hides the keyboard — it stays up in both the
  full editor and the quick-note popup, so it doesn't flash away and back when you open and close the menu.
- Expanding the quick-note popup into the full editor for an existing note no longer sometimes opens it with
  the description focused and the keyboard popping up — the editor now opens quietly, as it does elsewhere.

## [1.4.0] - 2026-06-12

### Added
- Quick-note popup: a lightweight editor that floats over whatever is on screen for jotting or quickly
  editing a note without bringing the whole app forward. It opens from the quick-add notification (the
  New note action or tapping its body) and the home-screen widget's ＋ (a new note, pinned on save), and
  from a pinned note's Edit action or tapping its body (that note). For an existing note it offers the
  same actions as the full editor — Share, Pin/Unpin, Archive, Delete — with Archive and Delete asking
  for confirmation first. An Expand button carries whatever you've typed into the full editor and leaves
  you on your note list. Behind a secure lock screen the popup is skipped and the full editor opens as
  before. The popup floats over your current app (it doesn't pull Stela to the foreground), and a second
  trigger reuses the one popup rather than stacking another.
- Long-pressing an icon-only button (in the editor, quick-note popup, note list, and Archived screen)
  now shows a brief tooltip with its name.
- Launcher shortcuts: long-press the Stela app icon for **New quick note** (opens the quick-note popup)
  and **View notes** (jumps to your list).
- Quick Settings tile: a **New quick note** tile you can add to the Quick Settings panel to jot a note
  from anywhere. Add it from there, or use the new "Add Quick Settings tile" button in Settings (Android 13+).

### Changed
- New "Remove action" setting: choose what removing a pinned note does — **Unpin**, **Archive**, or
  **Delete** (default Unpin). It controls the notification's remove action (whose label now reads Unpin /
  Archive / Delete to match) and what a swipe does. "Swipe to unpin" is renamed **"Swipe to remove"**.
  Delete is permanent and shows a warning in Settings.
- The note editor and quick-note popup tidied their action row: Share and Archive/Restore (and the
  popup's Expand) moved into an overflow (⋮) menu, and Save is now a checkmark button — so the row stays
  uncrowded and Save no longer gets squeezed on narrower screens or in longer languages.
- The pinned-note notification's Archive action was removed — it now has just Edit and Remove. You can
  still archive a note from the editor, the quick-note popup, or the new Remove action setting.
- The note editor's title auto-focus is now driven by whether the title is empty: a blank title (a
  new note, or an expanded popup left empty) focuses the title and opens the keyboard; a note that
  already has a title does not. (Previously only brand-new notes auto-focused.)
- The editor's description field now grows with your text up to a larger height and then scrolls,
  instead of staying a fixed size.
- The home-screen widget's add button now uses the same ＋ icon as the new "New quick note" launcher
  shortcut, instead of a plain text character.

## [1.3.0] - 2026-06-11

### Added
- Archive notes: a reversible way to set a note aside without deleting it. Archive from the
  pinned notification, the editor, or by selecting notes in the list (with an undo). Archived
  notes are hidden from the main list, can't be pinned, and live in their own "Archived notes"
  screen (reachable from the list's overflow menu) where you can restore or delete them. They're
  kept in backups.
- Clear notes: a "Clear notes" option in Settings → Backup permanently deletes all notes, including
  archived, behind a confirmation dialog and with an undo. Your settings are kept.

### Changed
- The note editor's title heading is now hidden while editing a note, to give its action row more room
  (a new note keeps its "New note" heading). The Share action is hidden while creating a new note
  (shown only for existing notes). An archived note shows an "Archived" banner at the top of the editor.
- Opening an unpinned note briefly "pops" the pin button to draw attention to it (so it's easy to pin).
  Respects the system's reduce-animations setting.
- Delete confirmation buttons are now shown in the destructive (red) colour.
- Creating a new note now focuses the title and opens the keyboard automatically, so you can start
  typing straight away. (Opening an existing note is unchanged — it won't pop the keyboard.)

### Fixed
- The keyboard now closes promptly when you leave the note editor, instead of lingering for a moment
  over the next screen.
- On a full note list, the last note's pin button is no longer hidden behind the New-note button —
  there's now room to scroll it into view.

## [1.2.0] - 2026-06-11

### Added
- Undo delete: after deleting notes from the list, a snackbar offers to undo and restore
  them, re-pinning any that were pinned.
- Export and import notes as a JSON file, for backup and transfer. Both use the system file
  picker and stay fully offline. Importing adds the notes to your existing ones.
- Search the emoji picker: tap the search tab in the editor's emoji picker and type to find an
  emoji by name. Stays fully offline.
- New notes can now be pinned straight from the editor: the pin toggle is shown while creating a
  note (defaulting to pinned) and the note is pinned as soon as you save it.
- Home-screen widget: a quick-add ＋ plus a glanceable list of your pinned notes; tap a note to open
  it. Add it from your launcher's widget picker. Fully offline.
- A brief branded splash screen on launch: the Stela icon on the app's indigo, shown consistently
  across Android versions.

### Fixed
- The emoji picker now scrolls and its category labels are legible. It is hosted in a
  Material bottom sheet themed to match the app's light/dark setting, fixing both the
  unreadable headers and the grid that wouldn't scroll.
- Searching the emoji picker no longer shifts the emoji grid up when the keyboard appears; only
  the search box moves.
- The quick-add notification now self-heals if swiped away (on Android 14+, where ongoing
  notifications became dismissible), matching pinned notes. To remove it, turn off quick-add
  in Settings.

## [1.1.0] - 2026-06-10

### Added
- Per-note emoji, shown before the title in the note list and the notification; chosen with
  an emoji picker in the editor.
- "Swipe to unpin" setting (off by default): when on, swiping a pinned notification unpins
  it instead of self-healing.
- Search, sort, and filter on the note list: search by title or description, sort by last
  modified / date created / title (with a direction toggle — newest/oldest first, or A–Z /
  Z–A), and filter to all / pinned / unpinned notes. An active filter is shown as a chip you
  can tap to clear, and the sort and filter choices are remembered.
- "Select all" in multi-select mode, which selects every note currently shown (respecting an
  active search or filter).

### Changed
- The note Title and Description fields now auto-capitalise the first letter.
- The pinned-notification "Remove" action is now labelled "Unpin".
- Opening the editor from a notification when the app was closed now returns you to your
  home screen on save or back, instead of dropping you on a note list you never opened.

## [1.0.0] — 2026-06-09

First public release.

### Added
- Plain-text notes with offline Room storage.
- Pin notes as ongoing status-bar notifications, with Edit and Remove actions.
- Quick-add notification for jotting a note from the tray; pins on save.
- Self-healing pins (re-post when swiped away) and re-pin on reboot or app update.
- Foreground service keeping pinned notes alive, with battery-optimisation and OEM
  autostart guidance.
- Multi-select with batch pin/unpin and delete.
- Share a note as plain text via the system share sheet.
- Created/modified timestamps — relative in the list, absolute in the editor.
- Light / Dark / Follow-System theming and an indigo brand colour scheme.
- Adaptive launcher icon (with a themed-icon layer).
- About screen (version, author, privacy promise, licenses, view source).
- Fully localisation-ready strings; per-app language picker on Android 13+.

### Privacy
- No `INTERNET` permission, no ads, no analytics — notes never leave the device.
