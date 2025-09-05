package ch.sbb.elasticsearch.openshift

import java.awt.Color
import javax.swing.BoxLayout
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.SwingUtilities
import javax.swing.border.EmptyBorder
import kotlin.concurrent.thread

class OcLoginExecutor : JPanel() {

    private val statusLabel = JLabel("").apply {
        isOpaque = true
        background = Color(0xE6, 0xF9, 0xE8)          // light green
        foreground = Color(0x1B, 0x5E, 0x20)          // dark green text
        border = EmptyBorder(4, 8, 4, 8)
        isVisible = false
    }

    private val executor = OcCommandExecutor()

    init {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        add(statusLabel)
        // add other input fields/buttons here
    }

    fun performLogin(token: String, server: String): Boolean {
        statusLabel.isVisible = false
        var loginSuccess = false
        val lock = Object()
        thread {
            runCatching {
                executor.login(token, server)
            }.onSuccess { output ->
                SwingUtilities.invokeLater {
                    statusLabel.text = "Login successful. Output: ${output.lineSequence().firstOrNull() ?: "OK"}"
                    statusLabel.background = Color(0xE6, 0xF9, 0xE8)
                    statusLabel.foreground = Color(0x1B, 0x5E, 0x20)
                    statusLabel.isVisible = true
                }
                synchronized(lock) {
                    loginSuccess = true
                    lock.notify()
                }
            }.onFailure { ex ->
                SwingUtilities.invokeLater {
                    statusLabel.text = "Login failed: ${ex.message}"
                    statusLabel.background = Color(0xFF, 0xEB, 0xEE)
                    statusLabel.foreground = Color(0xB7, 0x1C, 0x1C)
                    statusLabel.isVisible = true
                }
                synchronized(lock) {
                    loginSuccess = false
                    lock.notify()
                }
            }
        }
        synchronized(lock) {
            lock.wait()
        }
        return loginSuccess
    }
}