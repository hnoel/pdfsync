// SPDX-License-Identifier: GPL-3.0-or-later
package org.example.pdfsync

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class FtpsTest {
    private fun file(text: String) = File.createTempFile("pdfsync-", ".pdf").apply { writeText(text); deleteOnExit() }

    @Test fun acceptsPdf() = assertTrue(Ftps.isPdf(file("%PDF-1.7")))
    @Test fun rejectsOtherContent() = assertFalse(Ftps.isPdf(file("<html></html>")))
    @Test fun rejectsEmpty() = assertFalse(Ftps.isPdf(file("")))
    @Test fun systemTrustContext() = assertEquals("TLS", Ftps.sslContext(Certs()).protocol)
    @Test(expected = Exception::class) fun badCertificateFails() {
        Ftps.sslContext(Certs(serverCert = "junk".toByteArray()))
    }
}
