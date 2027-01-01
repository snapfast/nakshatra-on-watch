<p align="center">
  <img src="docs/assets/android-banner.png" alt="Nakshatra On Watch" width="760" />
</p>

<h1 align="center">Nakshatra On Watch</h1>

<p align="center">
  Offline Moon Nakshatra, Pada, Planetary Hora, and Vedic Panchang alerts for Android phones and Bluetooth smartwatches.
</p>

<p align="center">
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.3.0/NakshatraOnWatch-v1.3.0.apk">
    <img src="docs/assets/download-android-apk.png" alt="Download Android APK v1.3.0" width="280" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.3.0/NakshatraOnWatch-v1.3.0.apk"><strong>NakshatraOnWatch-v1.3.0.apk</strong></a>
  &nbsp;&middot;&nbsp;
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.3.0/NakshatraOnWatch-v1.3.0.apk.sha256">SHA-256</a>
  &nbsp;&middot;&nbsp;
  <a href="https://github.com/snapfast/nakshatra-on-watch/releases">Releases</a>
  &nbsp;&middot;&nbsp;
  <a href="LICENSE">MIT License</a>
</p>

## Overview

- **Offline Ephemeris:** Jean Meeus lunar and solar calculations with Lahiri (Chitra Paksha) Ayanamsa.
- **Planetary Hora:** Solar sunrise/sunset and 24-hour Chaldean Hora schedule (defaults to New Delhi, IN; zero location permissions).
- **Vedic Panchang & Reference:** Tithi, Nitya Yoga, Karana, Vara, Navamsa (D9), lunar telemetry, upcoming transitions, and a searchable 27 Nakshatras & 108 Padas study atlas across **Today / Details / Alerts** tabs.
- **Watch Alerts & Widget:** Distinct Nakshatra, Pada, and hourly Hora notifications for any Bluetooth watch, plus a minimal home-screen widget.

## Install

1. Download and install [`NakshatraOnWatch-v1.3.0.apk`](https://github.com/snapfast/nakshatra-on-watch/releases/download/v1.3.0/NakshatraOnWatch-v1.3.0.apk) (Android 8.0+).
2. Allow notifications on first launch.
3. Enable notification mirroring for **Nakshatra On Watch** inside your smartwatch companion app.

## Build

Requires **JDK 17** and **Android SDK (API 34)**:

```bash
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

## License

[MIT](LICENSE)
