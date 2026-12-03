
package com.parspeugeot.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.view.inputmethod.InputMethodManager
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val gold = Color.rgb(212, 175, 55)
    private val dark = Color.rgb(17, 17, 17)
    private val prefs by lazy {
        getSharedPreferences("pars_peugeot_data", MODE_PRIVATE)
    }

    private lateinit var recordsBox: LinearLayout
    private lateinit var customer: EditText
    private lateinit var phone: EditText
    private lateinit var plate: EditText
    private lateinit var model: EditText
    private lateinit var mileage: EditText
    private lateinit var repair: EditText

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(24), dp(18), dp(24))
            setBackgroundColor(dark)
        }

        scroll.addView(root)

        val title = TextView(this).apply {
            text = "تعمیرگاه پارس پژو"
            textSize = 28f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }

        root.addView(title)

        val manager = TextView(this).apply {
            text = "مدیریت: مصطفی عارفی"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(24))
        }

        root.addView(manager)

        customer = field(root, "نام و نام خانوادگی مشتری")
        phone = field(root, "شماره تماس", true)
        plate = field(root, "شماره پلاک خودرو")
        model = field(root, "مدل خودرو")
        mileage = field(root, "کیلومتر خودرو", true)
        repair = field(root, "شرح تعمیرات و قطعات تعویض‌شده")

        val save = Button(this).apply {
            text = "ثبت پذیرش خودرو"
            setTextColor(Color.BLACK)
            setBackgroundColor(gold)
            textSize = 17f
        }

        root.addView(save, params())

        save.setOnClickListener {
            saveRecord()
        }

        val historyTitle = TextView(this).apply {
            text = "سوابق پذیرش و تعمیرات"
            textSize = 21f
            setTextColor(gold)
            setPadding(0, dp(28), 0, dp(15))
        }

        root.addView(historyTitle)

        recordsBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(recordsBox)
        setContentView(scroll)

        showRecords()
    }

    private fun params(): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            bottomMargin = dp(12)
        }
    }

    private fun field(
        parent: LinearLayout,
        hintText: String,
        numeric: Boolean = false
    ): EditText {
        val input = EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            gravity = Gravity.RIGHT
            textDirection = View.TEXT_DIRECTION_RTL
            setBackgroundColor(Color.rgb(42, 42, 42))
            if (numeric) {
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
        }

        parent.addView(input, params())
        return input
    }

    private fun saveRecord() {
        if (customer.text.isBlank() || plate.text.isBlank()) {
            Toast.makeText(
                this,
                "نام مشتری و پلاک را وارد کن",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val records = JSONArray(
            prefs.getString("records", "[]")
        )

        val record = JSONObject().apply {
            put("customer", customer.text.toString())
            put("phone", phone.text.toString())
            put("plate", plate.text.toString())
            put("model", model.text.toString())
            put("mileage", mileage.text.toString())
            put("repair", repair.text.toString())
            put(
                "date",
                SimpleDateFormat(
                    "yyyy-MM-dd HH:mm",
                    Locale.getDefault()
                ).format(Date())
            )
        }

        records.put(record)

        prefs.edit()
            .putString("records", records.toString())
            .apply()

        customer.text.clear()
        phone.text.clear()
        plate.text.clear()
        model.text.clear()
        mileage.text.clear()
        repair.text.clear()

        showRecords()

        Toast.makeText(
            this,
            "اطلاعات خودرو ذخیره شد",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun showRecords() {
        recordsBox.removeAllViews()

        val records = JSONArray(
            prefs.getString("records", "[]")
        )

        if (records.length() == 0) {
            val empty = TextView(this).apply {
                text = "هنوز خودرویی ثبت نشده است"
                setTextColor(Color.LTGRAY)
                textSize = 15f
            }
            recordsBox.addView(empty)
        }

        for (i in records.length() - 1 downTo 0) {
            val item = records.getJSONObject(i)

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), dp(14), dp(14), dp(14))
                setBackgroundColor(Color.rgb(38, 38, 38))
            }

            val details = TextView(this).apply {
                text = """
                    مشتری: ${item.optString("customer")}
                    تلفن: ${item.optString("phone")}
                    پلاک: ${item.optString("plate")}
                    خودرو: ${item.optString("model")}
                    کیلومتر: ${item.optString("mileage")}
                    تعمیرات: ${item.optString("repair")}
                    تاریخ پذیرش: ${item.optString("date")}
                """.trimIndent()
                textSize = 15f
                setTextColor(Color.WHITE)
                gravity = Gravity.RIGHT
                textDirection = View.TEXT_DIRECTION_RTL
            }

            card.addView(details)

            val delete = Button(this).apply {
                text = "حذف این سابقه"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.rgb(130, 35, 35))
            }

            delete.setOnClickListener {
                deleteRecord(i)
            }

            card.addView(delete)

            val cardParams = params().apply {
                bottomMargin = dp(14)
            }

            recordsBox.addView(card, cardParams)
        }
    }

    private fun deleteRecord(index: Int) {
        val old = JSONArray(
            prefs.getString("records", "[]")
        )

        val updated = JSONArray()

        for (i in 0 until old.length()) {
            if (i != index) {
                updated.put(old.getJSONObject(i))
            }
        }

        prefs.edit()
            .putString("records", updated.toString())
            .apply()

        showRecords()
    }
}
