# Bat Chooser plan

## Requirements

- The app is a "first player" chooser: it determines who goes first in a game.
- All participants put their fingers on the screen, detected with multi-touch.
  The chooser picks one touch point at random and indicates it is the first
  player.
- Before any touches, animated bats fly randomly around the display. With each
  touch, some of the bats fly over and hover around that touch point.
- When the player is chosen, all bats abandon their current flight path and
  hover around the selected touch point.
- Participants have a limited time to touch the screen. A full moon is in the
  background. When the timer starts the moon begins to wane; once it is
  completely gone, the player is chosen.
- After the choice, participants remove their fingers. Once the selected player
  removes theirs, the bats fly "out" of the screen, growing larger as they fly
  "towards" the viewer, and leave by the left, right or top edge, never the
  bottom.
- Once all bats are off the screen, the moon waxes until full again, taking
  about as long as the selection delay. Then bats fly in from the left or right,
  returning to the initial state.

## Proposed defaults (change if wrong)

The requirements leave these open. Implement them as written here.

- The timer starts at the first touch and lasts 5 seconds. Later touches do not
  restart it.
- A finger lifted during the countdown stops being a candidate, and its bats go
  back to roaming. If all fingers lift, the timer cancels and the moon returns
  to full.
- A single finger is allowed and is chosen.
- After the choice, new touches are ignored until the reset finishes, and the
  bats stay at the chosen point until that finger lifts, even if others are
  still down.
- Leaving the app resets to the initial state.

## Distribution

Checked against Google's pages on 2026-12-23. These rules are changing, so
recheck them before releasing.

### GitHub release (planned first)

- A signed APK attached to a GitHub release can be installed without Google
  Play. Users must allow installs from their browser or file manager.
