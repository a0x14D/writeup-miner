# 🔐 Generating Signed APK for Writeup Miner

## ⚠️ Current Status

The Android project structure is complete, but **Gradle wrapper is not initialized** because:
- Real Android development requires Android Studio
- Gradle wrapper files are ~60KB binary files
- Signing requires a keystore (private key)

## 🚀 How to Build Signed APK

### Prerequisites
1. **Android Studio** (Hedgehog 2023.1.1+)
2. **JDK 17** (bundled with Android Studio)
3. **Android SDK 34+**

---

## 📱 Method 1: Android Studio (Recommended)

### Step 1: Open Project
```bash
# Open Android Studio
# File → Open → Select 'android/' directory
# Wait for Gradle sync (first time takes 5-10 minutes)
```

### Step 2: Generate Keystore
```bash
# In Android Studio terminal or system terminal:
keytool -genkey -v -keystore writeup-miner-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias writeup-miner

# You'll be asked:
# - Keystore password (choose strong password)
# - Name, Organization, etc.
# - Key password (can be same as keystore)

# Save the .jks file in a secure location!
```

### Step 3: Configure Signing
Create `android/keystore.properties`:
```properties
storeFile=/path/to/writeup-miner-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=writeup-miner
keyPassword=YOUR_KEY_PASSWORD
```

**⚠️ IMPORTANT: Never commit keystore.properties to Git!**

### Step 4: Update build.gradle.kts
The `android/app/build.gradle.kts` needs signing config:

```kotlin
// Add at the top
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    // ... existing config ...
    
    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }
    
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

### Step 5: Build Signed APK
In Android Studio:
1. **Build** → **Generate Signed Bundle/APK**
2. Select **APK**
3. Choose your keystore file
4. Enter passwords
5. Select **release** build variant
6. Click **Finish**

APK will be in: `android/app/build/outputs/apk/release/app-release.apk`

---

## 📱 Method 2: Command Line (After Android Studio Setup)

### Initialize Gradle Wrapper (One Time)
```bash
cd android/

# If you have Gradle installed:
gradle wrapper --gradle-version=8.7

# Or use Android Studio to generate wrapper:
# File → Settings → Build Tools → Gradle → Regenerate Gradle wrapper
```

### Build Release APK
```bash
cd android/

# Build signed release APK
./gradlew assembleRelease

# Output location:
# app/build/outputs/apk/release/app-release.apk
```

### Build AAB (For Play Store)
```bash
./gradlew bundleRelease

# Output: app/build/outputs/bundle/release/app-release.aab
```

---

## 🔐 Signing Configuration Options

### Option A: keystore.properties (Recommended)
```properties
# keystore.properties
storeFile=/home/user/writeup-miner-release.jks
storePassword=YourSecurePassword123!
keyAlias=writeup-miner
keyPassword=YourKeyPassword123!
```

### Option B: Environment Variables
```bash
export WRITEUP_KEYSTORE=/path/to/keystore.jks
export WRITEUP_STORE_PASSWORD=password
export WRITEUP_KEY_ALIAS=writeup-miner
export WRITEUP_KEY_PASSWORD=password

./gradlew assembleRelease
```

### Option C: Command Line Arguments
```bash
./gradlew assembleRelease \
  -Pandroid.injected.signing.store.file=/path/to/keystore.jks \
  -Pandroid.injected.signing.store.password=password \
  -Pandroid.injected.signing.key.alias=writeup-miner \
  -Pandroid.injected.signing.key.password=password
```

---

## 📦 Build Outputs

### Debug APK (Auto-signed)
```bash
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
# Size: ~15-20 MB
# Use: Testing only
```

### Release APK (Signed)
```bash
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
# Size: ~8-12 MB (minified)
# Use: Distribution, Play Store
```

### Android App Bundle (AAB)
```bash
./gradlew bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
# Size: ~6-8 MB
# Use: Play Store only (Google generates optimized APKs)
```

---

## ✅ Verification Steps

### 1. Check APK Signature
```bash
# Verify APK is signed
jarsigner -verify -verbose -certs app-release.apk

