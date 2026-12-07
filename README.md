# Al-Quran — Offline Digital Mushaf (Android Studio Project)

A 100% offline Android Quran application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Room Database**, **DataStore Preferences**, and **Coroutines/Flow**, designed around a traditional printed Madani Mushaf reading experience.

- **App Name:** Al-Quran
- **Application ID:** `flow.alquran.com`
- **Namespace:** `com.example`
- **Min SDK:** 24 | **Target / Compile SDK:** 36 | **Java:** 11
- **Network Requirement:** None (100% offline; no `INTERNET` permission in `AndroidManifest.xml`)

---

## Included Offline Quran Datasets & Attribution

All Quranic content is pre-packaged in `app/src/main/assets/quran_content.db` (Room pre-populated SQLite database):

- **Arabic Uthmani Text & Madani Mushaf Layout:** All **114 Surahs**, **6,236 Ayahs**, **604 Madani Mushaf pages**, **30 Juz**, **60 Hizb (240 quarters)**, and **15 Sajda markers** (Tanzil / King Fahd Glorious Quran Printing Complex Madani Mushaf Uthmani script).
- **Bengali Translations (6,236 / 6,236 Ayahs each):**
  - *Muhiuddin Khan* (`bn.bengali`)
  - *Dr. Zohurul Hoque* (`bn.hoque`)
- **Bengali Tafsirs (6,236 / 6,236 Ayahs each):**
  - *Tafsir Al-Mukhtasar (Bengali)* (`bengali-mokhtasar`)
  - *Tafsir Ahsanul Bayaan (Bengali)* (`bn-tafsir-ahsanul-bayaan`)
- **Bundled Typography (`app/src/main/res/font/`):** Amiri Quran, Scheherazade New, Amiri, Noto Serif Bengali, Hind Siliguri, Cormorant Garamond, and Plus Jakarta Sans.

---

## Opening & Building in Android Studio

1. Extract `Al-Quran-Android-Studio-Project.zip` to a local folder.
2. Open **Android Studio** (Meerkat / Narwhal or newer with JDK 17+ for Gradle and Android SDK 36 installed).
3. Select **File → Open** and choose the extracted project root folder containing `settings.gradle.kts`.
4. Let Gradle sync automatically using the bundled Gradle wrapper (`gradle/wrapper/`).
5. **Debug Build Note:** `app/build.gradle.kts` uses `debug.keystore` for debug builds. If `debug.keystore` is not present yet, decode the included base64 debug keystore once from the project root:
   - **macOS / Linux:** `base64 -d debug.keystore.base64 > debug.keystore`
   - **Windows (PowerShell):** `[IO.File]::WriteAllBytes("debug.keystore", [Convert]::FromBase64String((Get-Content debug.keystore.base64 -Raw)))`
6. Run the app on an emulator or Android device using Android Studio's **Run** button, or build manually via Gradle when you are ready.

---

## Release Signing Keystore & Credentials

A dedicated Android release signing keystore is included in the `signing/` directory:

- **Keystore file:** `signing/al-quran-release.jks` (RSA 2048-bit, PKCS12 format, 10,000-day validity)
- **Key Alias:** `upload`
- **Credentials file (excluded from Git):** `signing/keystore.properties`
- **Template file (safe for Git):** `keystore.properties.example`

> **Security Rule:** Passwords are never hardcoded in Kotlin or Gradle files. `signing/keystore.properties` and `*.jks` are listed in `.gitignore` so you never accidentally push private signing credentials to version control.

### Option A — Build a Signed Release via Environment Variables (Matches `app/build.gradle.kts`)

`app/build.gradle.kts` is pre-configured to read `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` with `keyAlias = "upload"`. Load the values from `signing/keystore.properties` into your shell environment before running your release task:

**macOS / Linux:**
```bash
set -a
source <(sed -E 's/^storeFile=/KEYSTORE_PATH=/; s/^storePassword=/STORE_PASSWORD=/; s/^keyPassword=/KEY_PASSWORD=/' signing/keystore.properties)
set +a
./gradlew :app:bundleRelease   # or :app:assembleRelease
```

**Windows (PowerShell):**
```powershell
$props = ConvertFrom-StringData (Get-Content signing/keystore.properties -Raw)
$env:KEYSTORE_PATH = $props.storeFile
$env:STORE_PASSWORD = $props.storePassword
$env:KEY_PASSWORD = $props.keyPassword
.\gradlew.bat :app:bundleRelease
```

### Option B — Sign Manually in Android Studio GUI

1. In Android Studio, open **Build → Generate Signed App Bundle / APK...**
2. Choose **Android App Bundle** or **APK** and click **Next**.
3. Click **Choose existing...** and select `signing/al-quran-release.jks`.
4. Enter the `storePassword`, `keyAlias` (`upload`), and `keyPassword` from `signing/keystore.properties`.
5. Select the `release` build variant and complete the wizard.

---

## How to Preserve & Reuse Your Signing Keystore (CRITICAL)

- **Back up `signing/al-quran-release.jks` and `signing/keystore.properties` immediately** to at least two secure offline locations (e.g., an encrypted password manager and an encrypted external drive).
- **Never regenerate this keystore** after publishing your first release. Android and Google Play require every future app update to be signed with the exact same signing key (or Google Play App Signing upload key).
- **Never commit `.jks` files or `signing/keystore.properties`** to public or private Git repositories.
- To verify your keystore fingerprints (SHA-1 / SHA-256) at any time:
  ```bash
  keytool -list -v -keystore signing/al-quran-release.jks -alias upload
  ```

---

## Offline Audio Recitation Import

To keep the app 100% offline and compact, audio files are not bundled or streamed. Inside the app, go to **Settings → Offline Audio Library → Import Audio Folder** (using Android's zero-permission Storage Access Framework) and choose any folder on your device containing Quran `.mp3`, `.m4a`, or `.ogg` files named with standard patterns such as:
- Ayah-by-Ayah: `001001.mp3`, `002255.mp3`, or `2_255.m4a`
- Full Surah: `001.mp3`, `036.mp3`, or `114.ogg`

---

## Running Automated Verification Tests

Run the local JVM & Robolectric validation suite (validates Room schema, all 114 Surahs, 6,236 Ayahs, 604 pages, Bismillah rules, Bengali translations & Tafsirs, offline search, bookmarks/notes, backup JSON round-trip, and audio filename parsing):

```bash
./gradlew :app:testDebugUnitTest
```
