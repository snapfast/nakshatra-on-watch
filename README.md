<p align="center">
  <img src="docs/assets/android-banner.png" alt="Nakshatra On Watch for Android" width="800" />
</p>

<p align="center">
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.1.2/NakshatraOnWatch-v1.1.2.apk">
    <img src="docs/assets/download-android-apk.png" alt="Download Android APK v1.1.2" width="300" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.1.2/NakshatraOnWatch-v1.1.2.apk"><strong>Direct APK Download (v1.1.2 · ~1.7 MB)</strong></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases/latest">All Releases &amp; SHA-256</a>
  &nbsp;·&nbsp;
  <a href="LICENSE">MIT License</a>
</p>

---

**Nakshatra On Watch** is an open-source, offline-first Android application that computes real-time **Moon Nakshatra** (lunar mansion), **Pada**, **Planetary Hora**, **Vedic Panchang**, and **lunar telemetry**, delivering distinct phone and smartwatch alerts.

---

## 📥 Download & Install (Android 8.0+)

| Package | Version | Size | Checksum |
|---|---|---|---|
| [`NakshatraOnWatch-v1.1.2.apk`](https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.1.2/NakshatraOnWatch-v1.1.2.apk) | `v1.1.2` | `~1.7 MB` | [`NakshatraOnWatch-v1.1.2.apk.sha256`](https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.1.2/NakshatraOnWatch-v1.1.2.apk.sha256) |

1. Tap the **Download Android APK** button above on your Android phone (Android 8.0 / API 26 or newer).
2. Open the downloaded `NakshatraOnWatch-v1.1.2.apk` and allow **Install unknown apps** for your browser or file manager if prompted.
3. Grant **Notification permission** on first launch (Android 13+).
4. *(Optional for Smartwatch Mirroring)* Open your watch companion app (boAt Wave, Galaxy Wearable, Zepp, NoiseFit, Mi Fitness, etc.) → **App Notifications** → enable **Nakshatra On Watch**, then tap **Test Nakshatra** or **Test Pada** in the app.

---

## ✨ Features

- **100% Offline Astronomical Engine**:
  - **Jean Meeus** lunar theory (Chapter 47) and solar coordinates (Chapter 25) with nutation and planetary perturbations.
  - Official **Lahiri (Chitra Paksha) Ayanamsa** conversion to sidereal coordinates.
  - Numerical boundary root-finding for exact entry, exit, and next-Pada timestamps.
- **Planetary Hora & 24-Hour Schedule**:
  - Calculates local **Sunrise** and **Sunset** using Meeus / NOAA solar zenith algorithms (defaulting to **New Delhi, IN**, with an offline city picker — zero GPS permissions required).
  - Tracks all **12 Day Horas** and **12 Night Horas** in Chaldean order with planetary guidance, remaining countdown, Vedic Vara, and optional Hora-change notifications.
- **Vedic Panchang & Telemetry**:
  - **Tithi** (1–30, Shukla/Krishna Paksha, `%` elapsed), **Nitya Yoga** (1–27 + quality tag), **Karana**, **Vara** (weekday & lord), **Moon Phase & Illumination %**, **Lunar Age**, **Moon Angular Speed** (`°/day` & `°/hr`), **Navamsa (D9)**, and **Sun Nakshatra/Pada**.
  - **5-Day Upcoming Nakshatra Schedule** with exact transition dates, clock times, and spans.
- **Complete 27 Nakshatras Reference**:
  - Devanagari & English names, all **108 Pada Aksharas** (naming syllables), Ruling Graha, Presiding Deity, Symbol, Gana, Yoni, Nadi, Guna, Muhurta Category, and Rashi span.
- **Distinct Phone & Smartwatch Notifications**:
  - **Nakshatra Changes (`nakshatra_channel_nakshatra_change`)**: Plays a deep celestial bell triad (`sound_nakshatra_change.wav`) + double vibration.
  - **Pada Changes (`nakshatra_channel_pada_change`)**: Plays a light ascending crystal chime (`sound_pada_change.wav`) + gentle pulse.
  - **1-Hour Pre-Alerts & Live Status**: Background `WorkManager` (30-min checks) + `AlarmManager` exact alarms + optional Foreground Service status notification.
  - **Universal Smartwatch Mirroring**: Works with any Bluetooth smartwatch that mirrors Android notifications.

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

### Release Signing (Optional)
`./gradlew assembleRelease` builds an installable, R8-minified APK out of the box (automatically using Android's built-in debug signing when no custom keystore is configured).

For Play Store or persistent-key distribution, optionally create a local keystore (kept **outside** git):

```bash
keytool -genkeypair -v -keystore release-keystore.jks -keyalg RSA -keysize 2048 -validity 10000 -alias nakshatra
```

Configure it via a gitignored `keystore.properties` file in the project root:
```properties
storeFile=/absolute/path/to/release-keystore.jks
storePassword=your_store_password
keyAlias=nakshatra
keyPassword=your_key_password
```
Or configure GitHub Actions repository secrets (`SIGNING_KEYSTORE_BASE64`, `SIGNING_STORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`) before pushing a `v*` tag to `.github/workflows/release.yml`.

---

## 📄 License

Licensed under the [MIT License](LICENSE).