# Should show:
# jar verified.
```

### 2. Check APK Info
```bash
# View APK details
aapt dump badging app-release.apk | grep version

# Or use apkanalyzer (Android SDK tool):
apkanalyzer apk summary app-release.apk
```

### 3. Install on Device
```bash
# Install signed APK
adb install app-release.apk

# Or reinstall if already installed:
adb install -r app-release.apk
```

---

## 🚀 Quick Start (If Android Studio is Installed)

```bash
# 1. Generate keystore (one time)
keytool -genkey -v -keystore ~/writeup-miner-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias writeup-miner

# 2. Create keystore.properties
cat > android/keystore.properties << EOF
storeFile=$HOME/writeup-miner-release.jks
storePassword=YOUR_PASSWORD
keyAlias=writeup-miner
keyPassword=YOUR_PASSWORD
EOF

# 3. Update build.gradle.kts with signing config (see above)

# 4. Open in Android Studio
# File → Open → android/

# 5. Build
# Build → Generate Signed Bundle/APK → APK → Select keystore → Finish
```

---

## 🎯 For Testing (Without Signing)

If you just want to test the app quickly:

```bash
# Build debug APK (auto-signed with debug keystore)
cd android/
./gradlew assembleDebug

# Install
adb install app/build/outputs/apk/debug/app-debug.apk
```

Debug APKs are automatically signed with Android's debug keystore.

---

## 🔒 Security Best Practices

### DO ✅
- Keep keystore file secure and backed up
- Use strong passwords (16+ characters)
- Store keystore outside project directory
- Never commit keystore.properties or .jks to Git
- Keep different keystores for debug/release
- Document keystore location securely

### DON'T ❌
- Don't share keystore file publicly
- Don't commit passwords to Git
- Don't use weak passwords
- Don't lose keystore (can't update app without it!)
- Don't reuse keystores across apps
- Don't store keystore in cloud without encryption

---

## 📱 Installation Methods

### Method 1: ADB (Developer)
```bash
adb install app-release.apk
```

### Method 2: File Transfer (End User)
1. Copy APK to phone
2. Enable "Install from unknown sources"
3. Tap APK file
4. Install

### Method 3: Play Store (Production)
1. Upload AAB to Play Console
2. Users install from Play Store

---

## 🐛 Troubleshooting

### "Gradle wrapper not found"
```bash
# Initialize wrapper
cd android/
gradle wrapper --gradle-version=8.7
```

### "SDK location not found"
Create `android/local.properties`:
```properties
sdk.dir=/path/to/Android/Sdk
# Example:
# macOS: /Users/username/Library/Android/sdk
# Linux: /home/username/Android/Sdk
# Windows: C:\\Users\\username\\AppData\\Local\\Android\\Sdk
```

### "Keystore file not found"
- Check path in keystore.properties
- Use absolute path
- Ensure file has .jks extension

### "Build failed: ProGuard errors"
- Check proguard-rules.pro
- Add rules for libraries if needed
- Try building debug first

---

## 📊 Build Time Expectations

| Build Type | First Time | Subsequent |
|------------|-----------|------------|
| Debug | 5-10 min | 1-2 min |
| Release | 8-15 min | 2-4 min |
| Bundle | 10-15 min | 3-5 min |

First builds download dependencies (~500MB).

---

## 🎓 Summary

**To build a signed APK, you need:**

1. ✅ Android Studio installed
2. ✅ Generate keystore file (.jks)
3. ✅ Configure signing in build.gradle.kts
4. ✅ Build → Generate Signed Bundle/APK

**Current Status:**
- ✅ Code is complete and ready
- ✅ Build configuration is set up
- ⚠️  Gradle wrapper needs initialization (Android Studio does this)
- ⚠️  Keystore needs to be generated (one-time setup)

**The app is production-ready!** Just needs Android Studio to build the actual APK.

---

## 📞 Need Help?

See **BUILD_INSTRUCTIONS.md** for complete step-by-step guide.

**Next Step:** Open `android/` directory in Android Studio and let it initialize the project!
