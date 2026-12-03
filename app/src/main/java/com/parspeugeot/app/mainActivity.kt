
package com.parspeugeot.app

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private val cameraCode = 101
    private val gold = Color.rgb(212, 175, 55)
    private val black = Color.rgb(15, 15, 15)

    private lateinit var root: LinearLayout
    private lateinit var customerInput: EditText
    private lateinit var phoneInput: EditText
    private lateinit var plateInput: EditText
    private lateinit var modelInput: EditText
    private lateinit var mileageInput: EditText
    private lateinit var repairInput: EditText
    private lateinit var vehicleSpinner: Spinner
    private lateinit var repairSpinner: Spinner

    private var photoFileName: String? = null

    private val prefs by lazy {
        getSharedPreferences("pars_peugeot_data", MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showForm()
    }

    private fun showForm() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 24, 22, 24)
            setBackgroundColor(black)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        val title = TextView(this).apply {
            text = "تعمیرگاه پارس پژو"
            textSize = 27f
            setTextColor(gold)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 8)
        }
        root.addView(title)

        addText("مدیریت: مصطفی عارفی", 16f, gold)
        addText("ثبت اطلاعات خودرو و تعمیرات", 15f, Color.WHITE)

        customerInput = addInput("نام مشتری")
        phoneInput = addInput("شماره موبایل مشتری")
        plateInput = addInput("شماره پلاک خودرو")

        addText("نوع خودرو", 15f, gold)
        vehicleSpinner = addSpinner(listOf("ایرانی", "خارجی"))

        modelInput = addInput("مدل خودرو؛ مثال: پژو ۲۰۶")
        mileageInput = addInput("کیلومتر خودرو")

        addText("نوع تعمیر", 15f, gold)
        repairSpinner = addSpinner(
            listOf(
                "موتور",
                "گیربکس",
                "جلوبندی",
                "برق خودرو",
                "ترمز",
                "سرویس دوره‌ای",
                "سایر"
            )
        )

        repairInput = addInput("شرح تعمیرات و توضیحات")

        makeButton("📷 عکس گرفتن از پلاک و خودرو") {
            takePhoto()
        }

        makeButton("ذخیره پرونده خودرو") {
            saveRecord()
        }

        makeButton("ارسال پیامک پذیرش خودرو") {
            sendIntakeSms()
        }

        makeButton("مشاهده بایگانی پرونده‌ها") {
            showArchive()
        }

        makeButton("صفحه اینستاگرام تعمیرگاه") {
            openInstagram()
        }

        setContentView(scroll)
    }

    private fun addText(
        value: String,
        size: Float,
        color: Int
    ) {
        val text = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }
        root.addView(text)
    }

    private fun addInput(hintText: String): EditText {
        val edit = EditText(this).apply {
            hint = hintText
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(12, 8, 12, 8)
            setSingleLine(false)
        }

        root.addView(
            edit,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 5, 0, 8)
            }
        )
        return edit
    }

    private fun addSpinner(items: List<String>): Spinner {
        val spinner = Spinner(this)
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items
        )
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spinner.adapter = adapter
        root.addView(spinner)
        return spinner
    }

    private fun makeButton(
        text: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            this.text = text
            textSize = 15f
            setTextColor(Color.BLACK)
            setBackgroundColor(gold)
            setOnClickListener { action() }
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 9, 0, 9)
            }
        )
    }

    private fun takePhoto() {
        try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

            if (intent.resolveActivity(packageManager) != null) {
                startActivityForResult(intent, cameraCode)
            } else {
                toast("برنامه دوربین روی گوشی پیدا نشد")
            }
        } catch (e: Exception) {
            toast("باز کردن دوربین ممکن نشد: ${e.localizedMessage}")
        }
    }

    @Deprecated("Deprecated in Android, kept for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == cameraCode && resultCode == RESULT_OK) {
            try {
                val bitmap = data?.extras?.get("data") as? Bitmap

                if (bitmap == null) {
                    toast("عکس دریافت نشد؛ دوباره امتحان کنید")
                    return
                }

                val fileName =
                    "pars_photo_${System.currentTimeMillis()}.jpg"

                val file = File(filesDir, fileName)

                FileOutputStream(file).use { output ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
                }

                photoFileName = fileName
                toast("عکس در پرونده موقت آماده ذخیره است")

            } catch (e: Exception) {
                toast("ذخیره عکس انجام نشد")
            }
        }
    }

    private fun saveRecord() {
        val customer = customerInput.text.toString().trim()
        val phone = phoneInput.text.toString().trim()
        val plate = plateInput.text.toString().trim()
        val vehicleType = vehicleSpinner.selectedItem.toString()
        val model = modelInput.text.toString().trim()
        val mileage = mileageInput.text.toString().trim()
        val repairType = repairSpinner.selectedItem.toString()
        val repair = repairInput.text.toString().trim()

        if (customer.isEmpty() || plate.isEmpty()) {
            toast("نام مشتری و پلاک خودرو را وارد کنید")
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
            put("vehicleType", vehicleType)
            put("model", model)
            put("mileage", mileage)
            put("repairType", repairType)
            put("repair", repair)
            put("date", date)
            put("photo", photoFileName ?: "")
        }

        val records = getRecords()
        records.put(record)

        prefs.edit()
            .putString("records", records.toString())
            .apply()

        photoFileName = null
        toast("پرونده با موفقیت ذخیره شد")
        showForm()
    }

    private fun getRecords(): JSONArray {
        return try {
            JSONArray(prefs.getString("records", "[]"))
        } catch (e: Exception) {
            JSONArray()
        }
    }

    private fun showArchive() {
        val scroll = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(black)
        }

        val title = TextView(this).apply {
            text = "بایگانی تعمیرگاه پارس پژو"
            textSize = 23f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        layout.addView(title)

        val records = getRecords()

        if (records.length() == 0) {
            addArchiveText(layout, "هنوز پرونده‌ای ثبت نشده است")
        }

        for (i in records.length() - 1 downTo 0) {
            val record = records.optJSONObject(i) ?: continue

            val details = """
                مشتری: ${record.optString("customer")}
                تلفن: ${record.optString("phone")}
                پلاک: ${record.optString("plate")}
                نوع خودرو: ${record.optString("vehicleType")}
                مدل: ${record.optString("model")}
                کیلومتر: ${record.optString("mileage")}
                نوع تعمیر: ${record.optString("repairType")}
                شرح تعمیر: ${record.optString("repair")}
                تاریخ پذیرش: ${record.optString("date")}
            """.trimIndent()

            addArchiveText(layout, details)

            val photoName = record.optString("photo")
            if (photoName.isNotEmpty()) {
                val photoFile = File(filesDir, photoName)
                if (photoFile.exists()) {
                    val image = ImageView(this).apply {
                        setImageBitmap(BitmapFactory.decodeFile(photoFile.absolutePath))
                        adjustViewBounds = true
                    }
                    layout.addView(image)
                }
            }

            val deleteButton = Button(this).apply {
                text = "حذف این پرونده"
                setOnClickListener {
                    deleteRecord(i)
                    showArchive()
                }
            }
            layout.addView(deleteButton)

            val separator = View(this).apply {
                setBackgroundColor(gold)
            }
            layout.addView(
                separator,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    2
                ).apply {
                    setMargins(0, 15, 0, 15)
                }
            )
        }

        val back = Button(this).apply {
            text = "بازگشت به صفحه اصلی"
            setOnClickListener { showForm() }
        }
        layout.addView(back)

        scroll.addView(layout)
        setContentView(scroll)
    }

    private fun addArchiveText(
        layout: LinearLayout,
        value: String
    ) {
        val text = TextView(this).apply {
            text = value
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(5, 12, 5, 12)
        }
        layout.addView(text)
    }

    private fun deleteRecord(index: Int) {
        val records = getRecords()
        val record = records.optJSONObject(index)

        val photoName = record?.optString("photo") ?: ""
        if (photoName.isNotEmpty()) {
            File(filesDir, photoName).delete()
        }

        val updated = JSONArray()
        for (i in 0 until records.length()) {
            if (i != index) {
                updated.put(records.getJSONObject(i))
            }
        }

        prefs.edit()
            .putString("records", updated.toString())
            .apply()

        toast("پرونده حذف شد")
    }

    private fun sendIntakeSms() {
        val phone = phoneInput.text.toString().trim()

        if (phone.isEmpty()) {
            toast("شماره موبایل مشتری را وارد کنید")
            return
        }

        val message = """
            مشتری گرامی،
            خودروی شما در تعمیرگاه پارس پژو پذیرش شد.
            نام مشتری: ${customerInput.text}
            پلاک: ${plateInput.text}
            نوع خودرو: ${vehicleSpinner.selectedItem}
            مدل خودرو: ${modelInput.text}
            نوع تعمیر: ${repairSpinner.selectedItem}
            کیلومتر: ${mileageInput.text}

            مدیریت: مصطفی عارفی
            اینستاگرام:
            https://www.instagram.com/mostafaarefi06?avpt=YTV6eWF1a2VkeWZj
        """.trimIndent()

        try {
            val intent = Intent(
                Intent.ACTION_SENDTO,
                Uri.parse("smsto:${Uri.encode(phone)}")
            )
            intent.putExtra("sms_body", message)
            startActivity(intent)
        } catch (e: Exception) {
            toast("برنامه پیامک در دسترس نیست")
        }
    }

    private fun openInstagram() {
        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.instagram.com/mostafaarefi06?avpt=YTV6eWF1a2VkeWZj")
            )
            startActivity(intent)
        } catch (e: Exception) {
            toast("باز کردن اینستاگرام ممکن نشد")
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}
