// SPDX-License-Identifier: GPL-3.0-or-later
package org.example.pdfsync

import org.apache.commons.net.ftp.FTP
import org.apache.commons.net.ftp.FTPReply
import org.apache.commons.net.ftp.FTPSClient
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException
import java.security.KeyStore
import java.security.cert.CertificateFactory
import javax.net.ssl.KeyManagerFactory
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory

data class Server(
    val host: String, val port: Int, val user: String, val password: String,
    val path: String, val implicit: Boolean = false,
)

/** serverCert: PEM/DER to trust. clientP12: PKCS#12 for client authentication. */
class Certs(val serverCert: ByteArray? = null, val clientP12: ByteArray? = null, val p12Password: String = "")

object Ftps {
    fun sslContext(certs: Certs): SSLContext {
        val trust = certs.serverCert?.let { bytes ->
            val ks = KeyStore.getInstance(KeyStore.getDefaultType()).apply { load(null) }
            CertificateFactory.getInstance("X.509").generateCertificates(ByteArrayInputStream(bytes))
                .forEachIndexed { i, c -> ks.setCertificateEntry("ca$i", c) }
            TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm())
                .apply { init(ks) }.trustManagers
        } // null = Android system trust store
        val keys = certs.clientP12?.let { bytes ->
            val pw = certs.p12Password.toCharArray()
            val ks = KeyStore.getInstance("PKCS12").apply { load(ByteArrayInputStream(bytes), pw) }
            KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm())
                .apply { init(ks, pw) }.keyManagers
        }
        return SSLContext.getInstance("TLS").apply { init(keys, trust, null) }
    }

    /** Returns the new stamp; downloads only if it differs from lastStamp or target is missing. */
    fun sync(server: Server, certs: Certs, target: File, lastStamp: String?): String {
        val ftp = FTPSClient(server.implicit, sslContext(certs))
        ftp.isEndpointCheckingEnabled = true // verify hostname
        ftp.connectTimeout = 20_000
        ftp.defaultTimeout = 30_000
        try {
            ftp.connect(server.host, server.port)
            check(FTPReply.isPositiveCompletion(ftp.replyCode), "Connection refused")
            check(ftp.login(server.user, server.password), "Login failed")
            ftp.execPBSZ(0)
            ftp.execPROT("P") // encrypt the data channel too
            check(ftp.replyCode == 200, "Server refused encrypted data channel")
            ftp.enterLocalPassiveMode()
            check(ftp.setFileType(FTP.BINARY_FILE_TYPE), "Binary mode refused")
            val size = ftp.getSize(server.path)
            val time = ftp.getModificationTime(server.path)
            val stamp = "${server.host}|${server.path}|$size|$time"
            // Without size and time, change cannot be detected: always download.
            if (size != null && time != null && stamp == lastStamp && target.exists()) return stamp
            target.parentFile?.mkdirs()
            val tmp = File(target.path + ".part")
            try {
                check(tmp.outputStream().use { ftp.retrieveFile(server.path, it) }, "Download failed")
                check(isPdf(tmp), "Not a PDF file")
                check(tmp.renameTo(target), "Could not save file")
            } finally {
                tmp.delete()
            }
            return stamp
        } finally {
            if (ftp.isConnected) runCatching { ftp.disconnect() }
        }
    }

    fun isPdf(f: File): Boolean = f.inputStream().use {
        val head = ByteArray(5)
        it.read(head) == 5 && String(head) == "%PDF-"
    }

    private fun check(ok: Boolean, message: String) { if (!ok) throw IOException(message) }
}
