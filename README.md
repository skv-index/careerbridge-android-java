# CareerBridge — Online Job Portal (Android)

An Android job-seeker registration app built in Java with Material Design 3 components.
Candidates fill in a registration form, pick technical skills, choose an experience level,
and submit an application that is validated and presented as a summary card.

## Download

A debug build is included for quick testing:

**[CareerBridge-debug.apk](CareerBridge-debug.apk)** — install on any device running Android 7.0 (API 24) or newer.

## Features

- **Registration form** — full name, email, 10-digit mobile number, and an educational
  qualification dropdown.
- **Technical skills** — Material filter chips for a preset skill list plus support for
  adding custom skills (duplicates are detected case-insensitively).
- **Experience level** — segmented Material button group (Fresher, 1–2, 3–5, 5+ years).
- **Validation** — inline field errors, keyboard-aware scrolling to the first invalid field,
  and Snackbar feedback. Errors clear as the user types.
- **Applicant summary** — generated applicant ID (`CB-XXXX`), formatted mobile number,
  selected skills, and submission timestamp, with *Edit Details* and *New Entry* actions.
- **Reset** — clears the form, chips, and errors.

## Tech stack

| | |
|---|---|
| Language | Java 17 |
| Min / target SDK | 24 / 35 |
| UI | Material Components 1.12, AndroidX AppCompat, ConstraintLayout, ViewBinding |
| Build | Gradle Kotlin DSL, Android Gradle Plugin 8.7.3 |

## Project structure

```
.
├── app/
│   └── src/main/
│       ├── java/com/careerbridge/jobportal/
│       │   ├── MainActivity.java          # Form, validation, summary logic
│       │   └── model/Applicant.java       # Applicant data model
│       ├── res/
│       │   ├── layout/activity_main.xml   # Material 3 registration screen
│       │   └── values/                    # Strings, colors, theme
│       └── AndroidManifest.xml
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Building

1. Open the project in Android Studio.
2. Let Gradle sync (it will download AGP 8.7.3 and the Android SDK 35 platform).
3. Run the `app` configuration on an emulator or device.

The Gradle wrapper (`gradlew`) is not committed, so builds are done from Android Studio
or with a local Gradle 8.9+ installation (`gradle assembleDebug`).

## License

No license has been added yet. All rights reserved by the author.
