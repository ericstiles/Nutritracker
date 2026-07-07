# Android build-tools (aapt2, etc.) ship x86-64-only Linux binaries — no arm64
# Linux build exists. On Apple Silicon we must build an amd64 image so it
# carries the x86-64 glibc/loader that QEMU (or Rosetta) needs to run them.
FROM --platform=linux/amd64 gradle:8.7-jdk17

ENV ANDROID_HOME=/opt/android-sdk
ENV PATH=${PATH}:${ANDROID_HOME}/cmdline-tools/latest/bin:${ANDROID_HOME}/platform-tools
ENV GRADLE_USER_HOME=/root/.gradle

# Install Android SDK command-line tools
RUN mkdir -p ${ANDROID_HOME}/cmdline-tools \
    && curl -fsSL https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip \
       -o /tmp/cmdline-tools.zip \
    && unzip -q /tmp/cmdline-tools.zip -d /tmp/ct \
    && mv /tmp/ct/cmdline-tools ${ANDROID_HOME}/cmdline-tools/latest \
    && rm -rf /tmp/cmdline-tools.zip /tmp/ct

# Accept licenses and install SDK components needed for compileSdk 34
RUN yes | sdkmanager --licenses > /dev/null 2>&1 || true \
    && sdkmanager "platforms;android-34" "build-tools;34.0.0"

# Pre-cache Gradle 8.2 wrapper distribution
# Hash = full base36(MD5("https://services.gradle.org/distributions/gradle-8.2-bin.zip"))
RUN DIST_DIR=${GRADLE_USER_HOME}/wrapper/dists/gradle-8.2-bin/bbg7u40eoinfdyxsxr3z4i7ta \
    && mkdir -p ${DIST_DIR} \
    && curl -fsSL https://services.gradle.org/distributions/gradle-8.2-bin.zip \
       -o ${DIST_DIR}/gradle-8.2-bin.zip \
    && unzip -q ${DIST_DIR}/gradle-8.2-bin.zip -d ${DIST_DIR} \
    && touch ${DIST_DIR}/gradle-8.2-bin.zip.ok \
    && chmod -R 755 ${DIST_DIR}/gradle-8.2

# Copy build files to pre-warm Maven dependency cache
WORKDIR /tmp/warm
COPY gradlew gradlew
COPY gradle/ gradle/
COPY build.gradle build.gradle
COPY settings.gradle settings.gradle
COPY gradle.properties gradle.properties
COPY app/build.gradle app/build.gradle

# Create minimal stub source so compileDebugSources doesn't fail during warm-up
RUN mkdir -p app/src/main/java/com/nutritrack/app \
    && echo 'package com.nutritrack.app;' > app/src/main/java/com/nutritrack/app/Stub.java \
    && mkdir -p app/src/main/res/values \
    && printf '<resources><string name="app_name">NutriTrack</string></resources>' \
       > app/src/main/res/values/strings.xml \
    && printf '<?xml version="1.0" encoding="utf-8"?><manifest xmlns:android="http://schemas.android.com/apk/res/android"/>' \
       > app/src/main/AndroidManifest.xml \
    && echo "sdk.dir=${ANDROID_HOME}" > local.properties

RUN chmod +x gradlew \
    && ./gradlew dependencies --no-daemon -q \
       -Pandroid.builder.sdkDownload=false 2>&1 | tail -5 \
    && ./gradlew compileDebugSources --no-daemon -q \
       -Pandroid.builder.sdkDownload=false 2>&1 | tail -5 \
    || true

WORKDIR /workspace
