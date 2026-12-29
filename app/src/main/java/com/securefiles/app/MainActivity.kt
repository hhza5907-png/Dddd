package com.securefiles.app

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.net.VpnService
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
import java.io.File
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val COLOR_BG = "#121212"
        private const val COLOR_TEXT = "#00FF41"
        private const val COLOR_ACCENT = "#00BFFF"
        private const val COLOR_BTN_BG = "#1E1E1E"
        private const val REQ_PERMISSIONS = 100
        private const val REQ_VPN = 200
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
        ActivityCompat.requestPermissions(this, perms, REQ_PERMISSIONS)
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
            ).apply {
                topMargin = 16
                bottomMargin = 8
            }
        }

        logView = TextView(this).apply {
            setTextColor(Color.parseColor(COLOR_TEXT))
            textSize = 12f
            typeface = Typeface.MONOSPACE
            minLines = 18
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 8
                bottomMargin = 12
            }
        }

        // الصف الأول: مسح الأبراج + الخريطة
        val firstRowButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val scanBtn = Button(this).apply {
            text = "📡 Scan Towers"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginEnd = 4
            }
            setOnClickListener { performRealTowerScan() }
        }

        val mapBtn = Button(this).apply {
            text = "🗺️ Map Network"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginStart = 4
            }
            setOnClickListener { showRealLocationAndMap() }
        }

        firstRowButtons.addView(scanBtn)
        firstRowButtons.addView(mapBtn)

        // الصف الثاني: الاعتراض (VPN بدون Root) + تشغيل السكربت (Payload)
        val secondRowButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        val interceptBtn = Button(this).apply {
            text = "🎧 Intercept"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginEnd = 4
            }
            setOnClickListener { toggleVpnCapture() }
        }

        val payloadBtn = Button(this).apply {
            text = "💣 Payload"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                weight = 1f
                marginStart = 4
            }
            setOnClickListener { runScriptFromAssets("diag_script.sh") }
        }

        secondRowButtons.addView(interceptBtn)
        secondRowButtons.addView(payloadBtn)

        rootLayout.addView(title)
        rootLayout.addView(logView)
        rootLayout.addView(firstRowButtons)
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

    @SuppressLint("MissingPermission")
    private fun showRealLocationAndMap() {
        val hasLocation = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasLocation) {
            log(">> Error: Location permission required.")
            return
        }

        val lm = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val loc: Location? = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)

        if (loc != null) {
            val lat = loc.latitude
            val lon = loc.longitude
            val acc = loc.accuracy.toInt()
            val towerId = getActiveTowerId()

            log(">> GPS Lock: $lat, $lon (±${acc}m)")
            log(">> Active Tower: $towerId")
            log(">> Map: https://maps.google.com/?q=$lat,$lon")

            try {
                val mapUri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(Current+Tower+$towerId)")
                val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
                startActivity(mapIntent)
            } catch (e: Exception) {
                log(">> No Maps app found to open coordinates.")
            }
        } else {
            log(">> No cached GPS location. Turn on Location (GPS) and retry.")
        }
    }

    private fun toggleVpnCapture() {
        if (LocalVpnService.isRunning) {
            val stopIntent = Intent(this, LocalVpnService::class.java).apply {
                action = "STOP"
            }
            startService(stopIntent)
        } else {
            LocalVpnService.onPacketCaptured = { msg ->
                runOnUiThread { log(msg) }
            }
            val vpnIntent = VpnService.prepare(this)
            if (vpnIntent != null) {
                startActivityForResult(vpnIntent, REQ_VPN)
            } else {
                startService(Intent(this, LocalVpnService::class.java))
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_VPN && resultCode == RESULT_OK) {
            startService(Intent(this, LocalVpnService::class.java))
        } else if (requestCode == REQ_VPN) {
            log(">> VPN permission denied.")
        }
    }

    private fun runScriptFromAssets(assetName: String) {
        Thread {
            try {
                val outFile = File(filesDir, assetName)
                assets.open(assetName).use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                outFile.setExecutable(true)

                runOnUiThread { log(">> Executing: $assetName ...") }

                val process = Runtime.getRuntime().exec(arrayOf("sh", outFile.absolutePath))
                val reader = BufferedReader(InputStreamReader(process.inputStream))
                val errorReader = BufferedReader(InputStreamReader(process.errorStream))

                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val outputLine = line ?: ""
                    runOnUiThread { log(outputLine) }
                }
                while (errorReader.readLine().also { line = it } != null) {
                    val errLine = line ?: ""
                    runOnUiThread { log("ERR: $errLine") }
                }

                process.waitFor()
                runOnUiThread { log(">> Script finished (exit code: ${process.exitValue()})") }
            } catch (e: Exception) {
                runOnUiThread { log(">> Error: ${e.message}") }
            }
        }.start()
    }

    private fun log(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        logView.text = "[$timestamp] $message\n${logView.text}"
    }
}
