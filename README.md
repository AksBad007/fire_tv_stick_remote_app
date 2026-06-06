# Fire TV Stick Volume App 📺🔊

![Version](https://img.shields.io/badge/version-1.0.0-blue.svg)
![Build](https://img.shields.io/badge/build-passing-brightgreen.svg)
![Platform](https://img.shields.io/badge/platform-Android-orange.svg)

A modern Android application to control the volume of your Fire TV Stick directly from your smartphone.

## Why this app? 🤔
Standard Fire TV Stick (especially HD/Lite versions) remotes often lack dedicated volume control buttons. While you can usually control the TV volume via HDMI-CEC, some setups don't support it, or you might want to control the **internal software volume** of the Fire TV Stick itself. This app solves that by sending ADB commands over the network.

---

## 🛠 Features
- **Direct Volume Control**: Software-level volume up, down, and mute.
- **Persistent Connection**: RSA keys are saved locally, so you only need to authorize your TV once.
- **Modern UI**: Built with Jetpack Compose and Material3 with a sleek dark theme.
- **Auto-save IP**: Remembers the last connected device for quick access.

---

## 🚀 Setup Instructions

### 1. Enable ADB Debugging on Fire TV
To allow this app to communicate with your Fire TV:
1. Navigate to **Settings** > **My Fire TV** > **About**.
2. Click on your **Device Name** (e.g., Fire TV Stick) **7 times** until it says "You are now a developer."
3. Go back to **Settings** > **My Fire TV**.
4. Select **Developer Options**.
5. Enable **ADB Debugging**.

### 2. Find your Fire TV's IP Address
1. Navigate to **Settings** > **My Fire TV** > **About**.
2. Select **Network**.
3. Your **IP Address** will be listed on the right (e.g., `192.168.1.15`).

---

## 📦 Dependencies
This project uses the following libraries:
- **Kadb**: Direct ADB communication without a server.
- **Jetpack Compose**: Modern Android toolkit for building native UI.
- **Material3**: Google's latest design system.
- **Okio**: Efficient I/O for persistent RSA key storage.
- **Coroutines**: Asynchronous programming for network operations.

---

## 📸 Usage
1. Open the app.
2. Enter the **IP Address** of your Fire TV Stick.
3. Tap **CONNECT**.
4. On your TV, a prompt will appear: "Allow USB debugging?". Check **"Always allow from this computer"** and select **OK**.
5. Use the icons to control your volume!

---

## 📄 License
This project is licensed under the MIT License.