- [Developer verification](https://developer.android.com/developer-verification)
  does not yet apply to sideloaded APKs. It is enforced for some app stores in
  Brazil, Indonesia, Singapore and Thailand, and expands globally in "2027 and
  beyond", with no exact date for sideloading.
- Once it applies, installing an unregistered app needs ADB or the "advanced
  flow", which includes a one-day wait.
  [FAQ](https://developer.android.com/developer-verification/guides/faq)
- To avoid that, register the package name and signing key. A full Android
  Developer Console account has a US$25 fee and identity checks. A free
  [limited distribution account](https://developer.android.com/developer-verification/guides/limited-distribution)
  covers only 50 devices, each authorized individually, so it does not suit
  public downloads.

### Google Play (optional)

- US$25 one-time
  [registration](https://support.google.com/googleplay/android-developer/answer/6112435);
  government ID and a credit card may be required.
- Personal accounts created after 2023-11-13 need a
  [closed test](https://support.google.com/googleplay/android-developer/answer/14151465)
  with 12 testers opted in for 14 days in a row before production access.
- A [privacy policy](https://support.google.com/googleplay/android-developer/answer/9859455)
  is required **both** on the store listing and inside the app, even though we
  collect nothing. The Data safety form is also required.
- [App setup](https://support.google.com/googleplay/android-developer/answer/9859152):
  Android App Bundle, content rating, target audience, ads declaration, store
  text and screenshots.

### About screen

An in-app privacy policy is a Google Play requirement, not a GitHub one. We add
an About screen either way, so one build serves both. It states that the app
collects no data, shows no ads and has no in-app purchases.

## Development plan

Each step includes unit tests where there is logic to test.

- [x] 1.1 **Full-screen night sky.** Replace Hello World with an immersive,
  edge-to-edge, portrait-locked screen that stays awake, with a preview. Done
  when it fills the phone screen with no system bars.
  *Phone check still pending: builds and lints, not yet run on a device.*
- [x] 1.2 **Placeholder graphics.** The sky should be a twilight grey. The
  full moon should be a near-white / light grey circle; the new moon should
  be a circle only slightly lighter than the sky. Trees should be a "Y" shape
  that is a little darker than the sky, and bats should be a "v" shapw that
  is darker than the trees, close to solid black.
  *Checked with a rendered preview; not yet seen on a phone.*
- [x] 1.3 **State machine.** Pure Kotlin states `Idle`, `Countdown`, `Chosen`,
  `Departing`, `Waxing`, `Returning`, driven by touch and clock events, following
  the defaults above. Inject the random source and time. Add a JUnit dependency.
  Done when tests cover every transition and the random choice.
- [ ] 1.4 **Multi-touch input.** Track each pointer's ID and position, including
  down, move, up and cancel, and draw a temporary marker under each. Feed the
  events and a frame clock into the state machine. Done when markers follow
  several fingers on a phone.
  *Code and unit tests are in; waiting for the phone check. Until 1.10 and 1.11,
  `Game` skips the bats' departure and return.*
- [x] 1.5 **Moon.** Draw a moon with a phase value from 0 (gone) to 1 (full),
  with previews at several phases. Bind it to the state: full when idle, waning
  in countdown, gone when chosen, waxing over the same duration. Note that
  waning and waxing are a separate state variable, as the shape of the moon is
  different when waning vs when waxing. Draw the moon by calculating a mask,
  and overlaying the appropriate shape of the full moon image over the new moon
  image.
- [ ] 1.6 **Bat drawing.** An original bat drawn on a Canvas, with flapping wings
  and adjustable position, size and heading. Done when previews and a phone show
  a smooth flap. Bats will always be drawn facing directly out of the phone;
  heading is only an indicator of where the bat is moving next. Use placeholder
  bats until original bat graphics are available.
- [ ] 1.7 **Roaming flight.** A frame-rate independent flock model in which bats
  wander randomly and stay on screen. Render it with the bat drawing.
- [ ] 1.8 **Hovering.** Each touch attracts a share of the bats, which circle it
  and follow it. Rebalance as fingers arrive and leave, keeping some roaming.
  Make sure bats stay visible around a fingertip.
- [ ] 1.9 **Selection swarm.** On `Chosen`, every bat drops its path and hovers
  around the chosen point. Remove the temporary markers from all of the
  points that were not chosen.
- [ ] 1.10 **Departure.** When the chosen finger lifts, bats grow as they fly out
  through the left, right or top edge. Move to `Waxing` only when all are fully
  off screen.
- [ ] 1.11 **Return.** After the moon is full, bats fly in from the left or right
  at normal size and resume roaming, ending in `Idle`.
- [ ] 1.12 **Lifecycle and edge cases.** Pause and resume, screen size changes,
  cancelled gestures, and more fingers than the device supports.
- [ ] 1.13 **Tuning and polish.** With the user on a phone, tune timing, bat
  count, speeds and sizes; check for dropped frames; finalize the app icon;
  update the README.

### Release on GitHub

- [ ] 2.1 **About screen.** A small button, shown only in the idle state, opens
  a screen with the app name, version, author or developer name, a contact
  method, license, and the privacy policy (no data collected, shared or
  stored; no ads; no purchases). Touching the button must not start the timer.
  Ask the user which name and contact to publish.
- [ ] 2.2 **Privacy policy page.** The same text as `PRIVACY.md`, published at a
  public web page (for example GitHub Pages) with no login and not a PDF. Link
  it from the About screen and README.
- [ ] 2.3 **License.** Release under MIT and add `LICENSE` file.
- [ ] 2.4 **Release signing.** Confirm the application ID is final. The user
  creates a release keystore outside the repository and backs it up; losing it
  means installed copies cannot be updated. Read its passwords from untracked
  settings. Done when `./gradlew assembleRelease` produces a signed APK that
  installs on a phone.
- [ ] 2.5 **GitHub release.** With the user's approval, push the repository,
  tag a version and attach the signed APK and its SHA-256 checksum. Add install
  instructions to the README. Done when a second phone installs it from the
  release page.
- [ ] 2.6 **Developer verification.** Recheck the current rules. The user
  decides whether to open a full account and register the application ID and
  signing key fingerprint.

### Google Play (only if the user decides to publish there)

- [ ] 3.1 **Account.** The user registers and verifies a Play Console account,
  and checks what personal details Google will display publicly. If doing this,
  use it for step 18 too instead of opening a second account.
- [ ] 3.2 **Store assets.** Icon, feature graphic, at least two phone
  screenshots, short and full descriptions. Check current image sizes.
- [ ] 3.3 **App bundle and declarations.** Build a signed `.aab`, check the
  current target API requirement, set up Play App Signing (choose the step 16
  key if GitHub and Play installs should update each other), and complete the
  privacy policy, Data safety, ads, target audience and content rating forms.
  Including children in the audience triggers the Families policy.
- [ ] 3.4 **Closed test.** Recruit at least 12 testers, run 14 continuous days,
  then apply for production access and publish.
