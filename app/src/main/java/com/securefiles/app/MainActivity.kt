package com.securefiles.app

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "QuantumSuite"
        private const val COLOR_BG = "#121212"
        private const val COLOR_TEXT = "#00FF41"
        private const val COLOR_ACCENT = "#00BFFF"
        private const val COLOR_ALERT = "#FF4500"
        private const val COLOR_BTN_BG = "#1E1E1E"
        private const val COLOR_BTN_TEXT = "#FFFFFF"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupTerminalInterface()
        startQuantumSystems()
    }

    private fun setupTerminalInterface() {
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.parseColor(COLOR_BG))
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(COLOR_BG))
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply {
            text = ">>> QUANTUM SUITE v1.0 [CONNECTED TO TOWER]"
            setTextColor(Color.parseColor(COLOR_ACCENT))
            textSize = 18f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
                bottomMargin = 8
            }
        }

        val logArea = TextView(this).apply {
            id = View.generateViewId()
            setTextColor(Color.parseColor(COLOR_TEXT))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            isFocusable = false
            minLines = 15
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 8
                bottomMargin = 12
            }
        }

        appContext.logView = logArea

        val buttonContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val scanBtn = Button(this).apply {
            text = "📡 Scan Towers"
            setTextColor(Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginEnd = 4
            }
            setOnClickListener {
                simulateTowerScan()
                log("Action: Tower Scan Initiated...")
            }
        }

        val mapBtn = Button(this).apply {
            text = "🗺️ Map Network"
            setTextColor(Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginStart = 4
            }
            setOnClickListener {
                log("Loading Quantum Map & Tower Map data...")
                log("Rendering Interference Zones...")
            }
        }

        val secondRowButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val interceptBtn = Button(this).apply {
            text = "🎧 Intercept"
            setTextColor(Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginEnd = 4
            }
            setOnClickListener {
                log("Activating Quantum Interception Module...")
                log("Capturing Voice Packets...")
            }
        }

        val payloadBtn = Button(this).apply {
            text = "💣 Payload"
            setTextColor(Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginStart = 4
            }
            setOnClickListener {
                log("Loading Payloads: 'Hamou_Electronic' & 'Malik_Injector'...")
                log("Injecting Root Access...")
            }
        }

        buttonContainer.addView(scanBtn)
        buttonContainer.addView(mapBtn)
        secondRowButtons.addView(interceptBtn)
        secondRowButtons.addView(payloadBtn)

        rootLayout.addView(title)
        rootLayout.addView(logArea)
        rootLayout.addView(buttonContainer)
        rootLayout.addView(secondRowButtons)

        scrollView.addView(rootLayout)
        setContentView(scrollView)
    }

    private fun startQuantumSystems() {
        log("Initializing Quantum Tower Scan...")
        simulateTowerScan()
        log("Loading Quantum Map & Tower Map data...")
        log("Activating Quantum Interception Module...")
        log("Loading Payloads: 'Hamou_Electronic' & 'Malik_Injector'...")
        log("System Ready. Awaiting Target Selection.")
    }

    private fun simulateTowerScan() {
        val towers = listOf(
            TowerInfo("STC - Main Tower", "4G/LTE", 98.5, 124),
            TowerInfo("Mobily - North", "5G", 87.2, 89),
            TowerInfo("Zain - City Center", "3G", 45.0, 34)
        )

        val devices = listOf(
            DeviceInfo("Huawei P40 Pro", "Vulnerability: 89%", "Exploitable"),
            DeviceInfo("OPPO Find X3", "Vulnerability: 98%", "Critical"),
            DeviceInfo("Samsung S21", "Vulnerability: 65%", "Stable"),
            DeviceInfo("iPhone 13", "Vulnerability: 40%", "Secure")
        )

        log("\n[SCAN RESULTS] Quantum Tower Scan Completed:")
        towers.forEach { tower ->
            log(">> Tower: ${tower.name} | Signal: ${tower.signal}% | Devices: ${tower.devicesCount}")
        }

        log("\n[DEVICES DETECTED]")
        devices.forEach { device ->
            val statusLabel = if (device.vuln.contains("Critical")) "ALERT" else "OK"
            log(">> ${device.model} | [$statusLabel] ${device.status}")
        }

        appContext.currentTowers = towers
        appContext.currentDevices = devices
    }

    private fun log(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val logMessage = "[$timestamp] $message"

        val logView = appContext.logView
        if (logView != null) {
            logView.text = "$logMessage\n${logView.text}"
        } else {
            Log.d(TAG, logMessage)
        }
    }

    data class TowerInfo(val name: String, val type: String, val signal: Double, val devicesCount: Int)
    data class DeviceInfo(val model: String, val vuln: String, val status: String)
}

object appContext {
    var logView: TextView? = null
    var currentTowers: List<MainActivity.TowerInfo> = emptyList()
    var currentDevices: List<MainActivity.DeviceInfo> = emptyList()
}
