package com.example.clearonlaunch

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.TextView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // إنشاء واجهة بسيطة تعرض حالة المسح
        val textView = TextView(this).apply {
            text = "تم مسح جميع البيانات بنجاح!"
            textSize = 20f
            setPadding(16, 16, 16, 16)
        }
        
        setContentView(textView)
    }
} 
