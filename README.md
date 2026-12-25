# Bat Chooser

An Android "first player" chooser: it decides who goes first in a game.

Everyone puts a finger on the screen. Bats flock to each finger while the full
moon wanes, and when it is gone the bats gather around the first player.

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
./gradlew assembleDebug
```

## Layout

- `app/src/main/`: application source and resources
- `gradle/libs.versions.toml`: dependency and plugin versions

## Privacy and license

The app collects no data. See the
[privacy policy](https://g1a.github.io/bat-chooser/privacy.html)
([source](PRIVACY.md)). Released under the [MIT License](LICENSE).
