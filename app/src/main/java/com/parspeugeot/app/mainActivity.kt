
package com.parspeugeot.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.content.res.ColorStateList
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val gold = Color.rgb(212, 175, 55)
    private val black = Color.rgb(18, 18, 18)
    private val white = Color.WHITE

    private val prefs by lazy {
        getSharedPreferences("pars_peugeot_data", MODE_PRIVATE)
    }

    private lateinit var customerInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var plateInput: EditText
    private lateinit var modelInput: EditText
    private lateinit var mileageInput: EditText
    private lateinit var repairInput: EditText
    private lateinit var recordsLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        showRecords()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(black)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 24, 20, 24)
            setBackgroundColor(black)
        }

        val title = TextView(this).apply {
            text = "تعمیرگاه پارس پژو"
            textSize = 27f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(title, matchParams())

        val manager = TextView(this).apply {
            text = "مدیریت: مصطفی عارفی"
            textSize = 16f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        root.addView(manager, matchParams())

        customerInput = addField(root, "نام و نام خانوادگی مشتری")
        phoneInput = addField(root, "شماره موبایل", android.text.InputType.TYPE_CLASS_PHONE)
        plateInput = addField(root, "شماره پلاک خودرو")
        modelInput = addField(root, "مدل خودرو")
        mileageInput = addField(root, "کارکرد خودرو (کیلومتر)", android.text.InputType.TYPE_CLASS_NUMBER)
        repairInput = addField(root, "شرح تعمیرات و خدمات")

        val saveButton = Button(this).apply {
            text = "ثبت اطلاعات خودرو"
            textSize = 17f
            setTextColor(black)
            backgroundTintList = ColorStateList.valueOf(gold)
            setOnClickListener { saveRecord() }
        }
        root.addView(saveButton, matchParams())

        val recordsTitle = TextView(this).apply {
            text = "سوابق خودروها"
            textSize = 21f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 28, 0, 12)
        }
        root.addView(recordsTitle, matchParams())

        recordsLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        root.addView(recordsLayout, matchParams())

        scroll.addView(root)
        setContentView(scroll)

        window.statusBarColor = black
        window.navigationBarColor = black
    }

    private fun matchParams(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun addField(
        parent: LinearLayout,
        hintText: String,
        inputType: Int = android.text.InputType.TYPE_CLASS_TEXT
    ): EditText {
        val editText = EditText(this).apply {
            hint = hintText
            setHintTextColor(Color.LTGRAY)
            setTextColor(white)
            textSize = 16f
            this.inputType = inputType
            setSingleLine(false)
            minLines = 1
            setPadding(12, 10, 12, 10)
            backgroundTintList = ColorStateList.valueOf(gold)
        }

        val params = matchParams()
        params.setMargins(0, 5, 0, 9)
        parent.addView(editText, params)
        return editText
    }

    private fun saveRecord() {
        val customer = customerInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val plate = plateInput.text.toString().trim()
        val model = modelInput.text.toString().trim()
        val mileage = mileageInput.text.toString().trim()
        val repair = repairInput.text.toString().trim()

        if (customer.isEmpty() || plate.isEmpty()) {
            Toast.makeText(
                this,
                "نام مشتری و شماره پلاک را وارد کنید",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val date = SimpleDateFormat(
            "yyyy/MM/dd - HH:mm",
            Locale.getDefault()
        ).format(Date())

        val record = JSONObject().apply {
            put("customer", customer)
            put("phone", phone)
            put("plate", plate)
            put("model", model)
            put("mileage", mileage)
            put("repair", repair)
            put("date", date)
        }

        val records = loadRecords()
        records.put(record)

        prefs.edit()
            .putString("records", records.toString())
            .apply()

        customerInput.text.clear()
        phoneInput.text.clear()
        plateInput.text.clear()
        modelInput.text.clear()
        mileageInput.text.clear()
        repairInput.text.clear()

        showRecords()

        Toast.makeText(
            this,
            "اطلاعات خودرو با موفقیت ثبت شد",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun loadRecords(): JSONArray {
        return try {
            JSONArray(prefs.getString("records", "[]"))
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun showRecords() {
        if (!::recordsLayout.isInitialized) return

        recordsLayout.removeAllViews()
        val records = loadRecords()

        if (records.length() == 0) {
            val emptyText = TextView(this).apply {
                text = "هنوز خودرویی ثبت نشده است"
                setTextColor(Color.LTGRAY)
                textSize = 15f
                gravity = Gravity.CENTER
                setPadding(0, 12, 0, 12)
            }
            recordsLayout.addView(emptyText)
            return
        }

        for (i in records.length() - 1 downTo 0) {
            val record = records.optJSONObject(i) ?: continue

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(Color.rgb(38, 38, 38))
            }

            val details = TextView(this).apply {
                text = """
                    مشتری: ${record.optString("customer")}
                    موبایل: ${record.optString("phone")}
                    پلاک: ${record.optString("plate")}
                    خودرو: ${record.optString("model")}
                    کارکرد: ${record.optString("mileage")} کیلومتر
                    تعمیرات: ${record.optString("repair")}
                    تاریخ پذیرش: ${record.optString("date")}
                """.trimIndent()
                setTextColor(white)
                textSize = 15f
            }

            card.addView(details, matchParams())

            val deleteButton = Button(this).apply {
                text = "حذف این سابقه"
                setTextColor(white)
                backgroundTintList = ColorStateList.valueOf(
                    Color.rgb(150, 45, 45)
                )

                setOnClickListener {
                    deleteRecord(i)
                }
            }

            card.addView(deleteButton, matchParams())

            val params = matchParams()
            params.setMargins(0, 0, 0, 14)
            recordsLayout.addView(card, params)
        }
    }

    private fun deleteRecord(index: Int) {
        val oldRecords = loadRecords()
        val newRecords = JSONArray()

        for (i in 0 until oldRecords.length()) {
            if (i != index) {
                newRecords.put(oldRecords.getJSONObject(i))
            }
        }

        prefs.edit()
            .putString("records", newRecords.toString())
            .apply()

        showRecords()

        Toast.makeText(
            this,
            "سابقه حذف شد",
            Toast.LENGTH_SHORT
        ).show()
    }
}
