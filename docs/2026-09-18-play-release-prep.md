# Google Play release preparation

**Status:** **live on Internal Testing** (2026-09-19) with **1.8.1 / versionCode 10801**; testers have
installed it. Remaining: the foreground-service declaration, then the decision about a wider track.
**Date:** 2026-09-18, updated 2026-09-19
**Related:** [2026-06-09-v1-release.md](2026-06-09-v1-release.md), [2026-06-14-fdroid-submission.md](2026-06-14-fdroid-submission.md),
[2026-06-11-support-purchase.md](2026-06-11-support-purchase.md)

Goal: publish Stela on Google Play, starting with an **Internal Testing** release for the handful of
people already running the GitHub build.

## Readiness assessment (verified, not assumed)

The app is in a releasable state. Nothing in the code blocks an internal test; the work is packaging,
Console paperwork, and two decisions. Checked on 2026-09-18:

- **`bundleRelease` works out of the box.** A signed 11.3 MB AAB builds at
  `app/build/outputs/bundle/release/stela-release.aab`, with `lintVitalRelease` clean. (Bundle size is
  every density, ABI and language; Play delivers ~2–3 MB per device.) Nothing in the tooling produced
  one at the time — that was a script change, not an app change, and is now done.
- **16 KB page size compliance** (required by Play for `targetSdk` 35+ since Nov 2025): the app does ship
  two native libraries via dependencies — `libandroidx.graphics.path.so` (Compose) and
  `libdatastore_shared_counter.so` (DataStore). The arm64 ELF program headers show `p_align 0x4000` on
  every `PT_LOAD`. **Compliant.**
- **Permissions.** See the decisions below. No `INTERNET`, no advertising ID.
- **`targetSdk = 36`**, comfortably inside Play's window.

## Decisions locked

### Signing: upload the existing key as the app signing key

An AAB means Play App Signing, and the choice is between letting Google generate the app signing key —
which gives Play installs a *different* signature from the GitHub APKs, so existing testers must
uninstall (losing their notes unless they export first) and can never cross-update — or uploading
`stela-release.jks` via the PEPK tool so one signature covers both channels.

**Decided: upload the existing key.** After months of real use by real people, in-place updates matter
more than keeping the key solely on one machine. Verified eligible: 2048-bit RSA, SHA384withRSA, valid
until Oct 2053 (Play requires RSA ≥2048 and validity past 22 Oct 2033).

Caveats: it must be done **at app creation** — changing the app signing key later is a key-upgrade
process best not learned under pressure; the key then also lives in Google's custody, so the local backup
remains the author's responsibility; and F-Droid remains a third signature regardless. A separate *upload*
key can be registered later if rotation ever matters.

### Permissions: drop `ACCESS_NETWORK_STATE`, keep `WAKE_LOCK` — **done**

The merged manifest carried two permissions the app never declared: `WAKE_LOCK` and
`ACCESS_NETWORK_STATE`, both from `androidx.work:work-runtime:2.7.1`, a hard runtime dependency of
`androidx.glance:glance:1.1.1` (still present in Glance 1.2.0, so upgrading does not shed it). WorkManager
is genuinely used: `androidx.glance.session.SessionManagerImpl` enqueues a `OneTimeWorkRequest` running
`SessionWorker` for every widget session.

But that request sets **no `Constraints`** and is neither expedited nor foreground (read from the class
constant pools). `ACCESS_NETWORK_STATE` exists in WorkManager purely to service network constraints, and
nothing here asks for one — so it was removed with `tools:node="remove"`, rather than appear on the store
listing as "view network connections" next to an app that does no networking.

`WAKE_LOCK` stays. WorkManager takes one during its own start-up and rescheduling, which run on boot —
where a missing permission would break re-pinning, the app's core promise. The trade is a permission that
reads "prevent phone from sleeping", which contradicts nothing.

Verified: merged manifest (debug and release) carries only the four declared permissions plus
`WAKE_LOCK`; the device grants only `WAKE_LOCK` of the pair; WorkManager initialises cleanly at app
start; after a reboot both the pinned note and the quick-add foreground-service notification return with
no permission denial; and a real bound widget renders with Glance's session work running in Stela's own
process. Still worth confirming with a widget on a physical home screen before release — the emulator
will not accept a synthetic widget drag.

