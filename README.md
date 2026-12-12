<div align="center">

![AcademicGraph — Your academics. Your data. Your system.](assets/readme/1797116914609~2.jpg)

# AcademicGraph

**Your academics. Your data. Your system.**

An offline-first Android application for syllabus tracking, exam performance analytics, custom study metrics, and a customizable workspace powered by four distinct visual design systems.

![Platform](https://img.shields.io/badge/Platform-Android-2ED573?style=flat-square&logo=android&logoColor=000000)
![Language](https://img.shields.io/badge/Language-Kotlin-2ED573?style=flat-square&logo=kotlin&logoColor=000000)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-181A18?style=flat-square&logo=jetpackcompose&logoColor=2ED573)
![Storage](https://img.shields.io/badge/Storage-Room%20SQLite-181A18?style=flat-square)
![Privacy](https://img.shields.io/badge/Privacy-100%25%20Offline-181A18?style=flat-square)

[About](#about-academicgraph) •
[Key Features](#key-features) •
[Showcase](#application-showcase) •
[Interface Styles](#four-interface-styles) •
[How It Works](#how-academicgraph-works) •
[Tech Stack](#technology-stack) •
[Privacy](#privacy--offline-first-design) •
[Installation](#download--installation)

</div>

<p align="center">
  <img src="assets/readme/divider.png" alt="" width="100%" />
</p>

## About AcademicGraph

Most study trackers lock your academic progress behind cloud accounts, rigid templates, or noisy dashboards that get in the way of actual learning.

**AcademicGraph** brings together subject and chapter syllabus tracking, exam score history, user-defined study metrics, and diagnostic trend charts inside a calm, structured Android workspace. Built completely offline-first with local SQLite storage, it requires no sign-in, sends no telemetry, and lets you switch instantly between four full interface styles without losing a single feature or record.

---

## Key Features

### Modular Home Dashboard
- **Multi-Tab Workspace:** Switch between **Overview**, **Exams**, **Study**, **Performance**, and **Deep Dive** views tailored to both quick daily checks and detailed progress reviews.
- **Customizable Widgets:** Reorder, enable, or hide dashboard cards—including Overall Academic Progress, Syllabus Completion, Subject Breakdown, Exam Benchmark, Recent Performance, Test Performance Trend, Custom Metrics, and Attention Needed alerts.
- **Instant Workspace Switching:** Open the **Quick Style Switcher** directly from the top bar to change the entire visual style in one tap.

### Subjects & Chapter Syllabus Tracking
- **Organized Subject Library:** Create subjects with custom icons, accent colors, descriptions, and live completion rollups.
- **Granular Chapter Management:** Track individual chapters with completion states, mastery and difficulty indicators, revision tracking, notes, and user-defined custom fields.
- **Weak-Spot Visibility:** Automatically surfaces subjects and chapters that need attention so revision time stays focused.

### Tests & Exam Performance
- **Structured Assessment Ledger:** Record unit tests, quizzes, mock exams, and finals with obtained/total scores, automatic percentage calculations, dates, difficulty tags (`Easy`, `Medium`, `Hard`), and top-level **Avg**, **Best**, **Low**, and **Logged** summaries.
- **Mistakes to Revise:** Attach dedicated mistake reflections directly to any recorded test so weak areas stay visible right beside your score history.
- **Targeted Filtering:** Filter test history by subject and difficulty level to isolate progress or spot recurring weaknesses over time.

### Custom Metrics & Study Trackers
- **Flexible Personal Trackers:** Define your own numeric, counter, or progress indicators—such as study hours, questions solved, coding problems, or reading targets—with custom units and targets.
- **One-Tap Controls & Pinning:** Increment or decrement values directly from the Metrics screen using `-` / `+` controls, or pin favorite trackers right onto your Home Dashboard.

### Diagnostic Analytics & Global Search
- **Visual Trend Suites:** Inspect **Score Trend Over Time** curves against target goal lines, circular syllabus progress rings, **Syllabus vs Exam Performance** matrices, and **Chapter Confidence Distribution**—all drawn on custom Compose `Canvas` components and filterable by subject.
- **Instant Cross-Workspace Search:** Search across subjects, chapters, tests, and custom metrics from a unified Search screen with immediate navigation.

<div align="center">

![AcademicGraph Diagnostic Analytics — Score Trends & Syllabus Balance across Flat Material 3 and Liquid Material 3](assets/readme/showcase-analytics.png)

*Diagnostic analytics rendered identically across **Flat Material 3** (left) and **Liquid Material 3** (right), pairing score trajectories with goal benchmarks and subject-level syllabus matrices. All statistics, dates, and entries shown are demonstration data.*

</div>

### Appearance Studio & Personalization
- **Four Distinct Interface Styles:** Switch seamlessly between **Neumorphism**, **Neobrutalism**, **Flat Material 3**, and **Liquid Material 3** with every screen, card, chart, and navigation bar adapting cleanly.
- **Six Curated Color Themes:** Choose from **System**, **Paper Light**, **Warm Sepia**, **Obsidian**, **Midnight**, and true **AMOLED** pitch black.
- **Custom Accent Engine:** Pick from 7 calibrated accent presets (**Forest**, **Terracotta**, **Cobalt Ink**, **Ochre**, **Oxford Plum**, **Studio Teal**, **Monochrome**) or dial in any **Custom HSV / HEX** accent color.

<p align="center">
  <img src="assets/readme/divider.png" alt="" width="100%" />
</p>

## Application Showcase

<div align="center">

![AcademicGraph Core Application Showcase — Home Dashboard, Tests & Exams, and Custom Metrics](assets/readme/showcase-core.png)

*Left to right: **Home Dashboard** (`Liquid Material 3`), **Tests & Exams** assessment ledger (`Liquid Material 3`), and **Custom Metrics** personal trackers (`Flat Material 3`). All subjects, scores, dates, and tracker entries shown are demonstration data.*

</div>

<p align="center">
  <img src="assets/readme/divider.png" alt="" width="100%" />
</p>

## Four Interface Styles

<div align="center">

![AcademicGraph Appearance Studio — Four Interface Styles, One Complete Workspace](assets/readme/showcase-styles.png)

*Every feature, workflow, and chart works identically across all four built-in design languages. Left to right: **Appearance Studio** style and theme picker, **Liquid Material 3**, and **Neobrutalism**.*

</div>

<br />

| Style | Visual Character | Design System Details |
| :--- | :--- | :--- |
| **Neumorphism** | Soft Tactile UI | Extruded soft matte surfaces sharing canvas-parity tones, dual-direction diffused light and shade shadows, subtle bevel highlights, and carved inset progress troughs. |
| **Neobrutalism** | Bold Raw Print | High-contrast raw editorial geometry with crisp `2.dp` ink borders, zero-blur hard offset shadows, angular polyline charts, bold `Space Grotesk` display headers, and framed progress bars. |
| **Flat Material 3** | Clean Tonal M3 | Structured Material 3 tonal hierarchy with hairline dividers, balanced spacing, `Plus Jakarta Sans` typography, and high-clarity `JetBrains Mono` numeric data figures. |
| **Liquid Material 3** | Fluid Glass M3 | Translucent glass layers floating over a subtle ambient tonal wash, diagonal specular rim highlights, glossy capsule progress bars, and frosted navigation chrome. |

---

## How AcademicGraph Works

1. **Structure Your Syllabus** — Add your subjects with custom colors and icons, then break each one down into trackable chapters and custom fields.
2. **Log Exams & Study Metrics** — Record test scores with mistake notes and create personal counters for study hours, problem sets, or revision goals.
3. **Personalize Your Workspace** — Arrange your Home Dashboard widgets and pick your preferred combination of Interface Style, Color Theme, and Accent Color.
4. **Analyze & Back Up Locally** — Review score trajectories in **Analytics**, jump anywhere via **Search**, and export a full JSON snapshot whenever you want a portable backup.

---

## Technology Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & UI** | Kotlin, Jetpack Compose, Material Design 3, Edge-to-Edge `WindowInsets` |
| **Charts & Visuals** | Custom Compose `Canvas` (Progress Rings, Line Trend Charts, Inset & Specular Bars), Dual-Shadow & Glass Render Modifiers |
| **Typography** | Bundled local fonts (`Plus Jakarta Sans`, `Space Grotesk`, `JetBrains Mono`) |
| **Local Storage** | Android Room (SQLite, Schema v2), `SharedPreferences` (Appearance Config), Full Workspace JSON Export & Import |
| **Architecture & Navigation** | MVVM (`ViewModel`, `StateFlow`), Kotlin Coroutines & Flow, Jetpack Navigation Compose |
| **Testing** | JUnit, Kotlin Coroutines Test, Robolectric, Roborazzi |

---

## Privacy & Offline-First Design

AcademicGraph is architected from the ground up to keep your academic records strictly under your control:

- **Zero Accounts & Zero Tracking:** No login screens, no remote databases, no analytics SDKs, and no background network sync.
- **100% On-Device Persistence:** All subjects, chapters, tests, custom metrics, widget configurations, and appearance settings stay locally in Room SQLite (`academic_graph.db`) and local app preferences.
- **No Sensitive Permissions Required:** Runs cleanly without requesting storage, camera, location, contacts, or accessibility permissions.
- **Portable JSON Snapshots:** Export your entire academic workspace to JSON or import a snapshot directly from **Settings**, load a sample academic workspace for testing, or wipe all local data in one confirmation step.

<p align="center">
  <img src="assets/readme/divider.png" alt="" width="100%" />
</p>

## Download & Installation

Pre-compiled APKs for the latest build are available directly inside the [`apks/`](apks/) directory:

| File | Build Type | Size | SHA-256 |
| :--- | :--- | :--- | :--- |
| [`AcademicGraph-release.apk`](apks/AcademicGraph-release.apk) | Release | 17 MB | `1d99af33d7738c8191d313079c702e55808c1c9eebe36af5d2bea8cc3bf4ce2f` |
| [`AcademicGraph-debug.apk`](apks/AcademicGraph-debug.apk) | Debug | 27 MB | `2023c524d3d604650925fa4cc33f30516e62a3445893ca7049cf6625cda0f54f` |

### Building from Source

1. Clone the repository:
   ```bash
   git clone [https://github.com/Tysence/AcademicGraph-.git](https://github.com/Tysence/AcademicGraph-.git)
   cd AcademicGraph-
   ```
2. Build a debug or release APK using Gradle (requires Android SDK, Java 11+):
   ```bash
   ./gradlew :app:assembleDebug
   ```
   For a signed release build, provide your keystore environment variables:
   ```bash
   KEYSTORE_PATH=/path/to/upload.jks STORE_PASSWORD=*** KEY_PASSWORD=*** ./gradlew :app:assembleRelease
   ```
3. Compiled APKs are generated under `app/build/outputs/apk/`.

### Installation Guide

Since AcademicGraph is distributed outside the Google Play Store, Android may display standard sideloading prompts during installation.

1. **Download the APK**
   - Download `AcademicGraph-release.apk` (recommended for everyday use) from the [`apks/`](apks/) folder or the repository's **Releases** page.
   - Open the downloaded `.apk` file on your Android device (Android 7.0 / API 24 or higher).
2. **Allow Installation**
   - If prompted, allow your browser or file manager to install unknown apps.
   - Return to the installer and tap **Install**.
3. **Permissions**
   - AcademicGraph requires **no special or dangerous Android permissions** to operate—everything runs locally out of the box.

> **Security Notice:** Keep Google Play Protect enabled. Do not disable device-wide security protections to install AcademicGraph, and only install APKs obtained from this official repository or compiled directly from source.

---

## License

Refer to the repository's `LICENSE` file for licensing and usage terms.

---

<div align="center">

Maintained by [@Tysence](https://github.com/Tysence)

</div>
