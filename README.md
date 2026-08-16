# LEAKLOCK – Smart Gas Leak Protection System

> **Tagline:** *"Your Safety. Our Priority."*

---

## 📌 Project Overview

**LeakLock** is an intelligent, real-time IoT gas safety ecosystem designed to protect households and commercial facilities from Liquefied Petroleum Gas (LPG) and Compressed Natural Gas (CNG) leaks. Combining semiconductor gas sensors, high-speed solenoid shutoff valves, cloud telemetry, and automated multi-channel emergency broadcast systems, LeakLock eliminates human response delay to neutralize gas hazards instantly.

---

## 🚀 Key Features

1. **Intelligent Gas Concentration Telemetry:**
   - Real-time 0–100% Lower Explosive Limit (LEL) monitoring with 18% nominal baseline.
   - Dynamic 3-stage visual & haptic indicator (Safe `<70%`, Warning `70–84%`, Critical `≥85%`).

2. **Automatic Solenoid Valve Actuation:**
   - Sub-second mechanical shutoff (<0.9s) when gas levels breach safety thresholds.
   - Animated visual pipeline telemetry showing real-time gas flow dynamics.
   - Manual one-tap shutoff testing and remote reopening safeguards.

3. **Multi-Channel Emergency Alert Engine:**
   - 85dB localized siren buzzer simulation with pulsing strobe light overlay.
   - Immediate 1-tap dispatch to Emergency Services (911 / Gas Utility Hotline).
   - Encrypted SMS, WhatsApp broadcast, and GPS location sharing with designated family members and neighbors.

4. **IoT Hardware Management & Diagnostics:**
   - Live telemetry for connected nodes (MQ Gas Detector Pro, Solenoid Valve Actuator, Smart Gateway Mesh Hub).
   - Over-The-Air (OTA) firmware upgrade simulation and automated 12-point diagnostic audits.

5. **Interactive Simulation Lab & Investor Demo Mode:**
   - **Progressive Gas Leak Simulation:** Step-by-step 20% → 35% → 55% → 75% Warning → 90% Emergency → Auto Shutoff → Family Alerts.
   - **1-Click Investor Demo HUD:** Automated 6-phase narrated walkthrough engineered for startup pitch presentations and engineering demonstrations.

6. **Safety Analytics & Preventative Maintenance:**
   - 24-hour gas exposure trend curve charting.
   - Scheduled maintenance checklists (hose inspections, valve cutoff checks, sensor mesh cleaning, buzzer tests).

7. **Adaptive Material 3 Design:**
   - Premium Dark Mode (Primary) with high-contrast safety accents (`#E53935` Safety Red, `#1976D2` Trust Blue, `#43A047` Success Green).
   - Crisp Light Mode with dynamic elevation and accessibility touch targets.

---

## 🛠️ Architecture & Tech Stack

- **Language:** Kotlin 2.x
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Architecture:** Clean MVVM (Model-View-ViewModel) + StateFlow & Coroutines
- **Reactive State:** Kotlin StateFlow with lifecycle-aware observation
- **Testing:** Robolectric + Roborazzi Screenshot Verification
- **Build System:** Gradle Kotlin DSL (`build.gradle.kts`)

---

## 📱 Hardware & IoT Nodes

| Device Node | Hardware Spec | Connectivity | Primary Function |
|---|---|---|---|
| **LeakLock Gas Detector Pro** | Semiconductor MQ Sensor + Temp/Humidity Sensor | BLE 5.2 / Zigbee 3.0 | 24/7 continuous gas concentration sampling |
| **LeakLock Solenoid Valve** | 12V DC Normally-Closed High-Flow Solenoid | Zigbee / Sub-GHz RF | Sub-second mechanical gas line isolation |
| **LeakLock Smart Gateway** | ARM Cortex-M4 Microcontroller + WiFi Mesh | 2.4GHz Wi-Fi + Cellular Fallback | Cloud synchronization and SMS/WhatsApp failover |

---

## ⚙️ Setup & Deployment Instructions

### Prerequisites
- Android Studio Ladybug or newer / AI Studio Cloud Build Container
- JDK 17+ / Android SDK Platform 36 (minSdk 24)

### Building the Application
Run compilation check:
```bash
gradle compileDebugKotlin
```

Run Robolectric unit & UI tests:
```bash
gradle :app:testDebugUnitTest
```

Generate Debug APK:
```bash
gradle :app:assembleDebug
```
Output APK location: `app/build/outputs/apk/debug/app-debug.apk`

---

## 📄 License & Safety Compliance
- **ISO 9001** Gas Detection Compliance
- **EN 50194-1** Electrical apparatus for the detection of combustible gases in domestic premises.
