# TwinCareer Android App (Kotlin + Jetpack Compose + Material 3)

> **Native Android Companion App for [`TwinCareer`](https://github.com/sigmahji/TwinCareer)**  
> Built as the mobile flagship of the next-generation rebuild of [`studentreplica`](https://github.com/sigmahji/studentreplica) (originally written in Python, now rebuilt as a pure HTML/CSS/JS Web App + this Native Android App).

---

## Download & Install APK

- **Direct Installable APK (Android 8.0+ / API 26+):** [`releases/TwinCareer.apk`](releases/TwinCareer.apk)
- Download `TwinCareer.apk` onto your Android device and tap to install.

---

## App Showcase (Captured Live on Pixel Emulator)

| Interactive Onboarding | Twin Hub & Completeness Ring | Semantic Match Radial Gauge | Obsidian Dark Mode & Interview Coach |
| :---: | :---: | :---: | :---: |
| ![Onboarding](screenshots/01_onboarding.png) | ![Twin Hub](screenshots/03_twin_hub.png) | ![Match Gauge](screenshots/06_match_gauge.png) | ![Dark Mode](screenshots/08_career_dark_mode.png) |

---

## Key Native Mobile Features

- **Protected Student Login & Private Data Vault:** Sign in via **Continue with Google** (native Google Account Chooser sheet) or **Email & Password** (`Sign In` / `Create Account` hashed with salted `PBKDF2WithHmacSHA256`). Every student's transcripts, Digital Twin, sprint progress, and resumes stay strictly isolated in their own per-account vault and lock immediately on Sign Out.
- **Animated 3-Slide Onboarding Showcase:** Custom Jetpack Compose Canvas illustrations (orbiting skill graph, Islamabad/Lahore/Rawalpindi radar pulse, rising career trajectory) with 1-tap Demo Quick-Start.
- **Native PDF Transcript Ingestion:** Uses Android `OpenDocument` picker + pure-Kotlin `FlateDecode` (`java.util.zip.Inflater`) PDF text extractor to parse transcripts/CVs directly on-device.
- **Pakistani Tech Market Radar:** Filterable local roles across **Islamabad, Lahore & Rawalpindi** with transparent PKR salary bands, custom JD matching, and spring-animated Compose Canvas radial Match Score Gauge.
- **Gamified 7-Day Micro-Sprint:** Haptic-feedback milestone checkboxes that live-update your `DigitalTwin` competencies, boost your Match Score in real time, and provide a 1-tap copy GitHub Capstone prompt.
- **Career Launch Studio:**
  - **ATS CV Tailor:** Google X-Y-Z formatted resume with Styled Paper Preview, Raw Markdown view, Clipboard Copy, Native Android Share Sheet, and Save `.md` via Storage Access Framework.
  - **Timed AI Mock Interview Coach:** 3 Behavioral (STAR Method) + 3 Technical Deep-Dive questions with a built-in **90-second STAR countdown timer**, expandable coaching guides, and practiced progress tracking.
- **OpenAI-Compatible Live AI + Offline Heuristic Fallback:** Supports OpenAI, Groq Cloud, Google Gemini, or Custom Endpoints in the Settings Bottom Sheet, with zero-crash local heuristic intelligence when offline or without an API key.

---

## Build & Test Locally

```bash
# Run JVM Unit Tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
```

---

## Related Repositories

- **Web & PWA Version (HTML5 / CSS3 / JS):** [https://github.com/sigmahji/TwinCareer](https://github.com/sigmahji/TwinCareer)
- **Original Python Version (`studentreplica`):** [https://github.com/sigmahji/studentreplica](https://github.com/sigmahji/studentreplica)
