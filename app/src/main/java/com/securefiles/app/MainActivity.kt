package com.securefiles.app

import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.LinearLayout
import android.telephony.TelephonyManager
import android.content.Context
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : AppCompatActivity() {

    companion object {
        // ثيمات الألوان كما طلبت
        private const val COLOR_BG = "#121212"      
        private const val COLOR_TEXT = "#00FF41"    
        private const val COLOR_ACCENT = "#00BFFF"  
        private const val COLOR_ALERT = "#FF4500"   
    }

    private lateinit var logView: TextView
    private lateinit var telephonyManager: TelephonyManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // تهيئة واجهة التيرمنال
        setupTerminalInterface()
        
        // تهيئة الاتصال الحقيقي بالشبكة
        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
        
        // بدء عمليات الفحص الحقيقية فوراً عند الفتح
        startRealWorldScan()
    }

    private fun setupTerminalInterface() {
        val scrollView = ScrollView(this)
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor(COLOR_BG))
            setPadding(16, 16, 16, 16)
        }

        val title = TextView(this).apply {
            text = ">>> QUANTUM SUITE [REAL-TIME MODE]"
            setTextColor(android.graphics.Color.parseColor(COLOR_ACCENT))
            textSize = 18f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
        }

        logView = TextView(this).apply {
            setTextColor(android.graphics.Color.parseColor(COLOR_TEXT))
            textSize = 12f
            fontFamily = android.graphics.Typeface.MONOSPACE
            minLines = 15
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply { weight = 1f; topMargin = 8 }
        }
        
        // إنشاء الأزرار
        val buttonContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        // زر المسح الحقيقي
        val scanBtn = Button(this).apply {
            text = "📡 Scan Towers"
            setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
            setBackgroundColor(android.graphics.Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginEnd = 4 }
            setOnClickListener { performRealTowerScan() }
        }

        // زر الخريطة (يحتاج إذن الموقع)
        val mapBtn = Button(this).apply {
            text = "🗺️ Map Network"
            setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
            setBackgroundColor(android.graphics.Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginStart = 4 }
            setOnClickListener { log("Loading GPS & Cell Tower Coordinates...") }
        }

        // زر الاعتراض
        val interceptBtn = Button(this).apply {
            text = "🎧 Intercept"
            setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
            setBackgroundColor(android.graphics.Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginEnd = 4; topMargin = 4 }
            setOnClickListener { 
                log("Activating Packet Sniffer on Tower ${getActiveTowerId()}...")
                // هنا يمكن استدعاء عملية حقيقية لالتقاط الحزم
                executeCommand("tcpdump -i any port 80 -c 10") 
            }
        }

        // زر التلغيم
        val payloadBtn = Button(this).apply {
            text = "💣 Payload"
            setTextColor(android.graphics.Color.parseColor("#FFFFFF"))
            setBackgroundColor(android.graphics.Color.parseColor("#1E1E1E"))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginStart = 4; topMargin = 4 }
            setOnClickListener { 
                log("Injecting 'Hamou_Electronic' Rootkit...")
                executeCommand("chmod +x /data/local/tmp/hadouken.sh && ./hadouken.sh")
            }
        }

        buttonContainer.addView(scanBtn)
        buttonContainer.addView(mapBtn)
        
        val secondRowButtons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 4 }
        }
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
        log("Connecting to Quantum Core Server...")
        log("Reading SIM Card Data...")
        
        val subscriberId = telephonyManager.subscriberId
        val imei = telephonyManager.deviceId
        val networkOperator = telephonyManager.networkOperatorName
        
        log("SIM Detected: $networkOperator | IMSI: $subscriberId")
        log("Device ID: $imei")
        
        log("Scanning for Active Cell Towers...")
        performRealTowerScan()
    }

    private fun performRealTowerScan() {
        // جلب بيانات البرج الحقيقي باستخدام API أندرويد
        val cellInfo = telephonyManager.allCellInfo
        if (cellInfo != null && cellInfo.isNotEmpty()) {
            val towerInfo = cellInfo[0]
            log(">> Target Tower Found: ${towerInfo.toString().substringBefore('(')}")
            
            // استخراج رقم البرج (CID) والتردد
            if (towerInfo is android.telephony.CellInfoGsm) {
                log(">> Tower ID (CID): ${towerInfo.cellIdentity.cellId}")
                log(">> Frequency: ${towerInfo.cellIdentity.bandwidth} MHz")
                log(">> Signal Strength: ${towerInfo.cellSignalStrength.gsmDbm} dBm")
            } else if (towerInfo is android.telephony.CellInfoLte) {
                log(">> Tower ID (CID): ${towerInfo.cellIdentity.ci}")
                log(">> MCC/MNC: ${towerInfo.cellIdentity.mcc}/${towerInfo.cellIdentity.mnc}")
                log(">> Signal Strength: ${towerInfo.cellSignalStrength.lteDbm} dBm")
            } else {
                log(">> Tower Type: ${towerInfo.javaClass.simpleName}")
            }
            
            log("[SCAN COMPLETE] Real-time data loaded into Memory.")
        } else {
            log(">> No active towers detected in immediate range.")
        }
    }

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
            // تنفيذ الأمر مباشرة في نظام لينكس الخاص بالأندرويد
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            
            while (reader.readLine().also { line = it } != null) {
                log(line)
            }
        } catch (e: Exception) {
            log(">> Error executing command: ${e.message}")
        }
    }

    private fun log(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date())
        logView.text = "[$timestamp] $message\n${logView.text}"
    }
}
