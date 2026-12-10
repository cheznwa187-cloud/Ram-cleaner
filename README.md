# A32 TURBO

A native, non-root Android utility built with Kotlin, Jetpack Compose, and Material 3. It reads Android-provided memory, internal storage, and battery status locally and provides direct shortcuts to relevant system tuning settings. It does not kill background processes, request broad permissions, collect user data, or claim to pin other apps in RAM.

## Features

- **Live Device Status**: Reads available/total RAM (`ActivityManager.MemoryInfo`), available/total internal storage (`StatFs`), and battery capacity (`BatteryManager`), refreshing automatically on resume or when tapping **Refresh Device Status**.
- **System Tuning Shortcuts**: Opens Developer Options, Battery & Background App Settings, App Battery Usage, Storage & Cache Settings, and A32 TURBO App Settings, with graceful fallback to main System Settings when a screen is unavailable.
- **Transparent Guidance**: Explains why Android's native memory management should not be fought with fake RAM cleaners and highlights practical storage and background-app tips.

## Tech Stack

- Kotlin + Jetpack Compose + Material Design 3
- MVVM architecture (`MainViewModel` + `StateFlow` + `DeviceStatusRepository`)
- Edge-to-edge layout (`enableEdgeToEdge()`) with safe drawing insets
- Gradle Kotlin DSL (`AGP 9.1.1`, Android SDK 36, `minSdk 26`)
