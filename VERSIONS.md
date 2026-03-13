# NutriTrack - Version Reference

## Build Tools

| Tool | Version | Notes |
|------|---------|-------|
| Gradle (wrapper) | 8.2 | Via `gradle-wrapper.properties` |
| Android Gradle Plugin | 8.2.0 | `com.android.tools.build:gradle` |
| JDK | 17.0.18 | OpenJDK via Homebrew (`openjdk@17`) |
| Android SDK Command-Line Tools | 20.0 | `sdkmanager --version` |

## Android SDK

| Component | Version | Notes |
|-----------|---------|-------|
| Compile SDK | 34 | Android 14 |
| Target SDK | 34 | Android 14 |
| Min SDK | 26 | Android 8.0 (Oreo) |
| Build Tools | 34.0.0 | |
| Platform Tools | 37.0.0 | Installed via sdkmanager |

## Java Compatibility

| Setting | Value |
|---------|-------|
| Source Compatibility | Java 8 (`VERSION_1_8`) |
| Target Compatibility | Java 8 (`VERSION_1_8`) |
| Build JDK | Java 17 (required by AGP 8.x) |

## Dependencies

### Google APIs

| Dependency | Version |
|------------|---------|
| play-services-auth | 21.0.0 |
| google-api-client-android | 2.4.0 |
| google-api-services-sheets | v4-rev20240319-2.0.0 |
| google-http-client-gson | 1.44.1 |

### AndroidX / UI

| Dependency | Version |
|------------|---------|
| appcompat | 1.6.1 |
| material | 1.11.0 |
| constraintlayout | 2.1.4 |
| recyclerview | 1.3.2 |

### Serialization

| Dependency | Version |
|------------|---------|
| gson | 2.10.1 |

### Testing

| Dependency | Version | Scope |
|------------|---------|-------|
| junit | 4.13.2 | Unit tests |
| mockito-core | 5.8.0 | Unit tests |
| androidx.test.ext:junit | 1.1.5 | Instrumented tests |
| espresso-core | 3.5.1 | Instrumented tests |
| mockito-android | 5.8.0 | Instrumented tests |

## Environment Variables

```bash
export JAVA_HOME="/opt/homebrew/Cellar/openjdk@17/17.0.18/libexec/openjdk.jdk/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/cmdline-tools/latest/bin:$PATH"
```