### Auto Backup off, device-to-device transfer left on — **done**

`android:allowBackup="true"` with no rules meant Android's automatic backup could copy the notes database
to the user's Google Drive, which sits awkwardly beside "your notes never leave your device". It is now
`false`.

**Correction to an earlier assumption:** `allowBackup="false"` does *not* reliably disable
device-to-device transfer on Android 12+. Google's wording: *"On devices from some device manufacturers,
specifying `android:allowBackup="false"` does disable backups to Google Drive, but doesn't disable D2D
transfers for the app."* From Android 12 the attribute governs cloud backups alone.

| | Android 8–11 | Android 12+ |
|---|---|---|
| Cloud backup to Drive | off | off |
| Device-to-device transfer | off | **still on** |
| adb backup | off | off |

**Decided: leave D2D enabled.** The concern was the database landing in cloud storage, and that is shut
off on every version. A D2D transfer is device→device and user-initiated, never touching a cloud, and it
means notes survive a phone upgrade. Closing it too would take a `dataExtractionRules` resource excluding
every domain under both `<cloud-backup>` and `<device-transfer>` — which would also clear the one lint
warning this leaves behind (`DataExtractionRules`, severity Warning: `allowBackup` is deprecated from
Android 12 and may eventually be removed). Accepted knowingly, alongside the project's other intentional
warnings.

## Packaging — done

`scripts/` holds four scripts on two axes: **artifact** (APK for GitHub, AAB for Play) and
**ceremony** (guarded release versus bare build). None of them uploads to Play; a Console submission
stays a deliberate manual step, with service-account automation left until the flow is boring.

| | APK | AAB |
|---|---|---|
| **Guarded release** | `release-apk.ps1` — builds, confirms, creates the GitHub Release | `release-aab.ps1` — builds, stages a version-stamped copy, prints "What's new"; uploads nothing |
| **Bare build** | `build-apk.ps1` | `build-aab.ps1` |

The `release-*` pair shares its guard rails — clean tree, present `keystore.properties`, a
`stelaVersionName` it can parse, and a matching `## [x.y.z]` CHANGELOG section — and differs only in
that the APK one additionally needs `gh` authenticated and refuses a tag or release that already
exists. `release-aab.ps1` creates no tag and touches no remote, so it can run for the same version as
its sibling, in either order. The `build-*` pair has no guard rails at all: they build, report the
path, size and which key signed it, and stop. All four read `build.gradle.kts` and `CHANGELOG.md`;
none of them writes to either, so bumping the version stays a manual, committed step.

Also done:

- **Both hashes in the release notes.** `release-apk.ps1` previously published the *signing
  certificate* fingerprint under an `APK SHA-256:` label, so anyone running `sha256sum` on a download
  got a mismatch and could reasonably conclude tampering. It now publishes the APK's own hash,
  computed per build, and the certificate fingerprint, each correctly labelled. Releases published
  before 2026-09-18 still carry the old label.
- **The scripts are ASCII-only.** They have no BOM, so Windows PowerShell 5.1 reads them as the ANSI
  codepage; the em-dashes previously in the guard-rail messages reached the console as mojibake. Each
  script carries a header comment saying why it must stay that way.
- **`bundleRelease` in `.github/workflows/build.yml`.** It debug-signs on CI, which is fine — the
  value is running `lintVitalRelease` and R8 on every push, so packaging breakage surfaces before
  release day rather than during one.
- **`app/proguard-rules.pro`** no longer claims minification is disabled.

### Known friction in the Play loop

Every Play upload needs its own `versionCode`, and `versionCode` derives from `stelaVersionName`, so
each upload to a track means a version bump — including throwaway test builds. The scripts cannot
catch a duplicate, since they have no idea what has already been uploaded; Play rejects it at upload
time instead. Two consequences worth expecting: internal-test iterations consume public version
numbers, leaving harmless gaps in the GitHub release history; and pre-release suffixes are impossible,
because `stelaVersionName.split(".").map(String::toInt)` would fail the build outright. If this gets
tedious, the fix belongs at the version scheme rather than in the scripts.

