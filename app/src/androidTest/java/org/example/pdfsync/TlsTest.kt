// SPDX-License-Identifier: GPL-3.0-or-later
package org.example.pdfsync

import android.util.Base64
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import javax.net.ssl.SSLException

/** Runs against ci/ftps_server.py on the emulator host. */
@RunWith(AndroidJUnit4::class)
class TlsTest {
    private val server = Server("10.0.2.2", 2121, "test", "test", "doc.pdf")
    private val target = File(InstrumentationRegistry.getInstrumentation().targetContext.cacheDir, "t.pdf")
    private val cert = Base64.decode(InstrumentationRegistry.getArguments().getString("cert")!!, Base64.DEFAULT)

    @Test fun downloadsWithTrustedCertificate() {
        Ftps.sync(server, Certs(cert), target, null)
        assertTrue(Ftps.isPdf(target))
    }

    @Test fun rejectsUntrustedCertificate() {
        target.delete()
        assertThrows(SSLException::class.java) { Ftps.sync(server, Certs(), target, null) }
        assertFalse(target.exists())
    }
}
