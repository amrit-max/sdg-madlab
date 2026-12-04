# AquaWise - Smart Water & AI Footprint Tracker

AquaWise is a native Android application developed in **Java** for personal water consumption tracking, AI-related indirect water footprint estimation, personalized conservation recommendations, and gamification.

## Tech Stack
- **Language**: Java
- **UI Toolkit**: XML Layouts & Material Design 3
- **Architecture**: MVVM, Repository Pattern, Single-Activity Navigation Host
- **Local Persistence**: Room Database (SQLite)
- **Cloud & Auth**: Firebase Authentication & Cloud Firestore
- **Background Processing**: WorkManager
- **Analytics & Charts**: MPAndroidChart

## Key Features
- **Secure Authentication**: Firebase Auth with offline session persistence.
- **Lifestyle Onboarding**: Multi-step questionnaire capturing household size, bathroom, kitchen, laundry, and AI usage habits.
- **Water Tracking & Calculation Engine**: CRUD operations for direct water consumption across 11 categories with measured vs. estimated accuracy tracking.
- **AI Water Footprint Estimation**: Calculates indirect data center cooling and power generation water usage from AI prompts and image generation.
- **Personalized Recommendations**: Hybrid rule-based and AI-powered tips with estimated water savings.
- **Gamification & Rewards**: 5 user levels, XP progression, streaks, achievement badges, and daily challenges.
- **Advanced Analytics**: MPAndroidChart weekly/monthly trends and unified dashboard comparison.
- **Notifications & Offline Support**: WorkManager reminders and background synchronization.

## Getting Started
1. Clone the repository.
2. Place your `google-services.json` file in the `app/` directory.
3. Open in Android Studio, sync Gradle, and run on an emulator or device.
