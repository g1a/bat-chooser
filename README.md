# Bat Chooser

An Android "first player" chooser: it decides who goes first in a game.

Everyone puts a finger on the screen. Bats flock to each finger while the full
moon wanes, and when it is gone the bats gather around the first player.

<img src="docs/gameplay.gif" alt="A round of Bat Chooser" width="360">

## How to play

1. Everyone puts a finger on the screen and holds it there. The first touch
   starts the moon waning, and there are 5 seconds to join.
2. When the moon is gone, the bats swarm the finger of the first player.
3. Lift your fingers. When the chosen one lifts, the bats fly off, the moon
   fills again and the game is ready for another round.

## Install

1. On the phone (Android 8.0 or later), download the `.apk` from the
   [releases page](https://github.com/g1a/bat-chooser/releases).
2. Open it. If Android asks, allow your browser or file manager to install
   apps.

Each release includes a `.sha256` file for checking the download.

## Status

The game is playable with placeholder graphics: bats roam, hover around
fingers, swarm the chosen one, fly off and return. Tuning and release are
still to come. See [Plan.md](Plan.md) for the requirements and development
plan.

## Building

See [AndroidStudio.md](AndroidStudio.md). With the Android SDK already set up:

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME="$HOME/Android/Sdk"
make deploy
```

## Layout

- `app/src/main/`: application source and resources
- `gradle/libs.versions.toml`: dependency and plugin versions
- `docs/`: the privacy policy web page
- [RELEASING.md](RELEASING.md): signing and publishing a release

## Privacy and license

The app collects no data. See the
[privacy policy](https://g1a.github.io/bat-chooser/privacy.html)
([source](PRIVACY.md)). Released under the [MIT License](LICENSE).

The moon is NASA/JPL/USGS image
[PIA00405](https://commons.wikimedia.org/wiki/File:Full_moon.jpeg) from the
Galileo spacecraft, which is in the public domain.
