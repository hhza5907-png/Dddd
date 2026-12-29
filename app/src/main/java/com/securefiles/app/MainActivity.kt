package com.securefiles.app
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.ScrollView
import android.widget.TextView
import android.widget.LinearLayout
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "QuantumSuite"
        // ثيمات الألوان (Dark Cyber Theme)
        private const val COLOR_BG = "#121212"      // خلفية سوداء داكنة
        private const val COLOR_TEXT = "#00FF41"    // أخضر نيون (Matrix style)
        private const val COLOR_ACCENT = "#00BFFF"  // أزرق سماوي للخرائط والبيانات
        private const val COLOR_ALERT = "#FF4500"   // أحمر للتنبيهات والثغرات
        private const val COLOR_BTN_BG = "#1E1E1E"  // خلفية الأزرار
        private const val COLOR_BTN_TEXT = "#FFFFFF"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // إعداد الواجهة الأساسية (Terminal Style + Buttons)
        setupTerminalInterface()

        // بدء العمليات الخلفية للمحاكاة
        startQuantumSystems()
    }

    private fun setupTerminalInterface() {
        // إنشاء حاوية قابلة للتمرير
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        // التخطيط الرئيسي العمودي
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor(COLOR_BG))
            setPadding(16, 16, 16, 16)
        }

        // إضافة عنوان النظام
        val title = TextView(this).apply {
            text = ">>> QUANTUM SUITE v1.0 [CONNECTED TO TOWER]"
            setTextColor(android.graphics.Color.parseColor(COLOR_ACCENT))
            textSize = 18f
            gravity = Gravity.CENTER
            marginStart = 0
            marginEnd = 0
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 16 }
        }

        // إضافة منطقة للأوامار النصية (Log Output)
        val logArea = TextView(this).apply {
            id = View.generateViewId()
            setTextColor(android.graphics.Color.parseColor(COLOR_TEXT))
            textSize = 12f
            fontFamily = android.graphics.Typeface.MONOSPACE
            isFocusable = false
            minLines = 15
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply { weight = 1f; topMargin = 8 }
        }
        
        // حفظ المرجع للكتابة عليه لاحقاً
        appContext.logView = logArea

        // إضافة أزرار التحكم
        val buttonContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 8 }
        }

        // زر مسح البيانات
        val scanBtn = Button(this).apply {
            text = "📡 Scan Towers"
            setTextColor(android.graphics.Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(android.graphics.Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginEnd = 4 }
            setOnClickListener { 
                simulateTowerScan()
                log("Action: Tower Scan Initiated...")
            }
        }

        // زر عرض الخريطة
        val mapBtn = Button(this).apply {
            text = "🗺️ Map Network"
            setTextColor(android.graphics.Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(android.graphics.Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginStart = 4 }
            setOnClickListener { 
                log("Loading Quantum Map & Tower Map data...")
                log("Rendering Interference Zones...")
            }
        }

        // زر الاعتراض
        val interceptBtn = Button(this).apply {
            text = "🎧 Intercept"
            setTextColor(android.graphics.Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(android.graphics.Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginEnd = 4; topMargin = 4 }
            setOnClickListener { 
                log("Activating Quantum Interception Module...")
                log("Capturing Voice Packets...")
            }
        }

        // زر التلغيم
        val payloadBtn = Button(this).apply {
            text = "💣 Payload"
            setTextColor(android.graphics.Color.parseColor(COLOR_BTN_TEXT))
            setBackgroundColor(android.graphics.Color.parseColor(COLOR_BTN_BG))
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f; marginStart = 4; topMargin = 4 }
            setOnClickListener { 
                log("Loading Payloads: 'Hamou_Electronic' & 'Malik_Injector'...")
                log("Injecting Root Access...")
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
        rootLayout.addView(logArea)
        rootLayout.addView(buttonContainer)
        rootLayout.addView(secondRowButtons)
        
        scrollView.addView(rootLayout)
        setContentView(scrollView)
    }

    private fun startQuantumSystems() {
        // محاكاة خطوات التشغيل المتسلسلة
        log("Initializing Quantum Tower Scan...")
        
        // 1. مسح الأبراج والأجهزة
        simulateTowerScan()

        // 2. تشغيل خرائط التداخل
        log("Loading Quantum Map & Tower Map data...")
        
        // 3. تفعيل أدوات الاعتراض
        log("Activating Quantum Interception Module...")
        
        // 4. تحميل أدوات التلغيم
        log("Loading Payloads: 'Hamou_Electronic' & 'Malik_Injector'...")
        
        log("System Ready. Awaiting Target Selection.")
    }

    private fun simulateTowerScan() {
        // محاكاة بيانات أبراج الاتصالات والأجهزة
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
            val color = if(device.vuln.contains("Critical")) COLOR_ALERT else COLOR_TEXT
            log(">> ${device.model} | Status: $color (${device.status})")
        }
        
        // حفظ البيانات لاستخدامها في أدوات أخرى
        appContext.currentTowers = towers
        appContext.currentDevices = devices
    }

    private fun log(message: String) {
        // دالة مساعدة لطباعة الأوامر في واجهة التيرمنال
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val logMessage = "[$timestamp] $message"
        
        // تحديث الواجهة (بشكل مبسط لهذا المثال)
        val logView = appContext.logView
        if (logView != null) {
            logView.text = "$logMessage\n${logView.text}"
        } else {
            Log.d(TAG, logMessage)
        }
    }
    
    // كلاسات مساعدة لتمثيل البيانات
    data class TowerInfo(val name: String, val type: String, val signal: Double, val devicesCount: Int)
    data class DeviceInfo(val model: String, val vuln: String, val status: String)
}

// كلاس عام للحفاظ على السياق العالمي للتطبيق (Singleton Pattern)
object appContext {
    var logView: TextView? = null
    var currentTowers: List<MainActivity.TowerInfo> = emptyList()
    var currentDevices: List<MainActivity.DeviceInfo> = emptyList()
}
