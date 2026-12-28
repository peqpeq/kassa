# Talon

Offline TOTP authenticator for Android 11+. No accounts, ads or internet permission.

- QR scanning, manual entry, `otpauth://` links, Google Authenticator export
- Secrets encrypted with an Android Keystore key, fingerprint or screen lock to open
- Password-protected backup file (PBKDF2 + AES-256-GCM)

```bash
./gradlew testDebugUnitTest assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

The release build is signed with the local debug key (`~/.android/debug.keystore`).
Updates must be signed with the same key, so keep a copy of it.
