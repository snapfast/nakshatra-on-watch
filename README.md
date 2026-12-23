# न · Nakshatra On Watch

**Nakshatra On Watch** is an open-source, offline-first Android application that computes real-time **Moon Nakshatra** (lunar mansion), **Pada**, **Vedic Panchang**, and **lunar telemetry**, delivering distinct phone & smartwatch alerts for Nakshatra and Pada transitions.

---

## ✨ Features

- **100% Offline Astronomical Engine**:
  - **Jean Meeus** lunar theory (Chapter 47) & solar coordinates (Chapter 25) with nutation and planetary perturbations.
  - Official **Lahiri (Chitra Paksha) Ayanamsa** conversion to sidereal coordinates.
  - Numerical boundary root-finding for exact entry, exit, and next-Pada timestamps.
- **Vedic Panchang & Telemetry**:
  - **Tithi** (1–30, Shukla/Krishna Paksha, `%` elapsed), **Nitya Yoga** (1–27 + quality tag), **Karana**, **Vara** (weekday & lord), **Moon Phase & Illumination %**, **Lunar Age**, **Moon Angular Speed** (`°/day` & `°/hr`), **Navamsa (D9)**, and **Sun Nakshatra/Pada**.
  - **5-Day Upcoming Nakshatra Schedule** with exact transition dates, clock times, and spans.
- **Complete 27 Nakshatras Reference**:
  - Devanagari & English names, all **108 Pada Aksharas** (naming syllables), Ruling Graha, Presiding Deity, Symbol, Gana, Yoni, Nadi, Guna, Muhurta Category, and Rashi span.
- **Distinct Phone & Smartwatch Notifications**:
  - **Nakshatra Changes (`nakshatra_channel_nakshatra_change`)**: Plays a deep celestial bell triad (`sound_nakshatra_change.wav`) + double vibration.
  - **Pada Changes (`nakshatra_channel_pada_change`)**: Plays a light ascending crystal chime (`sound_pada_change.wav`) + gentle pulse.
  - **1-Hour Pre-Alerts & Live Status**: Background `WorkManager` (30-min checks) + `AlarmManager` exact alarms + optional Foreground Service status notification.
  - **Universal Smartwatch Mirroring**: Works with any Bluetooth smartwatch that mirrors Android notifications (boAt, Samsung Galaxy Watch, Amazfit, Noise, Fire-Boltt, Xiaomi, OnePlus, Garmin, Fitbit, Wear OS, etc.).

---

## 📥 Install for Users (GitHub Releases)

1. Go to the **Releases** page on GitHub and download `NakshatraOnWatch-v1.0.0.apk` (verify integrity with the `.sha256` file if desired).
2. Open the downloaded `.apk` on your Android phone (Android 8.0 / API 26 or newer) and allow installation from your browser/files app if prompted.
3. Grant **Notification permission** when launched (Android 13+).
4. *(Optional for Smartwatch Mirroring)* Open your watch's companion app (e.g., boAt Wave, Galaxy Wearable, Zepp, NoiseFit, Mi Fitness) → **App Notifications** → enable **Nakshatra On Watch**, then tap **Test Nakshatra** or **Test Pada** in the app.

---

## 🛠 Building & Releasing from Source

### Prerequisites
- **JDK 17**
- **Android SDK** (API 34, Build Tools 34.0.0)

### Build Commands
```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build debug APK
./gradlew assembleDebug

# Build minified & resource-shrunk release APK
./gradlew assembleRelease
```

### Signing a Public Release APK
For public distribution on GitHub Releases, Android requires the release APK to be signed. Create a local keystore (kept **outside** git):

```bash
keytool -genkeypair -v -keystore release-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias nakshatra
```

Configure signing via a gitignored `keystore.properties` file in the project root:
```properties
storeFile=/absolute/path/to/release-keystore.jks
storePassword=your_store_password
keyAlias=nakshatra
keyPassword=your_key_password
```
Or via GitHub Actions repository secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) when pushing a `v*` tag to trigger `.github/workflows/release.yml`.

---

## 📄 License

Licensed under the [MIT License](LICENSE).
