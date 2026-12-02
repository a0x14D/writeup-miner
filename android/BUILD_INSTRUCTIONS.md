# 📱 Writeup Miner Android App - Build Instructions

## Prerequisites

### Required Software
- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: Java 17 (bundled with Android Studio)
- **Android SDK**: API 34+ (Android 14)
- **Gradle**: 8.7+ (wrapper included)

### System Requirements
- **OS**: Windows 10+, macOS 11+, or Linux
- **RAM**: 8GB minimum, 16GB recommended
- **Disk Space**: 10GB free space

---

## 🚀 Quick Start

### 1. Clone or Navigate to Project
```bash
cd android/
```

### 2. Open in Android Studio
- **File** → **Open** → Select `android/` directory
- Wait for Gradle sync to complete

### 3. Build APK
```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease
```

### 4. Install on Device
```bash
# Via ADB
adb install app/build/outputs/apk/release/app-release.apk

# Or use Android Studio: Run → Run 'app'
```

---

## 📦 Build Outputs

### Debug APK
```
app/build/outputs/apk/debug/app-debug.apk
```

### Release APK
```
app/build/outputs/apk/release/app-release.apk
```

### AAB (Play Store)
```bash
./gradlew bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

---

## 🔧 Build Variants

### Debug Build
```bash
./gradlew assembleDebug
```
- **Features**: Debug logging, no obfuscation
- **Signing**: Debug keystore
- **Use**: Development and testing

### Release Build
```bash
./gradlew assembleRelease
```
- **Features**: Minification, obfuscation (ProGuard)
- **Signing**: Debug keystore (change for production)
- **Use**: Production distribution

---

## 🔐 Signing Configuration

### For Production Release

Create `keystore.properties` in project root:
```properties
storeFile=/path/to/your/keystore.jks
storePassword=your_store_password
keyAlias=your_key_alias
keyPassword=your_key_password
```

Update `app/build.gradle.kts`:
```kotlin
android {
    signingConfigs {
        create("release") {
            val keystorePropertiesFile = rootProject.file("keystore.properties")
            val keystoreProperties = Properties()
            keystoreProperties.load(FileInputStream(keystorePropertiesFile))
            
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

---

## 🧪 Testing

### Run Unit Tests
```bash
./gradlew test
```

### Run Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

### Run All Tests
```bash
./gradlew testDebugUnitTest connectedAndroidTest
```

---

## 🐛 Troubleshooting

### Gradle Sync Failed
```bash
# Clear cache
./gradlew clean

# Update wrapper
./gradlew wrapper --gradle-version=8.7
```

### Build Errors
```bash
# Clean and rebuild
./gradlew clean build
```

### Dependency Issues
```bash
# Refresh dependencies
./gradlew --refresh-dependencies
```

### SDK Issues
```bash
# Check SDK location
echo $ANDROID_HOME

# Install missing SDK components via SDK Manager
```

---

## 📲 Installation Methods

### Method 1: Android Studio
1. Connect device via USB
2. Enable USB debugging on device
3. Click **Run** → **Run 'app'**
4. Select device from list

### Method 2: ADB Command Line
```bash
# Install APK
adb install -r app/build/outputs/apk/release/app-release.apk

# Uninstall first
adb uninstall com.writeup.miner
adb install app/build/outputs/apk/release/app-release.apk
```

### Method 3: Transfer APK
1. Copy APK to device (USB/Cloud)
2. Open file manager on device
3. Tap APK file
4. Allow "Install from unknown sources" if prompted
5. Install

---

## 🏗️ Build Configuration

### App Information
- **Package**: `com.writeup.miner`
- **Version Code**: 1
- **Version Name**: 1.0.0
- **Min SDK**: 34 (Android 14)
- **Target SDK**: 35 (Android 15)
- **Compile SDK**: 35

### Dependencies Versions
```kotlin
// Core
Android Gradle Plugin: 8.7.3
Kotlin: 1.9.22
Compose BOM: 2024.11.00
Material 3: 1.3.1

// Architecture
Room: 2.6.1
Hilt: 2.51.1
Navigation: 2.8.4

// Networking
Retrofit: 2.11.0
OkHttp: 4.12.0

// Others
Coil: 2.7.0
Coroutines: 1.8.1
```

---

## 🎯 Build Optimization

### Reduce APK Size
```kotlin
// In app/build.gradle.kts
android {
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
        }
    }
    
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a", "x86", "x86_64")
            isUniversalApk = true
        }
    }
}
```

### Enable R8 Full Mode
```properties
# In gradle.properties
android.enableR8.fullMode=true
```

### Use App Bundle
```bash
# Build AAB for Play Store (smaller downloads)
./gradlew bundleRelease
```

---

## 📊 Build Analysis

### Analyze APK Size
```bash
# Generate build analyzer report
./gradlew assembleRelease --scan
```

### Check Method Count
```bash
# View APK contents
unzip -l app/build/outputs/apk/release/app-release.apk
```

### Inspect Dependencies
```bash
# Dependency tree
./gradlew app:dependencies
```

---

## 🚀 Continuous Integration

### GitHub Actions
Create `.github/workflows/android.yml`:
```yaml
name: Android CI

on:
  push:
    branches: [ android-app ]
  pull_request:
    branches: [ android-app ]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v3
    - name: Set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    - name: Build with Gradle
      run: ./gradlew assembleRelease
    - name: Upload APK
      uses: actions/upload-artifact@v3
      with:
        name: app-release
        path: app/build/outputs/apk/release/app-release.apk
```

---

## 📝 Release Checklist

- [ ] Update version code and name
- [ ] Test on multiple devices
- [ ] Run all tests (unit + instrumentation)
- [ ] Enable ProGuard/R8
- [ ] Sign with production keystore
- [ ] Test release APK thoroughly
- [ ] Generate release notes
- [ ] Create Git tag
- [ ] Upload to Play Store / distribute

---

## 🔗 Useful Commands

```bash
# List connected devices
adb devices

# View logcat
adb logcat | grep "WriteupMiner"

# Clear app data
adb shell pm clear com.writeup.miner

# Take screenshot
adb shell screencap /sdcard/screen.png
adb pull /sdcard/screen.png

# Record screen
adb shell screenrecord /sdcard/demo.mp4

# Check app size
ls -lh app/build/outputs/apk/release/app-release.apk
```

---

## 📚 Additional Resources

- [Android Developer Guide](https://developer.android.com/)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Material 3 Guidelines](https://m3.material.io/)
- [Gradle User Guide](https://docs.gradle.org/)

---

**🎉 Build complete! Your Writeup Miner APK is ready for installation.**
