// SPDX-License-Identifier: GPL-3.0-or-later
package org.example.pdfsync

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class Store(context: Context) {
    val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
    val pdf = File(context.filesDir, "pdf/document.pdf")
    val serverCert = File(context.filesDir, "server.crt")
    val clientP12 = File(context.filesDir, "client.p12")

    fun get(k: String, d: String = "") = prefs.getString(k, d) ?: d
    fun put(k: String, v: String) = prefs.edit().putString(k, v).apply()

    fun server() = Server(get("host"), get("port", "21").toIntOrNull() ?: 21, get("user"),
        secret("password"), get("path"), prefs.getBoolean("implicit", false))

    fun certs() = Certs(serverCert.takeIf { it.exists() }?.readBytes(),
        clientP12.takeIf { it.exists() }?.readBytes(), secret("p12Password"))

    // Passwords are AES-GCM encrypted with a non-exportable Android Keystore key.
    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey("pdfsync", null) as? SecretKey)?.let { return it }
        val spec = KeyGenParameterSpec.Builder("pdfsync",
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build()
        return KeyGenerator.getInstance("AES", "AndroidKeyStore").apply { init(spec) }.generateKey()
    }

    fun putSecret(k: String, v: String) {
        val c = Cipher.getInstance("AES/GCM/NoPadding").apply { init(Cipher.ENCRYPT_MODE, key()) }
        put(k, Base64.encodeToString(c.iv + c.doFinal(v.toByteArray()), Base64.NO_WRAP))
    }

    fun secret(k: String): String {
        val raw = Base64.decode(get(k).ifEmpty { return "" }, Base64.NO_WRAP)
        val c = Cipher.getInstance("AES/GCM/NoPadding")
        c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, raw, 0, 12))
        return String(c.doFinal(raw, 12, raw.size - 12))
    }
}
