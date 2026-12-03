package com.parspeugeot.app

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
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
    private val prefs by lazy { getSharedPreferences("pars_peugeot_data", MODE_PRIVATE) }

    private lateinit var customer: EditText
    private lateinit var phone: EditText
    private lateinit var plate: EditText
    private lateinit var model: EditText
    private lateinit var mileage: EditText
    private lateinit var repair: EditText
    private lateinit var records: LinearLayout
    private lateinit var photoPreview: ImageView
    private var platePhoto: Bitmap? = null

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
        showRecords()
    }

    private fun lp() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun buildScreen() {
        val scroll = ScrollView(this).apply { setBackgroundColor(black) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 22, 18, 24)
            setBackgroundColor(black)
        }

        root.addView(TextView(this).apply {
            text = "تعمیرگاه پارس پژو"
            textSize = 27f
            setTextColor(gold)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
        }, lp())

        root.addView(TextView(this).apply {
            text = "مدیریت: مصطفی عارفی"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 20)
        }, lp())

        customer = field(root, "نام و نام خانوادگی مشتری")
        phone = field(root, "شماره موبایل", android.text.InputType.TYPE_CLASS_PHONE)
        plate = field(root, "شماره پلاک خودرو")
        model = field(root, "مدل خودرو")
        mileage = field(root, "کارکرد خودرو (کیلومتر)", android.text.InputType.TYPE_CLASS_NUMBER)
        repair = field(root, "شرح تعمیرات و خدمات")

        root.addView(Button(this).apply {
            text = "عکس گرفتن از پلاک"
            setOnClickListener { openCamera() }
        }, lp())

        photoPreview = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            visibility = android.view.View.GONE
            setBackgroundColor(Color.rgb(38, 38, 38))
        }
        val photoParams = lp().apply { setMargins(0, 8, 0, 8) }
        root.addView(photoPreview, photoParams)

        root.addView(Button(this).apply {
            text = "ثبت اطلاعات خودرو"
            textSize = 17f
            setTextColor(black)
            backgroundTintList = android.content.res.ColorStateList.valueOf(gold)
            setOnClickListener { saveRecord() }
        }, lp())

        root.addView(TextView(this).apply {
            text = "ارسال پیامک"
            textSize = 21f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 24, 0, 8)
        }, lp())

        root.addView(Button(this).apply {
            text = "پیامک پذیرش برای مشتری"
            setOnClickListener { composeIntakeSms() }
        }, lp())

        root.addView(Button(this).apply {
            text = "پیامک تبلیغاتی خودروهای ایرانی"
            setOnClickListener { composeAdSms("ایرانی") }
        }, lp())

        root.addView(Button(this).apply {
            text = "پیامک تبلیغاتی خودروهای خارجی"
            setOnClickListener { composeAdSms("خارجی") }
        }, lp())

        root.addView(TextView(this).apply {
            text = "سوابق خودروها"
            textSize = 21f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 26, 0, 12)
        }, lp())

        records = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(records, lp())
        scroll.addView(root)
        setContentView(scroll)
        window.statusBarColor = black
        window.navigationBarColor = black
    }

    private fun field(parent: LinearLayout, hint: String, type: Int = android.text.InputType.TYPE_CLASS_TEXT): EditText {
        val e = EditText(this).apply {
            this.hint = hint
            setHintTextColor(Color.LTGRAY)
            setTextColor(Color.WHITE)
            textSize = 16f
            inputType = type
            backgroundTintList = android.content.res.ColorStateList.valueOf(gold)
            setPadding(12, 8, 12, 8)
        }
        parent.addView(e, lp().apply { setMargins(0, 4, 0, 7) })
        return e
    }

    @Suppress("DEPRECATION")
    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            startActivityForResult(intent, REQUEST_PHOTO)
        } else {
            Toast.makeText(this, "برنامه دوربین پیدا نشد", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Legacy camera result callback")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_PHOTO && resultCode == RESULT_OK) {
            val bitmap = data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                platePhoto = bitmap
                photoPreview.setImageBitmap(bitmap)
                photoPreview.visibility = android.view.View.VISIBLE
                Toast.makeText(this, "عکس ثبت شد؛ شماره پلاک را در کادر پلاک وارد یا اصلاح کنید", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun saveRecord() {
        val name = customer.text.toString().trim()
        val plateNo = plate.text.toString().trim()
        if (name.isEmpty() || plateNo.isEmpty()) {
            Toast.makeText(this, "نام مشتری و شماره پلاک را وارد کنید", Toast.LENGTH_LONG).show()
            return
        }

        val now = SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()).format(Date())
        val item = JSONObject().apply {
            put("customer", name)
            put("phone", phone.text.toString().trim())
            put("plate", plateNo)
            put("model", model.text.toString().trim())
            put("mileage", mileage.text.toString().trim())
            put("repair", repair.text.toString().trim())
            put("date", now)
        }
        val array = loadRecords()
        array.put(item)
        prefs.edit().putString("records", array.toString()).apply()

        customer.text.clear()
        phone.text.clear()
        plate.text.clear()
        model.text.clear()
        mileage.text.clear()
        repair.text.clear()
        platePhoto = null
        photoPreview.setImageDrawable(null)
        photoPreview.visibility = android.view.View.GONE
        showRecords()
        Toast.makeText(this, "اطلاعات خودرو ثبت شد", Toast.LENGTH_SHORT).show()
    }

    private fun loadRecords(): JSONArray = try {
        JSONArray(prefs.getString("records", "[]"))
    } catch (_: Exception) { JSONArray() }

    private fun showRecords() {
        if (!::records.isInitialized) return
        records.removeAllViews()
        val array = loadRecords()
        if (array.length() == 0) {
            records.addView(TextView(this).apply {
                text = "هنوز خودرویی ثبت نشده است"
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
            }, lp())
            return
        }
        for (i in array.length() - 1 downTo 0) {
            val item = array.optJSONObject(i) ?: continue
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(12, 10, 12, 10)
                setBackgroundColor(Color.rgb(38, 38, 38))
            }
            card.addView(TextView(this).apply {
                text = "مشتری: ${item.optString("customer")}\nموبایل: ${item.optString("phone")}\nپلاک: ${item.optString("plate")}\nخودرو: ${item.optString("model")}\nکارکرد: ${item.optString("mileage")} کیلومتر\nتعمیرات: ${item.optString("repair")}\nتاریخ پذیرش: ${item.optString("date")}"
                setTextColor(Color.WHITE)
                textSize = 14f
            }, lp())
            card.addView(Button(this).apply {
                text = "ارسال پیامک پذیرش"
                setOnClickListener { composeSmsFor(item) }
            }, lp())
            card.addView(Button(this).apply {
                text = "حذف سابقه"
                setOnClickListener { deleteRecord(i) }
            }, lp())
            records.addView(card, lp().apply { setMargins(0, 0, 0, 12) })
        }
    }

    private fun composeIntakeSms() {
        val number = phone.text.toString().trim()
        if (number.isEmpty()) {
            Toast.makeText(this, "ابتدا شماره موبایل مشتری را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }
        val msg = "مشتری گرامی ${customer.text}، خودروی شما در تعمیرگاه پارس پژو پذیرش شد. با تشکر - مصطفی عارفی"
        openSms(number, msg)
    }

    private fun composeSmsFor(item: JSONObject) {
        val number = item.optString("phone")
        if (number.isBlank()) {
            Toast.makeText(this, "برای این سابقه شماره موبایل ثبت نشده است", Toast.LENGTH_SHORT).show()
            return
        }
        val msg = "مشتری گرامی ${item.optString("customer")}، خودروی شما با پلاک ${item.optString("plate")} در تعمیرگاه پارس پژو پذیرش شد. با تشکر - مصطفی عارفی"
        openSms(number, msg)
    }

    private fun composeAdSms(kind: String) {
        val number = phone.text.toString().trim()
        if (number.isEmpty()) {
            Toast.makeText(this, "شماره موبایل مشتری را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }
        val msg = "مشتری گرامی، خدمات سرویس و تعمیر خودروهای $kind در تعمیرگاه پارس پژو ارائه می‌شود. در صورت تمایل برای دریافت پیام‌های بعدی، با ما در تماس باشید. برای لغو دریافت پیام‌ها پاسخ ندهید و با تعمیرگاه تماس بگیرید."
        openSms(number, msg)
    }

    private fun openSms(number: String, message: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(number)}")
            putExtra("sms_body", message)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "برنامه پیامک در دسترس نیست", Toast.LENGTH_SHORT).show()
        }
    }

    private fun deleteRecord(index: Int) {
        val old = loadRecords()
        val fresh = JSONArray()
        for (i in 0 until old.length()) if (i != index) fresh.put(old.getJSONObject(i))
        prefs.edit().putString("records", fresh.toString()).apply()
        showRecords()
    }

    companion object { private const val REQUEST_PHOTO = 701 }
}
