<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# PDF Sync
Downloads one PDF over FTPS on a schedule and keeps it for offline use.

- Plain FTP and SFTP are not supported.
- Server certificate: import the PEM/DER CA or self-signed certificate. Its SAN must match the host.
- Client certificate: import a PKCS#12 (.p12) file and enter its password, then Save.
- Interval: 15 minutes minimum; Android may delay runs to save battery.
- Servers that require TLS session reuse (e.g. vsftpd `require_ssl_reuse=YES`) may reject the data connection.

Build: `gradle assembleDebug` (JDK 17, Gradle 8.11.1, Android SDK 35).

License: GPL-3.0-or-later.
