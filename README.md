# 🚲 E-Bike Security System (ESP32 + Android App)

![Android](https://img.shields.io/badge/Android-Kotlin-3DDC84?style=for-the-badge&logo=android)
![ESP32](https://img.shields.io/badge/ESP32-C++-E82629?style=for-the-badge&logo=espressif)
![Bluetooth](https://img.shields.io/badge/Bluetooth-BLE-0082FC?style=for-the-badge&logo=bluetooth)

A complete IoT ecosystem designed to secure and control an E-Bike. 
This project includes the **C++ Firmware for the ESP32** and a custom **Android Application** built with Kotlin, featuring a stunning Cyberpunk/Neon user interface.

## ✨ Features

* **Dual Security Control**: Independently lock and unlock the E-Bike's Battery and Rear Wheel.
* **Bluetooth Low Energy (BLE)**: Seamless, fast, and energy-efficient connection between the smartphone and the E-Bike.
* **Real-Time Status**: The app listens to BLE notifications to update the physical lock status instantly.
* **Fallback Web Server**: The ESP32 hosts a WiFi Access Point with a built-in Web GUI, allowing control even without the Android app.
* **Cyberpunk UI**: Custom dark theme, neon glow effects, and the *Orbitron* font for a futuristic look.

---

## 📸 Screenshots

| Android App Interface |
| :---: |
| *(Add your screenshot here by dragging and dropping the image into the GitHub editor)* |
| `![App GUI](link-to-image)` |

---

## 📂 Repository Structure

This is a monorepo containing both the hardware firmware and the software application:

    E-Bike-Security-System/
    │
    ├── Android_App/         # The complete Android Studio Project (Kotlin/XML)
    │
    ├── ESP32_Firmware/      # The C++ code for the ESP32 (Arduino IDE / VS Code + PlatformIO)
    │
    └── README.md            # This documentation file

---

## 🛠️ Hardware Requirements

* **ESP32** Microcontroller (e.g., NodeMCU-32S)
* Motor Driver (for PWM control of the physical locks)
* Limit switches / Microswitches (to detect `LOCKED` / `UNLOCKED` states)
* 12V/5V Power supply system (depending on your locks)

---

## 🚀 Getting Started

### 1. ESP32 Firmware Setup
1. Open the `ESP32_Firmware` folder using **Arduino IDE** or **VS Code (PlatformIO)**.
2. Open the main `.ino` or `.cpp` file.
3. **IMPORTANT**: Change the default WiFi AP credentials before flashing!
   (Change the `ssid` and `password` variables in the code).
4. Verify the Pinout definitions to match your wiring (PWM channels, Switch inputs).
5. Flash the code to your ESP32.

### 2. Android App Setup
1. Open **Android Studio**.
2. Select `File > Open...` and select the `Android_App` folder.
3. Let Gradle sync the project (`minSdk` is set to 24 for stable BLE support).
4. Run the app on your physical Android device (BLE cannot be tested on the emulator).
5. Ensure Bluetooth and Location Services are turned on on your phone.
6. Click **"CONNETTI E-BIKE"** to automatically scan and connect to the ESP32.

---

## ⚙️ How it works (BLE Communication)

The app and the ESP32 communicate via custom BLE Characteristics.

* **Service UUID**: `4fafc201-1fb5-459e-8fcc-c5c9c331914b`
* **Characteristic UUID**: `beb5483e-36e1-4688-b7f5-ea07361b26a8`

**Commands sent from App to ESP32:**
* `BAT_LOCK` / `BAT_UNLOCK`
* `WH_LOCK` / `WH_UNLOCK`
* `STATUS` (Requests current state)

**Notifications sent from ESP32 to App:**
* String format: `BAT:BLOCCATO | WH:SBLOCCATO`

---

## 👨‍💻 Author

Developed by **[RuggeroCadamuroITA](https://github.com/RuggeroCadamuroITA)**.

Feel free to fork this project, submit pull requests, or use it as a starting point for your own smart vehicle projects!

---
*If you like this project, consider leaving a ⭐ on the repository!*