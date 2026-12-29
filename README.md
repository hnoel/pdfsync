<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# PDF Sync
Downloads one PDF over FTPS on a schedule and keeps it for offline use.

- Plain FTP and SFTP are not supported.
- Server certificate: import the PEM/DER CA or self-signed certificate. Its SAN must match the host.
- Client certificate: import a PKCS#12 (.p12) file and enter its password, then Save.
- Interval: 15 minutes minimum; Android may delay runs to save battery.
- Servers that require TLS session reuse (e.g. vsftpd `require_ssl_reuse=YES`) may reject the data connection.

Build: `gradle assembleDebug` (JDK 17, Gradle 9.9.4, Android SDK 37).

License: GPL-3.0-or-later.

## Releases
Add the repository secrets `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`, then push a tag such as `v1.0.0`.
In Obtainium, add this repository's GitHub URL.
