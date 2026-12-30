# 🔐 Secure Keypad

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20%2F%20Material3-brightgreen.svg)](https://developer.android.com/jetpack/compose)
[![Security](https://img.shields.io/badge/Security-EncryptedSharedPreferences-red.svg)](https://developer.android.com/topic/security/data)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-28-orange.svg)](https://developer.android.com)

A modern, highly secure **Android PIN Authentication Application** built with **Jetpack Compose** and Android Security best practices. 

The application implements defense-in-depth mechanisms to protect user credentials against shoulder surfing, brute-force attacks, reverse engineering, and timing side-channel attacks.

---

## 🌟 Key Features

- **🔀 Randomized Keypad Layout**: Keypad digits (0–9) are shuffled on every screen load to prevent shoulder surfing, finger-tracking, and screen-recording exploits.
- **🔑 PBKDF2 Password Hashing**: PINs are never stored in plain text. PIN hashing utilizes `PBKDF2WithHmacSHA256` with a cryptographically secure 16-byte random salt, 20,000 iterations, and a 256-bit derived key.
- **🛡️ Hardware-Backed Encrypted Storage**: Key-value pairs are stored securely in `EncryptedSharedPreferences` backed by the **Android KeyStore** system (`MasterKey` with AES-256 GCM value encryption and AES-256 SIV key encryption).
- **⏱️ Constant-Time Verification**: Prevents timing side-channel attacks by evaluating PIN hashes using `MessageDigest.isEqual()`.
- **🚨 Persistent Brute-Force Lockout**: Automatically locks out authentication for 30 seconds after 3 consecutive failed attempts. Lockout state persists across app restarts using system clock evaluation.
- **📱 Modern Jetpack Compose UI**: Built with 100% Kotlin, Material Design 3, stateful UI components, smooth navigation transitions, and full lifecycle support.

---

## 🔒 Security Architecture

```
                 +-----------------------------------+
                 |           User PIN Input          |
                 +-----------------------------------+
                                   |
                                   v
             +-------------------------------------------+
             |         Cryptographic Salt Generator      |
             |           (SecureRandom 16-byte)          |
             +-------------------------------------------+
                                   |
                                   v
             +-------------------------------------------+
             |           PBKDF2 Key Derivation           |
             |       (PBKDF2WithHmacSHA256, 20k iters)   |
             +-------------------------------------------+
                                   |
                                   v
             +-------------------------------------------+
             |        EncryptedSharedPreferences         |
             |      (AES-256 GCM + Android KeyStore)     |
             +-------------------------------------------+
```

| Security Metric | Implementation Details |
|---|---|
| **Salt Generation** | 16-byte cryptographically secure random bytes via `java.security.SecureRandom` |
| **Hash Algorithm** | `PBKDF2WithHmacSHA256` (20,000 iterations, 256-bit key length) |
| **Storage Engine** | `androidx.security.crypto.EncryptedSharedPreferences` |
| **Key Management** | `androidx.security.crypto.MasterKey` (AES256_GCM scheme) |
| **Hash Comparison** | `MessageDigest.isEqual()` (constant-time verification against timing attacks) |
| **Brute-Force Defense** | 3 max failed attempts triggers a mandatory 30-second lockout timer |

---

## 🛠️ Tech Stack & Dependencies

- **Language:** Kotlin 2.x
- **UI Framework:** Jetpack Compose (Material 3)
- **Architecture Pattern:** MVVM (Model-View-ViewModel) + Clean Architecture Layering
- **Navigation:** Navigation Compose (`androidx.navigation:navigation-compose`)
- **State & Concurrency:** Kotlin Coroutines (`Dispatchers.IO`), `StateFlow`, `mutableStateOf`
- **Lifecycle Management:** Lifecycle KTX, `LifecycleResumeEffect`
- **Security Library:** AndroidX Security Crypto (`androidx.security:security-crypto:1.1.0`)

---

## 📱 User Flow

1. **Initial Setup (First Run)**:
   - **Create PIN Screen**: Prompt user to enter a new 4-digit PIN on a randomized keypad.
   - **Confirm PIN Screen**: Verify the entered PIN against the creation attempt. If matched, the hashed PIN and salt are securely written to `EncryptedSharedPreferences`.
2. **Authentication (Subsequent Runs)**:
   - **PIN Screen**: Prompts user for PIN verification.
   - **Lockout Screen**: Activated if 3 wrong attempts occur. Displays a live countdown timer disabling keypad inputs.
3. **Protected Area**:
   - **Home Screen**: Granted upon successful PIN verification.

---

## 📂 Project Structure

```
securekeypad/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/mehul/securekeypad/
│   │   │   │   ├── data/
│   │   │   │   │   └── LocalDataSource/
│   │   │   │   │       ├── PinSecurityManager.kt   # Core encryption & PBKDF2 hashing logic
│   │   │   │   │       └── SharedPrefs.kt          # Lockout state & persistent storage
│   │   │   │   ├── presentation/
│   │   │   │   │   ├── screens/
│   │   │   │   │   │   ├── createPinScreen.kt      # Initial PIN creation UI
│   │   │   │   │   │   ├── confirmPinScreen.kt     # PIN confirmation UI
│   │   │   │   │   │   ├── PinScreen.kt            # Authentication & Lockout UI
│   │   │   │   │   │   ├── homeScreen.kt           # Authenticated destination UI
│   │   │   │   │   │   └── component.kt            # Reusable Keypad Button & Row components
│   │   │   │   │   └── viewmodel/
│   │   │   │   │       └── viewmodel.kt            # State Management (MainViewModel)
│   │   │   │   ├── ui/theme/                       # Compose Colors, Themes, and Typography
│   │   │   │   └── MainActivity.kt                 # NavHost & Navigation Routing
│   │   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml                          # Version Catalog
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Ladybug / Jellyfish or newer
- **JDK**: Java 11 or higher
- **Minimum Android SDK**: API Level 28 (Android 9.0)
- **Target Android SDK**: API Level 36 / 37

### Setup & Installation

1. **Clone the repository**:
   ```bash
   git clone https://github.com/malimehul01/securekeypad2.git
   cd securekeypad2
   ```

2. **Open in Android Studio**:
   - Open Android Studio and select `Open an existing project`.
   - Select the `securekeypad2` root folder.

3. **Build the Project**:
   ```bash
   ./gradlew assembleDebug
   ```

4. **Run on Emulator or Physical Device**:
   - Connect an Android device with Developer Options & USB Debugging enabled (Android 9+).
   - Click **Run** in Android Studio or execute:
     ```bash
     ./gradlew installDebug
     ```

---

## 📄 License

This project is open-source and available under the [MIT License](https://opensource.org/licenses/MIT).

---
Made with ❤️ by [Mehul](https://github.com/malimehul01)
