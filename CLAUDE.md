# Bat Chooser: project notes

Android "first player" chooser. Requirements and task list are in `Plan.md`.

## Rules

- Take one unchecked step from `Plan.md` at a time. Check it off only after it
  builds, its tests pass and its "Done when" condition is met. If something can
  only be judged on a phone, ask the user to try it.
- Kotlin and Jetpack Compose. Keep state and motion logic free of Android
  dependencies so it can be unit tested on the JVM.
- Give each visual composable a `@Preview`.
- Art and animation are original, drawn in code or as vector resources. The
  exception is the moon, a public domain NASA photo; regenerate its images with
  `tools/make_moon.py`.
- Dependency versions go in `gradle/libs.versions.toml`.

## Build

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME="$HOME/Android/Sdk"
./gradlew assembleDebug testDebugUnitTest lintDebug
```

## Environment

- When using the "travel" laptop as the development machine, only 8 GB of RAM
  and limited disk is available. Test on a physical phone, not the emulator.
- Package and application ID: `io.g1a.batchooser`. minSdk 26.
