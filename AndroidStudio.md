# Android Studio: installation and building Bat Chooser

Notes for Linux, written from an install on Ubuntu 26.04 (KDE) in December 2026.
Reference: <https://developer.android.com/studio/install#linux>

## Does the machine qualify?

| Requirement | Studio only | Studio and emulator |
|---|---|---|
| OS | 64-bit Linux, GNOME/KDE/Unity, glibc 2.31+ | same |
| CPU | x86-64 with VT-x/AMD-V, Intel 8th gen / Ryzen or newer | same |
| RAM | 8 GB | 16 GB |
| Free disk | 8 GB | 16 GB |
| Screen | 1280x800 | same |
| GPU | none | 4 GB VRAM |

ARM Linux is not supported. The original machine (i5-8210Y, 8 GB, Intel UHD 617)
meets the Studio-only minimum, so we test on a physical phone.

## Install

1. Install the 32-bit libraries:

   ```bash
   sudo apt-get update
   sudo apt-get install libc6:i386 libncurses6:i386 libstdc++6:i386 lib32z1 libbz2-1.0:i386
   ```

   Google's page lists `libncurses5:i386`, which Ubuntu 26.04 does not offer.

2. Download the Linux `.tar.gz` from <https://developer.android.com/studio> and
   unpack it:

   ```bash
   sudo tar -xzf ~/Downloads/android-studio-*-linux.tar.gz -C /opt/
   ```

3. Launch without `sudo`: `/opt/android-studio/bin/studio`
4. In the Setup Wizard choose **Custom** and untick **Android Virtual Device**.
   The default SDK location is `~/Android/Sdk`.
5. Optional: **Tools > Create Desktop Entry**.

## Emulator acceleration (only if you use the emulator)

See <https://developer.android.com/studio/run/emulator-acceleration>.

- "Cosmic", "Lucid" and "Karmic" are old Ubuntu releases (18.10, 10.04, 9.10).
  Newer releases follow the "Cosmic or later" instructions.
- `E: Package 'qemu-kvm' has no installation candidate`: the package is now
  `qemu-system-x86`. You may not need it, as the emulator ships its own QEMU.
- What matters is that `/dev/kvm` exists and your user can read and write it.
  Check with `~/Android/Sdk/emulator/emulator -accel-check`.

## Set up a phone

1. Under **Settings > About phone**, tap **Build number** seven times.
2. In **Developer options**, turn on **USB debugging**.
3. Connect by USB and accept the prompt on the phone.
4. Check with `~/Android/Sdk/platform-tools/adb devices`. If it reports
   "no permissions", run
   `sudo apt-get install android-sdk-platform-tools-common` and reconnect.

The phone needs Android 8.0 (API 26) or newer.

## Open and build from a fresh checkout

1. Clone the repository wherever you keep projects:
   `git clone <repository-url> bat-chooser`
2. In Android Studio choose **Open** (not New Project) and select the
   `bat-chooser` folder. Trust the project.
3. Wait for Gradle sync. The first one needs a network connection and downloads
   Gradle and the libraries. Accept any prompt to install a missing SDK
   component (the project compiles against API 37.2).
4. Studio writes `local.properties` with your SDK path. Do not commit it.
5. Build with **Build > Assemble Project** (menu wording varies by version).
6. Select your phone in the device list and press **Run**. You should see
   a full-screen night sky.
7. To see the screen without a phone, open `NightSky.kt` and switch to
   **Split** view for the Compose Preview.

From a terminal:

```bash
export JAVA_HOME=/opt/android-studio/jbr
export ANDROID_HOME="$HOME/Android/Sdk"
./gradlew assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug      # install on a connected phone
```
