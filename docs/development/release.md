# Release builds

This page describes how to produce a **signed release APK** for SpinOff. The app is not
published on any store: releases are built to be **sideloaded and shared** (friends, testers,
personal devices).

## 1. Signing model

The release variant is signed with a **personal keystore**, kept **outside the repository**:

| Element | Value |
|---|---|
| Keystore | `~/.keystores/spinoff-release.jks` (RSA 4096, validity 10 000 days) |
| Alias | `spinoff` |
| Certificate | `CN=SpinOff, OU=Personal, O=mirage10895, C=FR` |
| Schemes | APK Signature Scheme **v2 + v3** (v1/JAR disabled: `minSdk 26`) |

The signing configuration is read from `keystore.properties`, at the project root, which is
**ignored by Git** (see `.gitignore`):

```properties
storeFile=/Users/<user>/.keystores/spinoff-release.jks
storePassword=********
keyAlias=spinoff
keyPassword=********
```

`app/build.gradle` only applies the release `signingConfig` when this file exists: without it,
`assembleRelease` still runs and simply produces an **unsigned** APK
(`app-release-unsigned.apk`). This keeps debug builds and CI working on machines that do not
hold the keystore.

> ⚠️ **Back up the keystore and `keystore.properties`** (password manager + encrypted copy).
> Losing them means no future build can update an already installed app: users would have to
> uninstall it first, losing their local library unless they exported a backup.

## 2. Creating a new keystore

Only needed once (or when rotating the signing identity):

```bash
mkdir -p ~/.keystores
keytool -genkeypair -v \
  -keystore ~/.keystores/spinoff-release.jks \
  -alias spinoff -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass '<password>' -keypass '<password>' \
  -dname "CN=SpinOff, OU=Personal, O=mirage10895, C=FR"
```

Then create `keystore.properties` with the values above. `storeFile` accepts an absolute path
(recommended) or a path relative to the project root.

## 3. Versioning

Both values live in `app/build.gradle` (`defaultConfig`):

```gradle
versionCode 1        // integer, must increase with every shared build
versionName "1.0"    // displayed in the About screen
```

- `versionCode` is what Android uses to compare installs: **always increment it** before
  shipping a new APK to someone who already has the app.
- `versionName` is user-facing; bump it for noticeable changes (e.g. `1.1`, `1.2`).
- Both variants (`debug` and `release`) share these values; the debug variant is distinguished
  by its `.debug` application ID suffix, so both can be installed side by side.

## 4. Building

```bash
# Signed release APK
./gradlew assembleRelease

# Optional: a versioned copy, easier to share
cp app/build/outputs/apk/release/app-release.apk ~/Desktop/SpinOff-1.0.apk
```

Output: `app/build/outputs/apk/release/app-release.apk` (~7 MB, universal APK — the app has no
native libraries, so no ABI split is needed).

An **AAB** is only required by the Play Store; it is useless for sideloading:

```bash
./gradlew bundleRelease   # app/build/outputs/bundle/release/app-release.aab
```

## 5. Verifying the signature

```bash
SDK=$(grep '^sdk.dir=' local.properties | cut -d= -f2-)
"$SDK/build-tools/36.1.0/apksigner" verify --print-certs --verbose \
  app/build/outputs/apk/release/app-release.apk
```

Expected: `Verifies`, `v2 scheme: true`, `v3 scheme: true`, and the `CN=SpinOff` certificate.
A quick sanity check of the metadata:

```bash
"$SDK/build-tools/36.1.0/aapt2" dump badging app/build/outputs/apk/release/app-release.apk | head -3
```

`application-debuggable` must **not** appear in the output.

## 6. Sharing and installing

- Send the APK (Drive, WeTransfer, direct message…). The file is not compressed further by
  messaging apps, but some block `.apk`: a `.zip` or a Drive link avoids that.
- On the device, the user must allow **"Install unknown apps"** for the app used to open the
  file (browser, file manager, messaging app).
- **Play Protect** may show a warning ("app built for an older Android version" or "unknown
  developer"): it can be bypassed with *Install anyway*. Nothing can suppress it for a
  sideloaded, self-signed APK.
- Updates install **over** the existing app (same application ID + same signing key), keeping
  the local Room database. A signature mismatch forces an uninstall.

## 7. What the release build changes

- `BuildConfig.DEBUG = false`: `LogUtils` becomes silent and the OkHttp logging interceptor
  drops to `Level.NONE` (no URL, no API key in Logcat).
- Lint runs the `lintVitalRelease` gate as part of `assembleRelease`.
- R8/minification stays **disabled** (`minifyEnabled false`) on purpose: the project relies on
  Lombok, Room, Gson and reflection, and the APK size is not a constraint for a personal app.
  Enabling it requires completing `app/proguard-rules.pro` and a full manual regression pass.

## 8. Known limitation: the TMDB API key

`BuildConfig.TMDB_API_KEY` is compiled into the APK: anyone holding the file can extract it.
For a personal build shared with a few friends this is acceptable, but:

- never publish the APK publicly (GitHub release, forum, store…);
- if the key leaks, regenerate it on [themoviedb.org](https://www.themoviedb.org/settings/api)
  and rebuild;
- a real distribution would require a backend proxy or per-user keys.
