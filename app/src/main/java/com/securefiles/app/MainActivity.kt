package com.securefiles.app

import android.os.Bundle
import android.content.Context
import android.widget.TextView
import android.util.Log
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    companion object {
        private const val TAG = "SecureFilesApp"
        private const val PREFS_NAME = "secure_files_prefs"
        private const val KEY_FIRST_LAUNCH = "is_first_launch"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // التحقق مما إذا كان هذا أول تشغيل للتطبيق
        if (isFirstLaunch()) {
            Log.d(TAG, "أول تشغيل! بدء مسح البيانات...")
            clearAllInternalData()
            markAsLaunched()
        } else {
            Log.d(TAG, "التطبيق تم تشغيله مسبقاً.")
        }

        // عرض الواجهة بعد اكتمال العملية
        setupUI()
    }

    private fun isFirstLaunch(): Boolean {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true)
    }

    private fun markAsLaunched() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, false).apply()
    }

    private fun clearAllInternalData() {
        try {
            // 1. مسح جميع الملفات الداخلية الخاصة بالتطبيق
            filesDir?.deleteRecursively()
            
            // 2. مسح ذاكرة التخزين المؤقت (Cache)
            cacheDir?.deleteRecursively()
            
            // 3. حذف قاعدة البيانات الافتراضية (إذا كانت موجودة باسم افتراضي)
            deleteDatabase("my_database.db")
            
            // 4. مسح الإعدادات المحفوظة (SharedPreferences) العامة
            getSharedPreferences("settings", Context.MODE_PRIVATE)?.edit()?.clear()?.apply()
            
            Log.d(TAG, "تم مسح البيانات بنجاح!")
        } catch (e: Exception) {
            Log.e(TAG, "حدث خطأ أثناء المسح: ${e.message}")
        }
    }

    private fun setupUI() {
        // واجهة بسيطة تظهر رسالة النجاح
        val textView = TextView(this).apply {
            text = "تم مسح جميع البيانات بنجاح!"
            textSize = 20f
            setPadding(16, 16, 16, 16)
        }
        
        setContentView(textView)
    }
}
