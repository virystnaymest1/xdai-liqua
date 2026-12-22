FROM eclipse-temurin:21-jdk-jammy

ENV DEBIAN_FRONTEND=noninteractive
ENV ANDROID_SDK_ROOT=/opt/android-sdk
ENV ANDROID_HOME=/opt/android-sdk
ENV GRADLE_HOME=/opt/gradle/gradle-9.7.0
ENV JAVA_TOOL_OPTIONS="-Djava.awt.headless=true"
ENV BUNDLETOOL_JAR=/opt/bundletool.jar
ENV PATH="${GRADLE_HOME}/bin:${ANDROID_SDK_ROOT}/cmdline-tools/latest/bin:${ANDROID_SDK_ROOT}/platform-tools:${PATH}"

RUN apt-get update && apt-get install -y --no-install-recommends \
    curl unzip ca-certificates git gnupg && \
    curl -fsSL https://deb.nodesource.com/setup_20.x | bash - && \
    apt-get install -y --no-install-recommends nodejs && \
    rm -rf /var/lib/apt/lists/*

# Install Gradle 9.7.0
RUN mkdir -p /opt/gradle && \
    curl -fsSL https://services.gradle.org/distributions/gradle-9.7.0-bin.zip -o /tmp/gradle.zip && \
    unzip -q /tmp/gradle.zip -d /opt/gradle && \
    rm -f /tmp/gradle.zip

# Install bundletool 1.18.1 (AAB -> universal APK conversion, runs on the JDK above)
RUN curl -fsSL https://github.com/google/bundletool/releases/download/1.18.1/bundletool-all-1.18.1.jar -o /opt/bundletool.jar && \
    java -jar /opt/bundletool.jar version

# Install Android Command-Line Tools & SDK 36.1 + 35
RUN mkdir -p ${ANDROID_SDK_ROOT}/cmdline-tools && \
    curl -fsSL https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip -o /tmp/cmdline.zip && \
    unzip -q /tmp/cmdline.zip -d ${ANDROID_SDK_ROOT}/cmdline-tools && \
    mv ${ANDROID_SDK_ROOT}/cmdline-tools/cmdline-tools ${ANDROID_SDK_ROOT}/cmdline-tools/latest && \
    rm -f /tmp/cmdline.zip && \
    yes | sdkmanager --licenses > /dev/null && \
    sdkmanager "platforms;android-36.1" "platforms;android-35" "build-tools;36.0.0" "platform-tools"

WORKDIR /app
COPY package.json ./
RUN npm install --production
COPY server.js ./

# Pre-generate shared fallback upload & debug keystores
RUN mkdir -p /app/keystores && \
    keytool -genkeypair -noprompt -keystore /app/keystores/debug.keystore \
      -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=Android Debug,O=Android,C=US" && \
    keytool -genkeypair -noprompt -keystore /app/keystores/upload.jks \
      -storepass android -alias upload -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=XDAIStudio,OU=Mobile,O=XDAIStudio,C=US"

EXPOSE 8080
CMD ["node", "server.js"]