## The Console track — internal testing is live

Done on 2026-09-19: app created, signing key uploaded, App content completed (privacy policy URL, Data
safety "no data collected, no data shared", content rating, target audience, ads = none, app access =
fully open), listing filled from the fastlane tree, **1.8.1 / 10801** uploaded to Internal Testing, and
testers opted in and installed successfully.

**What that install proves:** Play delivered the app to a device that already had the sideloaded GitHub
build, which means the PEPK key upload worked and the two channels share a signature. Testers can move
between them without uninstalling or losing notes.

### Still outstanding

1. **The foreground-service declaration.** Text is below, ready to paste; it needs a demo video link,
   which has to be recorded. This is the one remaining item that can still go wrong (see Risks).
2. **A decision about a wider track.** Internal testing is capped at 100 testers and is not a path to
   production on its own. Closed testing, then production, is the next step whenever the app is wanted
   beyond the current group — no longer gated on the 12-testers/14-days rule, since this is an
   established developer account with a published app.

### The version line is shared across all three channels

`versionCode` derives from `stelaVersionName`, and GitHub, Play and F-Droid all read the same line. So:

- Every Play upload burns a versionCode permanently; a second upload means a version bump, not a re-run.
- A GitHub release and a Play upload of the same version **must be built from the same commit**, or two
  different artefacts end up carrying one version number. This nearly happened with 1.8.0: a fix landed
  after the tag, so 1.8.1 was cut rather than shipping a second, different 1.8.0.
- Pre-release suffixes are impossible — `stelaVersionName.split(".").map(String::toInt)` fails the build
  on `1.8.0-rc1`. Test iterations therefore consume public version numbers, leaving harmless gaps.

### Listing assets — where they live

The copy and screenshots live in `fastlane/metadata/android/en-US/`, which is the tree **F-Droid reads
directly**, so one set of files feeds both channels and there is no second copy to drift. Play is
copy-paste from the same files. `PRIVACY.md` in the repo root is the privacy policy; its rendered
github.com URL is the policy URL, which needs no Pages setup now the repo is public.

Two places where Play deliberately differs from what is in the repo:

- **Title.** `title.txt` is `Stela` — the app's name, and what F-Droid shows. The Play Console title is
  the descriptive **"Stela: Notes as Notifications"** (29 of 30 characters), because an unknown app in a
  search-driven store needs the words. Only Play gets the longer form.
- **"What's new".** Play caps it at 500 characters; the `CHANGELOG.md` section for a release runs several
  times that (1.8.0 is 2266). `changelogs/<versionCode>.txt` in the fastlane tree is the short
  user-facing version — 1.8.0's is 472 characters — and is what both F-Droid and the Play release note
  should use. `CHANGELOG.md` stays the developer record and the GitHub release body.

**The images are rendered, not drawn.** `images/icon.png` (512×512) and `images/featureGraphic.png`
(1024×500) were both produced on-device from the app's own drawables by a throwaway instrumented test, so
they stay in step with the brand colour and glyph if either ever changes — regenerate rather than edit.
Two details that make the output correct and are easy to get wrong on a redo: the adaptive icon's layers
are drawn at **108/72** so the visible artwork fills the frame rather than floating in a field of indigo,
and they are drawn **separately** rather than through the drawable's own `draw()`, which would apply the
system squircle mask and leave Play rounding an already-rounded icon. The feature graphic draws the
foreground layer only — the background would paint indigo on indigo and leave a seam — and centres its
group with wide margins, because Play crops the edges of that image on some surfaces.

The five phone screenshots were captured on the Pixel_8 AVD with SysUI demo mode on (fixed clock, full
battery, no stray notification icons), so the set shares one status bar. The shade screenshot needed the
Stela group expanded by hand: Android auto-bundles the pinned notes, and collapsed they read as one
notification rather than three.

### Foreground-service declaration — text to submit

The Console's form has two main free-text answers, the feature description and the impact if the
service is deferred or interrupted, plus a use case and a link to a demo video. Recorded here so a
resubmission does not start from a blank box:

