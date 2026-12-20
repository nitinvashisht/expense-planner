#!/usr/bin/env bash
set -euo pipefail

ANDROID_SDK_DIR="${ANDROID_HOME:-$HOME/android-sdk}"
CMDLINE_TOOLS_VERSION="11076708"
CMDLINE_URL="https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_VERSION}_latest.zip"

echo "[devcontainer] Checking Android SDK at ${ANDROID_SDK_DIR}..."
if [ ! -d "${ANDROID_SDK_DIR}/cmdline-tools/latest" ]; then
  mkdir -p "${ANDROID_SDK_DIR}/cmdline-tools"
  TMP_ZIP="$(mktemp)"
  curl -fsSL "${CMDLINE_URL}" -o "${TMP_ZIP}"
  unzip -q "${TMP_ZIP}" -d "${ANDROID_SDK_DIR}/cmdline-tools"
  mv "${ANDROID_SDK_DIR}/cmdline-tools/cmdline-tools" "${ANDROID_SDK_DIR}/cmdline-tools/latest"
  rm -f "${TMP_ZIP}"
fi

export PATH="${ANDROID_SDK_DIR}/cmdline-tools/latest/bin:${ANDROID_SDK_DIR}/platform-tools:${PATH}"
yes | sdkmanager --licenses > /dev/null || true
sdkmanager "platform-tools" "platforms;android-35" "build-tools;35.0.0"

cat <<EOF > local.properties
sdk.dir=${ANDROID_SDK_DIR}
EOF

echo "[devcontainer] Setup complete! Run:"
echo "  ./gradlew :shared:jvmTest :androidApp:assembleDebug"
