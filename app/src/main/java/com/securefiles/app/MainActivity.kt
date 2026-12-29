package com.securefiles.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.telephony.CellInfoGsm
import android.telephony.CellInfoLte
import android.telephony.TelephonyManager
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.BufferedReader
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val COLOR_BG = "#121212"
        private const val COLOR_TEXT = "#00FF41"
        private const val COLOR_ACCENT = "#00BFFF"
    }

    private lateinit var logView: TextView
    private lateinit var telephonyManager: TelephonyManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setupTerminalInterface()
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        requestPermissionsIfNeeded()
        startRealWorldScan()
    }

    private fun requestPermissionsIfNeeded() {
        val perms = arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_PHONE_STATE
        )
        ActivityCompat.requestPermissions(this, perms, 100)
    }

    private fun setupTerminalInterface() {
        val scrollView = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor(COLOR_BG))
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(COLOR_BG))
            setPadding(16, 16, 16, 16)
        }

        val title = TextView(this).apply {
            text = ">>> QUANTUM SUITE [REAL-TIME MODE]"
            setTextColor(Color.parseColor(COLOR_ACCENT))
            textSize = 18f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16; bottomMargin = 8 }
        }

        logView = TextView(this).apply {
            setTextColor(Color.parseColor(COLOR_TEXT))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            minLines = 15
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8; bottomMargin = 12 }
        }

        val buttonContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val scanBtn = Button(this).apply {
            text = "📡 Scan Towers"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f; marginEnd = 4
            }
            setOnClickListener { performRealTowerScan() }
        }

        val mapBtn = Button(this).apply {
            text = "🗺️ Map Network"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f; marginStart = 4
            }
            setOnClickListener { log("Loading GPS & Cell Tower Coordinates...") }
        }

        val secondRowButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 4 }
        }

        val interceptBtn = Button(this).apply {
            text = "🎧 Intercept"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f; marginEnd = 4
            }
            setOnClickListener {
                log("Activating Packet Sniffer on Tower ${getActiveTowerId()}...")
                executeCommand("tcpdump -i any port 80 -c 10")
            }
        }

        val payloadBtn = Button(this).apply {
            text = "💣 Payload"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f; marginStart = 4
            }
            setOnClickListener {
                log("Injecting script...")
                executeCommand("chmod +x /data/local/tmp/hadouken.sh && ./hadouken.sh")
            }
        }

        buttonContainer.addView(scanBtn)
        buttonContainer.addView(mapBtn)
        secondRowButtons.addView(interceptBtn)
        secondRowButtons.addView(payloadBtn)

        rootLayout.addView(title)
        rootLayout.addView(logView)
        rootLayout.addView(buttonContainer)
        rootLayout.addView(secondRowButtons)

        scrollView.addView(rootLayout)
        setContentView(scrollView)
    }

    private fun startRealWorldScan() {
        log("Reading SIM Card Data...")
        val networkOperator = telephonyManager.networkOperatorName.ifBlank { "Unknown" }
        log("SIM Detected: $networkOperator")
        log("Scanning for Active Cell Towers...")
        performRealTowerScan()
    }

    @SuppressLint("MissingPermission")
    private fun performRealTowerScan() {
        val hasLocation = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasLocation) {
            log(">> Error: Location permission required to read cell towers.")
            return
        }

        try {
            val cellInfo = telephonyManager.allCellInfo
            if (!cellInfo.isNullOrEmpty()) {
                val towerInfo = cellInfo[0]
                log(">> Target Tower Found: ${towerInfo.javaClass.simpleName}")

                when (towerInfo) {
                    is CellInfoGsm -> {
                        log(">> Tower ID (CID): ${towerInfo.cellIdentity.cid}")
                        log(">> Signal Strength: ${towerInfo.cellSignalStrength.dbm} dBm")
                    }
                    is CellInfoLte -> {
                        log(">> Tower ID (CID): ${towerInfo.cellIdentity.ci}")
                        log(">> Signal Strength: ${towerInfo.cellSignalStrength.dbm} dBm")
                    }
                    else -> {
                        log(">> Tower Type: ${towerInfo.javaClass.simpleName}")
                    }
                }
                log("[SCAN COMPLETE] Real-time data loaded.")
            } else {
                log(">> No active towers detected in immediate range.")
            }
        } catch (e: Exception) {
            log(">> Error reading tower info: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    private fun getActiveTowerId(): String {
        return try {
            val info = telephonyManager.allCellInfo?.firstOrNull()
            info?.let { "Tower_${it.hashCode()}" } ?: "Unknown_Tower"
        } catch (e: Exception) {
            "Error_Reading_Tower"
        }
    }

    private fun executeCommand(command: String) {
        try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                log(line ?: "")
            }
        } catch (e: Exception) {
            log(">> Error executing command: ${e.message}")
        }
    }

    private fun log(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        logView.text = "[$timestamp] $message\n${logView.text}"
    }
}
