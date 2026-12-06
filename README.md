# Q-Cloud Sentinel 🛡️⚡
> **Weather-Adaptive Quantum-Inspired Cloud Telemetry Guard**
> *Built natively in 100% Java & XML for Android (minSdk 24, targetSdk 34)*

---

### 🌐 Live Interactive Web Demo (No Phone/Installation Needed)
Click the link below to run and test **Q-Cloud Sentinel** live directly inside your web browser:
👉 **[🎮 Launch Live Web Demo on Appetize.io](https://appetize.io/launch/app/android/com.qcloudsentinel.app?device=pixel7&osVersion=13.0&toolbar=true)**

---

## 🌟 Executive Summary

**Q-Cloud Sentinel** is an advanced, weather-adaptive quantum-inspired cloud telemetry guard designed to secure, route, and audit critical atmospheric sensor data streams across global multi-region cloud infrastructures.

The system combines **Quantum Key Distribution (BB84 QKD)** simulation, **Quantum Bit Error Rate (QBER %)** channel health analysis, **inverse-latency quantum probability route selection**, **circuit breaker isolation**, **SHA-256 entangled signature verification**, **bit-flip tamper detection**, **WorkManager priority queuing**, and an **immutable hash-chained audit ledger**.

---

## 🚀 Key Features & Architecture (8 Dedicated Screens)

```
┌────────────────────────────────────────────────────────────────────────────────────────┐
│                                   Q-CLOUD SENTINEL                                     │
├───────────────────┬───────────────────┬───────────────────┬────────────────────────────┤
│  1. Weather &     │  2. Cloud Latency │  3. Quantum       │  4. BB84 Quantum Key       │
│     Atmospheric   │     Radar &       │     Probability   │     & Eavesdropper         │
│     Detector      │     Breaker       │     Router        │     Guard                  │
├───────────────────┼───────────────────┼───────────────────┼────────────────────────────┤
│  5. Telemetry     │  6. Entangled     │  7. Resilient     │  8. Hash-Chained           │
│     Payload &     │     SHA-256 &     │     Priority      │     Cryptographic          │
│     Cost Estimator│     Tamper Lab    │     Queue & Sync  │     Audit Ledger           │
└───────────────────┴───────────────────┴───────────────────┴────────────────────────────┘
```

### 1. Weather & Atmospheric Detector
- Presets for *Clear Sky*, *Haze/Heat*, *Heavy Rain*, and *Thunderstorm*.
- Live tracking of Temperature (°C), Humidity (%), Storm Severity Index ($0-10$), and automatic atmospheric noise injection ($+2\%$ to $+28\%$).
- **Viva Demo Launcher**: Pre-configured scenarios (*Demo 1: Clear Weather*, *Demo 2: Thunderstorm + Eve Intercept*, *Demo 3: Tamper Attack Test*).

### 2. Multi-Region Cloud Latency Radar & Circuit Breaker
- Real-time latency probing across AWS global regions (*AWS N. Virginia*, *AWS Ireland*, *AWS Singapore*, *AWS São Paulo*).
- Weather storm latency penalties ($+12\text{ ms}$ per storm index).
- **Circuit Breaker Pattern**: Isolates degraded endpoints into a `TRIPPED` state when RTT exceeds $200\text{ ms}$, with manual cooldown recovery.

### 3. Quantum Probability & Multi-Path Router
- Calculates normalized inverse-latency quantum probability weights ($W_i = \frac{1}{\text{RTT}_i + \text{Penalty}_i + 1}$).
- Selects primary optimal cloud region via probability distribution collapse.
- **Dual-Region Split**: Replicates high-priority or storm payloads across two independent cloud paths simultaneously.

### 4. BB84 Quantum Key & Eavesdropper Guard
- Simulates BB84 Quantum Key Distribution photon polarization comparisons.
- Combines atmospheric noise + manual channel noise ($0\%-50\%$) + Eve interception.
- Evaluates QBER against dynamic safety thresholds ($\le 8.0\%$ for `HIGH` priority, $\le 11.0\%$ for `NORMAL` priority).
- **Quantum Key Rotation**: Generates new key IDs (`QK-XXXXXXXX`) with rotation timestamps.

### 5. Telemetry Payload Builder & Cost Estimator
- Structured weather telemetry JSON packet builder (`stationId`, `weather`, `tempC`, `humidity`, `stormIndex`, `priority`).
- **Conditional GZIP Optimization**: Evaluates raw bytes vs. GZIP bytes, applying GZIP only when compressed size is smaller than raw size (avoiding GZIP header overhead on tiny packets).
- Battery level integration via `BatteryManager` and transfer cost estimation.

### 6. Entangled SHA-256 Integrity & Tamper Lab
- Computes 64-character SHA-256 entangled signatures binding payload, target region, and timestamp.
- **Bit-Flip Attack Simulator**: Alters 1 character in the payload to demonstrate real-time signature verification failure and `TAMPER DETECTED` alerts.

### 7. Resilient Priority Queue & WorkManager Sync
- Room SQLite local database persistence with priority-based queuing (`HIGH` before `NORMAL`).
- Real-time `ConnectivityManager` network status monitor and Offline Mode force switch.
- `CloudSyncWorker` background sync via AndroidX `WorkManager`.

### 8. Hash-Chained Cryptographic Audit Ledger
- Immutable, blockchain-style execution history linking records via SHA-256 hash chaining (`prevHash -> currentHash`).
- **"Verify Ledger Chain"**: Validates cryptographic continuity across all historical records.
- Report Summary Exporter via Android `Intent.ACTION_SEND`.

---

## 📱 Live Web Demo & Releases

- 🎮 **Live Web Demo**: [Run in Browser on Appetize.io](https://appetize.io/launch/app/android/com.qcloudsentinel.app?device=pixel7&osVersion=13.0&toolbar=true)
- 📦 **Download APK**: [GitHub Official Release v1.0.0](https://github.com/emanmaqsoodawan/Q-Cloud-Sentinel/releases)

---

## 🛠️ Tech Stack & Dependencies

- **Language**: 100% Java
- **UI Framework**: Native XML Layouts, Material Design 3 (`com.google.android.material`), Dark Quantum Palette
- **Database**: Room Persistence Library (`androidx.room:room-runtime:2.6.1`) with Java Annotation Processor
- **Background Tasks**: AndroidX WorkManager (`androidx.work:work-runtime:2.9.0`) & Java `ExecutorService`
- **Networking**: `java.net.HttpURLConnection` REST Client (POST payloads to `https://httpbin.org/post`)
- **Compatibility**: Minimum SDK 24 (Android 7.0), Target SDK 34 (Android 14)

---

## 📂 Repository Structure

```
QCloudSentinel/
├── app/
│   ├── src/main/
│   │   ├── java/com/qcloudsentinel/app/
│   │   │   ├── model/             # Data Entities (CloudRegion, TransmissionRecord)
│   │   │   ├── data/              # Persistence (TransmissionDao, AppDatabase)
│   │   │   ├── engine/            # Core Quantum & Cloud Modules (Radar, BB84, Router, Ledger, etc.)
│   │   │   ├── worker/            # WorkManager Background Worker (CloudSyncWorker)
│   │   │   └── ui/                # Activities, Fragments & RecyclerView Adapters
│   │   ├── res/
│   │   │   ├── layout/            # Clean XML Layouts (activity_main, activity_m1 through m8)
│   │   │   ├── drawable/          # Custom Layer-List & Vector Drawables
│   │   │   └── values/            # Theme, Colors, and String Resources
│   │   └── AndroidManifest.xml    # Permissions & Activity Declarations
└── build.gradle.kts               # Gradle Build Configuration
```

---

## ⚡ Quick Start & Installation

1. **Clone the Repository**:
   ```bash
   git clone https://github.com/emanmaqsoodawan/Q-Cloud-Sentinel.git
   ```
2. **Open in Android Studio**:
   - Launch Android Studio.
   - Select **Open** and choose the `QCloudSentinel` folder.
3. **Build & Run**:
   - Allow Gradle Sync to finish.
   - Connect an Android device or launch an Emulator (API 24+).
   - Click **Run `app`** (`Shift + F10`).

---

## 📜 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
