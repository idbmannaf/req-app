# CRMS WebView Android Application Build & Production Deployment Instructions

This guide provides the necessary steps to build the application from source and distribute the APK or App Bundle (AAB) in a production environment.

---

## 1. How the APK is Built

The application is built using the standard Android Gradle build system. Here is a breakdown of the requirements and commands:

### A. Environment Prerequisites
To build the application, the build shell must access:
1. **Java JDK 17+** (installed at `C:\Program Files\Java\jdk-20`)
2. **Android SDK** (installed at `D:\android-sdk`)
3. **Gradle 8.4** (wrapped via `./gradlew`)

#### Verify what is already installed
Run these checks in PowerShell:

```powershell
java -version
Test-Path "C:\Program Files\Java\jdk-20"
Test-Path "D:\android-sdk"
Test-Path ".\gradlew.bat"
```

On the machine used for this project, all three are already present (JDK 20, Android SDK at `D:\android-sdk`, and the Gradle wrapper). `JAVA_HOME` and `ANDROID_HOME` may still need to be set for each build session (see below).

#### How to install if missing

**1. Java JDK 17+**
1. Download JDK 17 or 20 from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [Adoptium Temurin](https://adoptium.net/).
2. Run the installer (default path is fine, e.g. `C:\Program Files\Java\jdk-20`).
3. Confirm with `java -version`.
4. Set for builds:
   ```powershell
   $env:JAVA_HOME="C:\Program Files\Java\jdk-20"
   ```

**2. Android SDK**
*CLI method (matches this project's `D:\android-sdk` layout):*
1. Download **Command line tools only** from [Android Studio downloads](https://developer.android.com/studio#command-tools).
2. Unzip into:
   ```
   D:\android-sdk\cmdline-tools\latest\
   ```
3. Install required packages:
   ```powershell
   $env:ANDROID_HOME="D:\android-sdk"
   & "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "platform-tools" "platforms;android-34" "build-tools;34.0.0"
   ```
4. Accept licenses:
   ```powershell
   & "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" --licenses
   ```

*Or install [Android Studio](https://developer.android.com/studio) and use its SDK Manager* (SDK often lands under `%LOCALAPPDATA%\Android\Sdk`). If you use that path, set `ANDROID_HOME` to it instead of `D:\android-sdk`.

**3. Gradle 8.4**
Do **not** install Gradle separately for this project. The wrapper (`gradlew` / `gradlew.bat`) downloads Gradle 8.4 automatically from:
`https://services.gradle.org/distributions/gradle-8.4-bin.zip`

Just run builds with `.\gradlew.bat` from the project root.

#### Environment variables (required before compiling)

*   **Windows PowerShell:**
    ```powershell
    $env:ANDROID_HOME="D:\android-sdk"
    $env:JAVA_HOME="C:\Program Files\Java\jdk-20"
    ```
*   **Windows CMD:**
    ```cmd
    set ANDROID_HOME=D:\android-sdk
    set JAVA_HOME=C:\Program Files\Java\jdk-20
    ```

### B. Compile Commands
Run these commands in the root folder of the project (`d:\Experimental\civilRequApp`):

*   **Generate Debug APK:**
    ```cmd
    ./gradlew assembleDebug
    ```
    *Build Output:* `app/build/outputs/apk/debug/app-debug.apk`

*   **Generate Release APK:**
    ```cmd
    ./gradlew assembleRelease
    ```
    *Build Output:* `app/build/outputs/apk/release/app-release-unsigned.apk` (or signed if configured)

*   **Generate Android App Bundle (AAB):**
    ```cmd
    ./gradlew bundleRelease
    ```
    *Build Output:* `app/build/outputs/bundle/release/app-release.aab`

---

## 2. Deploying the Application to Production

To distribute the application to production users, you must sign it with a private release key. Google Play and Android devices reject unsigned packages.

### Step 1: Generate a Private Signing Key (Keystore)
If you don't already have a release keystore, generate one using Java's `keytool` command:

```cmd
keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key-alias
```
*Note: Keep this keystore file (`my-release-key.jks`) safe. If lost, you will not be able to push updates to existing installations of your application.*

### Step 2: Configure Automatic Signing in Gradle
Place `my-release-key.jks` in the `app` directory of your project, then edit `app/build.gradle.kts` to configure signing:

```kotlin
android {
    ...
    signingConfigs {
        create("release") {
            storeFile = file("my-release-key.jks")
            storePassword = "YOUR_KEYSTORE_PASSWORD"
            keyAlias = "my-key-alias"
            keyPassword = "YOUR_KEY_PASSWORD"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true // Reduces APK size by shrinking code
            isShrinkResources = true // Removes unused layout and raw resources
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

### Step 3: Compile and Sign the Production Builds
With the signing configuration set up, run the release build commands:

*   **For Direct/Website Download (Signed APK):**
    ```cmd
    ./gradlew assembleRelease
    ```
    Distribution file: `app/build/outputs/apk/release/app-release.apk`
    You can host this file directly on your website or distribute it to users for manual installation.

*   **For Google Play Store Upload (AAB):**
    ```cmd
    ./gradlew bundleRelease
    ```
    Distribution file: `app/build/outputs/bundle/release/app-release.aab`
    Upload this file directly to the Google Play Console under your release.

---

## 3. Production Distribution Channels

You have two primary options for getting the app to your users:

### Option A: Hosting the APK on Your Website (Self-Distribution)
1. Upload `app-release.apk` to your server.
2. Add a download link on your website (e.g. `https://civil.sarbsbd.com/download`).
3. **User Action:** Users will download the file, but because it is from an external source, Android will prompt them to enable **"Install from Unknown Sources"** in their device settings. Once enabled, the app installs normally.

### Option B: Publishing to Google Play Store (Recommended)
1. Register for a Google Play Developer Account ($25 one-time fee).
2. Create a new app project in the **Google Play Console**.
3. Fill out the store listing information (descriptions, screenshots, icons).
4. Upload `app-release.aab` under the **Production** release track.
5. Submit the app for Google's review. Once approved, users can install updates directly from the Play Store without security warnings.