> **Feature description**
>
> Stela is an offline notes app. Users pin notes to the status bar as ongoing notifications so they stay
> in view. The foreground service shows the quick-add notification, which lets users start a new note from
> the notification shade. It also keeps the app running, so pinned notes are not cleared when the system or
> a battery manager stops the app in the background.
>
> The service runs only while a note is pinned or quick-add is on. Quick-add is on by default, so the
> service starts once the user allows notifications during setup, and its notification is always visible.
> Users can turn quick-add off in Settings and unpin their notes. When nothing is pinned and quick-add is
> off, the service stops. It does no networking, syncing, media playback or location work.
>
> **Impact if deferred or interrupted**
>
> If the service stops, the quick-add notification disappears and users can no longer start a note from
> the shade. The app is also more likely to be stopped entirely, which can clear pinned notes and delay
> scheduled pins. People pin a note so they don't forget something, like when to take medication, so losing
> it defeats the purpose of the app. The task can't be put off until later, because it has to be running
> while the user wants the note in view.
>
> **Use case** (free-text option): Shows user-pinned notes and a quick-add entry as ongoing notifications.

Two things this text deliberately avoids. It doesn't credit the service with re-posting a cleared note,
because that self-heal runs from the notification's delete intent with or without the service, so a
reviewer who tested the claim would find it false. And it doesn't say the service starts only on a user
action: quick-add is on by default, so the case rests on Play's "user perceptible" criterion and on the
user being able to stop it.

**The demo video** is one continuous run on a fresh install: allow notifications in the intro and show
the quick-add notification in the shade; tap it, write a note and save it so it pins; tap Unpin on the
note's notification; then turn quick-add off in Settings and show the shade empty. Unpin before turning
quick-add off, or a "Stela is running" notification replaces quick-add and muddies the ending. Leave out
the swipe-away self-heal, which shows the opposite of a service the user can stop. If the submitted text
or video ends up differing from this, update it here rather than leaving the record stale.

Submitted video (unlisted, 57 s, Stela 1.8.2 on the Pixel_8 emulator):
<https://www.youtube.com/watch?v=zRuTK54d2uA>. YouTube files any vertical video under three minutes as
a Short, so it also answers at a `/shorts/` address; give Play the `watch?v=` form, which opens the
standard player. The source file is kept outside the repo.

Two things to know if it is ever re-recorded:

- Android's `screenrecord` writes frames only when the screen changes, so its MP4 has multi-second gaps
  that make some players, VLC among them, stall. Re-encode it at a constant frame rate before uploading.
- A tap on the quick-add notification while Stela is on screen opens the full editor rather than the
  popup, so start that step from the home screen.

## Risks

- **`FOREGROUND_SERVICE_SPECIAL_USE` is the main one.** Play requires a per-type foreground-service
  declaration with a justification and a demo video, and `specialUse` is the type Google reviews by hand,
  biased toward "use an existing type, or no FGS at all". The manifest property is already drafted, which
  is what they ask for, but budget for a rejection round rather than assuming first-pass approval.
  Escape hatch, should they push hard: posted notifications are owned by the system and survive process
  death, `BootReceiver` re-pins after reboot, and alarms fire without the app running — so the service's
  real jobs are hosting quick-add and resisting kill. "No foreground service" is a genuine design option,
  not a dead end. Do not pre-emptively change it.
- **Account type.** If the developer account is a *personal* one created after Nov 2023, production
  access requires a **closed** test with ≥12 testers opted in for 14 continuous days. Internal testing
  does **not** count toward it. Plan internal → closed (12 testers / 14 days) → production. Confirm the
  current rule in Console; it has moved.
- **Version friction.** Play refuses a repeated `versionCode`, and ours derives from `versionName`, so
  every re-upload during testing needs a patch bump. Expect 1.8.1, 1.8.2 during the shake-out.

## Supporter badge

Unchanged in shape — see [2026-06-11-support-purchase.md](2026-06-11-support-purchase.md), whose
channel-split conclusion still holds. Adopting Play was that plan's gating prerequisite, so it moves from
"blocked" to "a later slice". Notes added on 2026-09-18 are appended to that document.
