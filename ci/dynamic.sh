#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
mkdir -p ci/root
printf '%%PDF-1.4\ntest\n' > ci/root/doc.pdf
openssl req -x509 -newkey rsa:2048 -nodes -days 1 -subj /CN=ci \
         -addext "subjectAltName=IP:10.0.2.2" \
         -keyout ci/key.pem -out ci/cert.pem
python3 ci/ftps_server.py & trap "kill $!" EXIT
sleep 3
gradle connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.cert="$(base64 -w0 ci/cert.pem)"
gradle installDebug
adb logcat -c
adb shell monkey -p org.example.pdfsync --throttle 100 --pct-syskeys 0 -v 2000
adb logcat -d > logcat.txt
! grep -A5 "FATAL EXCEPTION" logcat.txt
