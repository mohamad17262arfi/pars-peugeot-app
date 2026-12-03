
package com.parspeugeot.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val gold = Color.rgb(212, 175, 55)
    private val black = Color.rgb(15, 15, 15)
    private val prefsName = "pars_peugeot_records"
    private val cameraCode = 1001

    private lateinit var root: LinearLayout
    private lateinit var customer: EditText
    private lateinit var phone: EditText
    private lateinit var plate: EditText
    private lateinit var model: EditText
    private lateinit var mileage: EditText
    private lateinit var repair: EditText
    private lateinit var adsConsent: CheckBox
    private lateinit var photoStatus: TextView

    private var photoFile: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildScreen()
    }

    private fun buildScreen() {
        val scroll = ScrollView(this)
        scroll.setBackgroundColor(black)

        root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setPadding(20, 20, 20, 30)
        root.setBackgroundColor(black)
        scroll.addView(root)

        val title = TextView(this)
        title.text = "تعمیرگاه پارس پژو"
        title.textSize = 27f
        title.setTextColor(gold)
        title.gravity = Gravity.CENTER
        title.setPadding(5, 15, 5, 5)
        root.addView(title)

        val manager = TextView(this)
        manager.text = "مدیریت: مصطفی عارفی"
        manager.textSize = 16f
        manager.setTextColor(Color.WHITE)
        manager.gravity = Gravity.CENTER
        manager.setPadding(5, 5, 5, 20)
        root.addView(manager)

        customer = field("نام مشتری")
        phone = field("شماره موبایل")
        plate = field("شماره پلاک")
        model = field("مدل خودرو")
        mileage = field("کارکرد خودرو (کیلومتر)")
        repair = field("شرح تعمیرات")

        photoStatus = TextView(this)
        photoStatus.text = "هنوز عکسی انتخاب نشده است"
        photoStatus.setTextColor(gold)
        photoStatus.textSize = 15f
        photoStatus.setPadding(5, 12, 5, 12)
        root.addView(photoStatus)

        addButton("📷 گرفتن عکس پلاک") {
            takePhoto()
        }

        adsConsent = CheckBox(this)
        adsConsent.text = "مشتری با دریافت پیام تبلیغاتی موافقت کرده است"
        adsConsent.setTextColor(Color.WHITE)
        adsConsent.buttonTintList =
            android.content.res.ColorStateList.valueOf(gold)
        root.addView(adsConsent)

        addButton("ذخیره پرونده خودرو") {
            saveRecord()
        }

        addButton("پیامک پذیرش خودرو") {
            sendIntakeSms()
        }

        addButton("پیام تبلیغاتی") {
            sendAdSms()
        }

        addButton("نمایش بایگانی خودروها") {
            showRecords()
        }

        addButton("صفحه اینستاگرام تعمیرگاه") {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.instagram.com/mostafaarefi06/")
            )
            startActivity(intent)
        }

        setContentView(scroll)
    }

    private fun field(hintText: String): EditText {
        val edit = EditText(this)
        edit.hint = hintText
        edit.textSize = 16f
        edit.setTextColor(Color.WHITE)
        edit.setHintTextColor(Color.LTGRAY)
        edit.setSingleLine(false)
        edit.setPadding(15, 12, 15, 12)
        edit.backgroundTintList =
            android.content.res.ColorStateList.valueOf(gold)

        root.addView(edit)
        return edit
    }

    private fun addButton(
        text: String,
        action: () -> Unit
    ) {
        val button = Button(this)
        button.text = text
        button.textSize = 16f
        button.setTextColor(Color.BLACK)
        button.setBackgroundColor(gold)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        params.setMargins(0, 9, 0, 9)
        root.addView(button, params)
        button.setOnClickListener { action() }
    }

    private fun takePhoto() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            startActivityForResult(intent, cameraCode)
        } else {
            Toast.makeText(this, "دوربین در دسترس نیست", Toast.LENGTH_LONG).show()
        }
    }

    @Deprecated("Legacy camera result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == cameraCode && resultCode == RESULT_OK) {
            val bitmap = data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                try {
                    val fileName = "plate_${System.currentTimeMillis()}.jpg"
                    val file = File(filesDir, fileName)
                    FileOutputStream(file).use {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it)
                    }
                    photoFile = fileName
                    photoStatus.text = "عکس پلاک ذخیره شد ✓"
                    Toast.makeText(this, "عکس آماده بایگانی است", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "ذخیره عکس انجام نشد", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun saveRecord() {
        val name = customer.text.toString().trim()
        val number = phone.text.toString().trim()
        val plateNumber = plate.text.toString().trim()

        if (name.isEmpty() || plateNumber.isEmpty()) {
            Toast.makeText(
                this,
                "نام مشتری و شماره پلاک را وارد کنید",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val record = JSONObject()
        record.put("id", System.currentTimeMillis().toString())
        record.put("customer", name)
        record.put("phone", number)
        record.put("plate", plateNumber)
        record.put("model", model.text.toString())
        record.put("mileage", mileage.text.toString())
        record.put("repair", repair.text.toString())
        record.put(
            "date",
            SimpleDateFormat("yyyy/MM/dd - HH:mm", Locale.getDefault()).format(Date())
        )
        record.put("photo", photoFile)

        val records = loadRecords()
        records.put(record)

        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString("records", records.toString())
            .apply()

        Toast.makeText(this, "پرونده ذخیره شد", Toast.LENGTH_LONG).show()
        showRecords()
    }

    private fun loadRecords(): JSONArray {
        val saved = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .getString("records", "[]")

        return try {
            JSONArray(saved)
        } catch (e: Exception) {
            JSONArray()
        }
    }

    private fun showRecords() {
        root.removeAllViews()

        val title = TextView(this)
        title.text = "بایگانی خودروها"
        title.textSize = 24f
        title.setTextColor(gold)
        title.gravity = Gravity.CENTER
        title.setPadding(5, 15, 5, 20)
        root.addView(title)

        addButton("بازگشت به فرم ثبت") {
            buildScreen()
        }

        val records = loadRecords()

        for (i in records.length() - 1 downTo 0) {
            val record = records.optJSONObject(i) ?: continue

            val card = LinearLayout(this)
            card.orientation = LinearLayout.VERTICAL
            card.setPadding(12, 12, 12, 12)
            card.setBackgroundColor(Color.rgb(35, 35, 35))

            val info = TextView(this)
            info.setTextColor(Color.WHITE)
            info.textSize = 15f
            info.text =
                "مشتری: ${record.optString("customer")}\n" +
                "تلفن: ${record.optString("phone")}\n" +
                "پلاک: ${record.optString("plate")}\n" +
                "خودرو: ${record.optString("model")}\n" +
                "کارکرد: ${record.optString("mileage")}\n" +
                "تعمیرات: ${record.optString("repair")}\n" +
                "تاریخ: ${record.optString("date")}\n" +
                "عکس پلاک: ${if (record.optString("photo").isNotEmpty()) "ذخیره شده" else "ندارد"}"

            card.addView(info)

            val photoName = record.optString("photo")
            if (photoName.isNotEmpty()) {
                val file = File(filesDir, photoName)
                if (file.exists()) {
                    val image = ImageView(this)
                    val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                    image.setImageBitmap(bitmap)
                    image.adjustViewBounds = true
                    image.maxHeight = 250
                    card.addView(image)
                }
            }

            val delete = Button(this)
            delete.text = "حذف این پرونده"
            delete.setOnClickListener {
                val updated = JSONArray()
                for (j in 0 until records.length()) {
                    val item = records.optJSONObject(j) ?: continue
                    if (j != i) updated.put(item)
                }

                if (photoName.isNotEmpty()) {
                    File(filesDir, photoName).delete()
                }

                getSharedPreferences(prefsName, Context.MODE_PRIVATE)
                    .edit()
                    .putString("records", updated.toString())
                    .apply()

                showRecords()
            }

            card.addView(delete)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 8, 0, 8)
            root.addView(card, params)
        }
    }

    private fun sendIntakeSms() {
        val number = phone.text.toString().trim()
        if (number.isEmpty()) {
            Toast.makeText(this, "شماره موبایل را وارد کنید", Toast.LENGTH_LONG).show()
            return
        }

        val message =
            "مشتری گرامی ${customer.text}، خودروی شما در تعمیرگاه پارس پژو پذیرش شد. با تشکر - مصطفی عارفی"

        openSms(number, message)
    }

    private fun sendAdSms() {
        if (!adsConsent.isChecked) {
            Toast.makeText(
                this,
                "برای پیام تبلیغاتی ابتدا رضایت مشتری را ثبت کنید",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val number = phone.text.toString().trim()
        if (number.isEmpty()) {
            Toast.makeText(this, "شماره موبایل را وارد کنید", Toast.LENGTH_LONG).show()
            return
        }

        val message =
            "مشتری گرامی، برای سرویس و تعمیر خودروی خود می‌توانید با تعمیرگاه پارس پژو تماس بگیرید. مصطفی عارفی"

        openSms(number, message)
    }

    private fun openSms(number: String, message: String) {
        try {
            val intent = Intent(
                Intent.ACTION_SENDTO,
                Uri.parse("smsto:${Uri.encode(number)}")
            )
            intent.putExtra("sms_body", message)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "برنامه پیامک پیدا نشد", Toast.LENGTH_LONG).show()
        }
    }
}
