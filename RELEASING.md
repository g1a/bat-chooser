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

## Making a release

Commit your work on `main`, check that `gh auth status` shows you are logged in,
then:

```bash
make release
```

**This publishes straight away.** It raises `versionCode` and the last part of
`versionName` in `app/build.gradle.kts`, runs the tests and lint, and builds
`bat-chooser.apk` and `bat-chooser.apk.sha256`. It then commits and tags the new
version, pushes `main` and the tag, and makes a GitHub pre-release with both
files.

If the push or the GitHub release fails, fix the cause and run `make publish`.
Do not run `make release` again, which would skip to the next version.

To check the APK's signature:

```bash
export JAVA_HOME=/opt/android-studio/jbr
export PATH="$JAVA_HOME/bin:$PATH"  # apksigner needs java
"$HOME"/Android/Sdk/build-tools/*/apksigner verify --print-certs bat-chooser.apk
```

## Privacy policy page

The app and README link to <https://g1a.github.io/bat-chooser/privacy.html>,
served from `docs/`. To publish it, push `main`, then on GitHub open
**Settings > Pages** and deploy from the `main` branch, `/docs` folder. Check
that the link works without signing in **before** releasing.

`PRIVACY.md`, the `about_privacy` string and `docs/privacy.html` must say the
same thing; the unit tests check this.
