# Касса

An offline authenticator for Android that shows one-time codes as paper tickets from a box office of the Russian Empire, pre-reform spelling included.

![Lock screen, ticket list, punched ticket and removal](docs/screens.png)

No accounts, no ads, no internet permission.

## Features

- **Codes** by TOTP (RFC 6238): SHA-1, SHA-256 and SHA-512, 6 to 8 digits
- **Adding**: QR scanner, manual entry, `otpauth://` links, Google Authenticator export
- **Tickets**: tap to copy and punch, drag to reorder, long press to edit or remove
- **Clipboard** is cleared 30 seconds after copying
- **Five looks**: emerald, bordeaux, stamped paper, night station, apothecary paper
- **Backup**: a password-protected file, with a reminder while something is not in one

A removed ticket is torn along its perforation:

![Tear animation](docs/tear.png)

## Security

- Secrets are encrypted with an AES-256-GCM key held in the Android Keystore
- Fingerprint or screen lock opens the app, again after 30 seconds away
- Screenshots are blocked in release builds, and Android cloud backup is off
- Backup files use PBKDF2-HMAC-SHA256 (600 000 iterations) and AES-256-GCM

The lock guards the screen: the Keystore key itself does not require authentication.
There is no password recovery for a backup file. HOTP (counter-based) codes are not supported.

## Build

Needs JDK 21 and the Android SDK; set `sdk.dir` in `local.properties`.

```bash
./gradlew testDebugUnitTest assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The release build is signed with the local debug key (`~/.android/debug.keystore`).
Updates must be signed with the same key, so keep a copy of it.

The debug build installs next to the real one as `app.kody.demo`, with its own empty vault and screenshots allowed.

## Layout

`app/src/main/java/app/kody` holds the logic (codes, links, encrypted storage, backup, clipboard),
`ui/` the Compose screens. The package and application id keep the first working name, `kody`,
so that updates keep the stored codes.

## Credits

Fonts: [Old Standard TT](licenses/OFL-OldStandard.txt) and [Oswald](licenses/OFL-Oswald.txt) (SIL OFL).
QR scanning: [ZXing Android Embedded](https://github.com/journeyapps/zxing-android-embedded) (Apache 2.0).
The code is under the [MIT license](LICENSE).
