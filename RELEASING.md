# Releasing Bat Chooser

See [Plan.md](Plan.md) for the steps and what each one still needs.

## Signing key (once)

Android only installs an update signed with the same key as the installed copy.
**If the keystore or its password is lost, installed copies cannot be
updated**, so back both up somewhere other than this machine.

Create the keystore outside the repository. `keytool` asks for a password and a
name, which is recorded in the certificate and is public:

```bash
/opt/android-studio/jbr/bin/keytool -genkeypair -v \
  -keystore ~/bat-chooser-release.jks -alias bat-chooser \
  -keyalg RSA -keysize 4096 -validity 10000
```

Then create `keystore.properties` in the repository root. Git ignores it.

```properties
storeFile=/home/YOU/bat-chooser-release.jks
storePassword=...
keyAlias=bat-chooser
keyPassword=...
```

`storeFile` must be a full path (`~` is not expanded). `keytool` uses one
password for both entries.

## Building the APK

Raise `versionCode` (and usually `versionName`) in `app/build.gradle.kts` for
every release after the first. Then:

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME="$HOME/Android/Sdk"
export PATH="$JAVA_HOME/bin:$PATH"  # apksigner needs java
./gradlew testDebugUnitTest lintDebug assembleRelease
"$ANDROID_HOME"/build-tools/*/apksigner verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
```

A file named `app-release-unsigned.apk` means `keystore.properties` was not
found.

## Privacy policy page

The app and README link to <https://g1a.github.io/bat-chooser/privacy.html>,
served from `docs/`. To publish it, push `main`, then on GitHub open
**Settings > Pages** and deploy from the `main` branch, `/docs` folder. Check
that the link works without signing in **before** releasing.

`PRIVACY.md`, the `about_privacy` string and `docs/privacy.html` must say the
same thing; the unit tests check this.

## Publishing

```bash
cp app/build/outputs/apk/release/app-release.apk bat-chooser-0.1.apk
sha256sum bat-chooser-0.1.apk > bat-chooser-0.1.apk.sha256
```

Tag the commit `v0.1`, push it, and attach both files to a GitHub release for
the tag.
