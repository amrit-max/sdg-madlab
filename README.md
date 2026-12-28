# AquaWise - Smart Water & AI Footprint Tracker

AquaWise is a native Android app (Java) for tracking personal water use, estimating the
indirect water footprint of AI use, and building better habits through personalised tips
and gamification. Everything is stored on the phone; there is no login and no cloud.

## Tech Stack
- **Language**: Java
- **UI**: XML layouts, Material Design 3
- **Architecture**: MVVM + Repository, single-activity host with fragments
- **Storage**: Room (SQLite on the device) + SharedPreferences
- **Background work**: WorkManager (daily reminder)
- **Charts**: MPAndroidChart

## Features
- **Onboarding questionnaire**: household, bathroom, kitchen, laundry, outdoor and AI habits.
- **Water tracking**: quick-log buttons plus 11 activity types (shower, bath, toilet, brushing,
  dishes, cooking, drinking, laundry, garden, car wash, other) with litre estimates.
- **AI footprint**: estimates data-centre cooling water per prompt / image / video.
- **Dashboard**: today's home + AI footprint, a real last-7-days chart, and an insight from your logs.
- **Recommendation engine**: 11 rules driven by the onboarding answers and last week's logs,
  each with an estimated saving in litres per week. Completed / dismissed tips never return.
- **Gamification**: XP with daily caps, 5 levels, day-by-day streaks, 4 daily challenges that
  fill in automatically, and 6 badges that unlock on real conditions.
- **Reminders**: a 7 PM WorkManager job that only notifies on days nothing was logged.
- **Reset**: Profile → Reset app wipes all data so the demo can be run again from scratch.

## Build & run
```
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
Unit tests for the engines: `./gradlew testDebugUnitTest`
