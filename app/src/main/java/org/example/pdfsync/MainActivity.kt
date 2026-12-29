// SPDX-License-Identifier: GPL-3.0-or-later
package org.example.pdfsync

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.WindowManager
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.core.content.FileProvider
import java.io.File

class MainActivity : ComponentActivity() {
    private val store by lazy { Store(this) }
    private lateinit var layout: LinearLayout
    private lateinit var status: TextView

    private val pickCert = registerForActivityResult(OpenDocument()) { import(it, store.serverCert) }
    private val pickP12 = registerForActivityResult(OpenDocument()) { import(it, store.clientP12) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Keep server settings out of screenshots and the recent-apps preview.
        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 32, 32, 32) }
        val host = field("Host", store.get("host"))
        val port = field("Port (21 explicit, 990 implicit)", store.get("port", "21"), InputType.TYPE_CLASS_NUMBER)
        val user = field("User", store.get("user"))
        val secretType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        val password = field("Password (blank = keep)", "", secretType)
        val path = field("Remote PDF path", store.get("path"))
        val minutes = field("Check every N minutes (min 15)", store.get("minutes", "60"), InputType.TYPE_CLASS_NUMBER)
        val implicit = CheckBox(this).apply { text = "Implicit TLS"; isChecked = store.prefs.getBoolean("implicit", false) }
        layout.addView(implicit)
        button("Import server/CA certificate") { pickCert.launch(arrayOf("*/*")) }
        val p12Password = field("Client .p12 password (blank = keep)", "", secretType)
        button("Import client certificate (.p12)") { pickP12.launch(arrayOf("*/*")) }
        button("Remove certificates") {
            store.serverCert.delete(); store.clientP12.delete(); toast("Removed")
        }
        button("Save and schedule") {
            listOf("host" to host, "port" to port, "user" to user, "path" to path, "minutes" to minutes)
                .forEach { (k, v) -> store.put(k, v.text.toString().trim()) }
            if (password.text.isNotEmpty()) store.putSecret("password", password.text.toString())
            if (p12Password.text.isNotEmpty()) store.putSecret("p12Password", p12Password.text.toString())
            store.prefs.edit().putBoolean("implicit", implicit.isChecked).apply()
            SyncWorker.schedule(this, minutes.text.toString().toLongOrNull() ?: 60)
            SyncWorker.now(this)
            toast("Saved")
        }
        button("Open saved PDF") { open() }
        status = TextView(this)
        layout.addView(status)
        button("Refresh status") { showStatus() }
        val root = ScrollView(this).apply { fitsSystemWindows = true; addView(layout) }
        root.setFilterTouchesWhenObscured(true) // ignore taps made through overlays (tapjacking)
        setContentView(root)
    }

    override fun onResume() { super.onResume(); showStatus() }

    private fun showStatus() { status.text = store.get("status", "Never synced") }

    private fun field(label: String, value: String, type: Int = InputType.TYPE_CLASS_TEXT) =
        EditText(this).also { it.hint = label; it.inputType = type; it.setText(value); layout.addView(it) }

    private fun button(label: String, action: () -> Unit) {
        layout.addView(Button(this).apply { text = label; setOnClickListener { action() } })
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    private fun import(uri: Uri?, target: File) {
        if (uri == null) return
        runCatching { contentResolver.openInputStream(uri)!!.use { i -> target.outputStream().use { i.copyTo(it) } } }
            .onSuccess { toast("Imported") }.onFailure { toast("Import failed") }
    }

    private fun open() {
        if (!store.pdf.exists()) return toast("No file yet")
        val uri = FileProvider.getUriForFile(this, "$packageName.files", store.pdf)
        val view = Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/pdf")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        runCatching { startActivity(view) }.onFailure { toast("No PDF viewer installed") }
    }
}
