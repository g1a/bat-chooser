# Bat Chooser

An Android "first player" chooser: it decides who goes first in a game.

Everyone puts a finger on the screen. Bats flock to each finger while the full
moon wanes, and when it is gone the bats gather around the first player.

## Status

So far the app tracks touches and wanes and waxes the moon over placeholder
graphics. The bats roam and hover around fingers, but do not yet swarm the chosen one\nor fly away. See [Plan.md](Plan.md) for the
requirements and development plan.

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
