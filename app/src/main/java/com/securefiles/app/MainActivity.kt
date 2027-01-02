package com.securefiles.app

import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    data class InventoryItem(
        var id: Long,
        var name: String,
        var price: Double,
        var quantity: Int
    ) {
        val total: Double get() = price * quantity
    }

    private val items = mutableListOf<InventoryItem>()
    private lateinit var itemsContainer: LinearLayout
    private lateinit var summaryCountView: TextView
    private lateinit var summaryTotalView: TextView
    private lateinit var summaryPiecesView: TextView

    private val numFormat = DecimalFormat("#,##0.##")
    private val prefsName = "inventory_prefs"
    private val prefsKey = "inventory_items"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadItems()
        setupUI()
        renderItems()
    }

    private fun setupUI() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(24, 24, 24, 24)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        // العنوان
        val title = TextView(this).apply {
            text = "📦 تطبيق الجرد والحسابات"
            setTextColor(Color.parseColor("#38BDF8"))
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 16)
        }
        root.addView(title)

        // بطاقة الجرد الكلي
        val summaryCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg("#1E293B", 20f, "#334155")
            setPadding(28, 24, 28, 24)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
        }

        val summaryTitle = TextView(this).apply {
            text = "الجرد الكلي لجميع الأصناف"
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            gravity = Gravity.CENTER
        }
        summaryTotalView = TextView(this).apply {
            text = "0"
            setTextColor(Color.parseColor("#22C55E"))
            textSize = 26f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 6, 0, 10)
        }

        val statsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        summaryCountView = TextView(this).apply {
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f }
        }
        summaryPiecesView = TextView(this).apply {
            setTextColor(Color.parseColor("#E2E8F0"))
            textSize = 13f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f }
        }
        statsRow.addView(summaryCountView)
        statsRow.addView(summaryPiecesView)

        summaryCard.addView(summaryTitle)
        summaryCard.addView(summaryTotalView)
        summaryCard.addView(statsRow)
        root.addView(summaryCard)

        // زر إضافة صنف جديد
        val addBtn = Button(this).apply {
            text = "➕ إضافة صنف جديد"
            setTextColor(Color.WHITE)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            background = roundedBg("#2563EB", 16f)
            setPadding(16, 20, 16, 20)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
            setOnClickListener { showAddOrEditDialog(null) }
        }
        root.addView(addBtn)

        // قائمة الأصناف القابلة للتمرير
        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0
            ).apply { weight = 1f }
        }

        itemsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        scrollView.addView(itemsContainer)
        root.addView(scrollView)

        setContentView(root)
    }

    private fun renderItems() {
        itemsContainer.removeAllViews()

        val totalAmount = items.sumOf { it.total }
        val totalPieces = items.sumOf { it.quantity }

        summaryTotalView.text = numFormat.format(totalAmount)
        summaryCountView.text = "عدد الأصناف: ${items.size}"
        summaryPiecesView.text = "إجمالي القطع: ${numFormat.format(totalPieces)}"

        if (items.isEmpty()) {
            val emptyView = TextView(this).apply {
                text = "لا توجد أصناف حالياً.\nاضغط على (إضافة صنف جديد) للبدء."
                setTextColor(Color.parseColor("#64748B"))
                textSize = 15f
                gravity = Gravity.CENTER
                setPadding(16, 60, 16, 16)
            }
            itemsContainer.addView(emptyView)
            return
        }

        for (item in items) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg("#1E293B", 16f, "#334155")
                setPadding(24, 20, 24, 20)
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 14 }
            }

            // السطر الأول: اسم الصنف + إجمالي الصنف
            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val nameView = TextView(this).apply {
                text = item.name
                setTextColor(Color.WHITE)
                textSize = 16f
                typeface = Typeface.DEFAULT_BOLD
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply { weight = 1f }
            }
            val totalView = TextView(this).apply {
                text = "الإجمالي: ${numFormat.format(item.total)}"
                setTextColor(Color.parseColor("#22C55E"))
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
            }
            topRow.addView(nameView)
            topRow.addView(totalView)

            // السطر الثاني: السعر والكمية
            val detailsView = TextView(this).apply {
                text = "سعر الحبة: ${numFormat.format(item.price)}  |  الكمية: ${numFormat.format(item.quantity)}"
                setTextColor(Color.parseColor("#CBD5E1"))
                textSize = 13f
                setPadding(0, 8, 0, 14)
            }

            // السطر الثالث: أزرار تعديل وحذف
            val actionsRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val editBtn = Button(this).apply {
                text = "✏️ تعديل"
                setTextColor(Color.WHITE)
                textSize = 12f
                isAllCaps = false
                background = roundedBg("#0284C7", 12f)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    weight = 1f
                    marginEnd = 8
                }
                setOnClickListener { showAddOrEditDialog(item) }
            }
            val deleteBtn = Button(this).apply {
                text = "🗑️ حذف"
                setTextColor(Color.WHITE)
                textSize = 12f
                isAllCaps = false
                background = roundedBg("#DC2626", 12f)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    weight = 1f
                    marginStart = 8
                }
                setOnClickListener { confirmDelete(item) }
            }
            actionsRow.addView(editBtn)
            actionsRow.addView(deleteBtn)

            card.addView(topRow)
            card.addView(detailsView)
            card.addView(actionsRow)
            itemsContainer.addView(card)
        }
    }

    private fun showAddOrEditDialog(existingItem: InventoryItem?) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 24, 40, 12)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val nameInput = EditText(this).apply {
            hint = "اسم الصنف"
            setText(existingItem?.name ?: "")
        }
        val priceInput = EditText(this).apply {
            hint = "سعر الحبة"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(existingItem?.price?.let { numFormat.format(it).replace(",", "") } ?: "")
        }
        val qtyInput = EditText(this).apply {
            hint = "الكمية"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(existingItem?.quantity?.toString() ?: "")
        }

        layout.addView(nameInput)
        layout.addView(priceInput)
        layout.addView(qtyInput)

        AlertDialog.Builder(this)
            .setTitle(if (existingItem == null) "إضافة صنف جديد" else "تعديل الصنف")
            .setView(layout)
            .setPositiveButton("حفظ") { _, _ ->
                val name = nameInput.text.toString().trim()
                val price = priceInput.text.toString().trim().toDoubleOrNull()
                val qty = qtyInput.text.toString().trim().toIntOrNull()

                if (name.isEmpty() || price == null || qty == null || price < 0 || qty < 0) {
                    Toast.makeText(this, "يرجى إدخال الاسم والسعر والكمية بشكل صحيح", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (existingItem == null) {
                    items.add(0, InventoryItem(System.currentTimeMillis(), name, price, qty))
                } else {
                    existingItem.name = name
                    existingItem.price = price
                    existingItem.quantity = qty
                }
                saveItems()
                renderItems()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun confirmDelete(item: InventoryItem) {
        AlertDialog.Builder(this)
            .setTitle("حذف الصنف")
            .setMessage("هل تريد حذف \"${item.name}\"؟")
            .setPositiveButton("حذف") { _, _ ->
                items.remove(item)
                saveItems()
                renderItems()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun saveItems() {
        val array = JSONArray()
        for (item in items) {
            val obj = JSONObject().apply {
                put("id", item.id)
                put("name", item.name)
                put("price", item.price)
                put("quantity", item.quantity)
            }
            array.put(obj)
        }
        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(prefsKey, array.toString())
            .apply()
    }

    private fun loadItems() {
        items.clear()
        val json = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .getString(prefsKey, null) ?: return
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                items.add(
                    InventoryItem(
                        id = obj.getLong("id"),
                        name = obj.getString("name"),
                        price = obj.getDouble("price"),
                        quantity = obj.getInt("quantity")
                    )
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun roundedBg(fillHex: String, radiusDp: Float, strokeHex: String? = null): GradientDrawable {
        return GradientDrawable().apply {
            setColor(Color.parseColor(fillHex))
            cornerRadius = radiusDp
            if (strokeHex != null) {
                setStroke(2, Color.parseColor(strokeHex))
            }
        }
    }
}
