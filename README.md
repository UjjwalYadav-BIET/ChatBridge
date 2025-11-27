# 💬 ChatBridge

> A modern WhatsApp-inspired real-time chat application built with Jetpack Compose and Firebase Authentication.

![Platform](https://img.shields.io/badge/platform-Android-green)
![Language](https://img.shields.io/badge/Kotlin-100%25-blueviolet)
![UI](https://img.shields.io/badge/Jetpack%20Compose-Material3-blue)
![Firebase](https://img.shields.io/badge/Firebase-Authentication-orange)
![Status](https://img.shields.io/badge/status-Active%20Development-success)
![Min SDK](https://img.shields.io/badge/minSdk-24-blue)
![Target SDK](https://img.shields.io/badge/targetSdk-34-brightgreen)

---

## 🚀 About ChatBridge

ChatBridge is a feature-rich messaging application inspired by WhatsApp, designed using **Jetpack Compose** and powered by **Firebase Authentication**. It offers a clean, modern UI with real-time features and smooth navigation, focusing on performance and user experience.

Whether you're chatting, browsing updates, or managing calls, ChatBridge delivers a seamless mobile messaging experience.

---

## ✨ Features

* 🔐 Firebase Phone Authentication
* 💬 Real-time chat UI (WhatsApp-style)
* 👤 Profile picture preview on tap
* 🔍 Live chat search functionality
* 🌗 Light & Dark Mode toggle
* 📂 Contacts list for starting new chats
* 🔄 Swipe navigation between tabs
* 📱 Bottom navigation (Chats / Updates / Calls)
* ⚙️ Settings screen with theme switch
* 🚪 Secure logout system

---

## 🛠 Tech Stack

* **Language:** Kotlin
* **UI:** Jetpack Compose + Material 3
* **Architecture:** MVVM
* **Authentication:** Firebase Phone Auth
* **State Management:** ViewModel + State
* **Navigation:** Jetpack Navigation Compose

---

## ⚙️ Installation

Follow these steps to run ChatBridge locally:

### 1️⃣ Clone the repository

```bash
git clone https://github.com/your-username/ChatBridge.git
```

### 2️⃣ Open in Android Studio

* File → Open → Select project folder

### 3️⃣ Sync Gradle

Let all dependencies download completely.

### 4️⃣ Setup Firebase

1. Go to Firebase Console
2. Create a new project
3. Add Android app (same package name)
4. Download `google-services.json`
5. Place it inside:

```
app/
```

### 5️⃣ Enable Phone Authentication

Firebase Console → Authentication → Sign-in Method → Enable Phone

### 6️⃣ Run the App

Use Emulator or Physical Device (Android 7.0+ recommended)

---

## 📱 Screenshots

| Splash Screen                     | Home Screen                   | Dark Mode                     |
| --------------------------------- | ----------------------------- | ----------------------------- |
| ![Splash](screenShots/splash.png) | ![Home](screenshots/home.png) | ![Dark](screenshots/dark.png) |

| Contacts                              | Profile Preview                             | Settings                              |
| ------------------------------------- | ------------------------------------------- | ------------------------------------- |
| ![Contacts](screenshots/contacts.png) | ![Profile](screenshots/profile_preview.png) | ![Settings](screenshots/settings.png) |

---

## 📁 Folder Structure

```bash
ChatBridge/
 ├── app/
 ├── screenshots/
 │   ├── splash.png
 │   ├── home.png
 │   ├── updates.png
 │   ├── calls.png
 │   ├── contacts.png
 │   ├── profile_preview.png
 │   └── settings.png
 └── README.md
```

---

## 🧪 Future Improvements

* ✅ Real-time messaging using Firestore
* ✅ Typing indicators
* ✅ Voice calling
* ✅ Media sharing
* ✅ End-to-end encryption

---

## 🤝 Contributing

Contributions are welcome!

1. Fork the repository
2. Create a new branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

---

## 📜 License

This project is licensed under the MIT License.

---

## 👨‍💻 Developer

**Ujjwal Yadav**
Android Developer | Jetpack Compose Enthusiast

📍 Lucknow, India

---

⭐ If you like this project, give it a star on GitHub!
