
package com.parspeugeot.app

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val prefs by lazy {
        getSharedPreferences("pars_peugeot_data", MODE_PRIVATE)
    }

    private var pendingPhotoFile: File? = null
    private var savedPhotoPath: String? = null

    private lateinit var customerName: EditText
    private lateinit var phone: EditText
    private lateinit var plate: EditText
    private lateinit var model: EditText
    private lateinit var mileage: EditText
    private lateinit var repairDetails: EditText
    private lateinit var vehicleType: Spinner
    private lateinit var repairType: Spinner
    private lateinit var photoStatus: TextView
    private lateinit var content: LinearLayout

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->

            if (success && pendingPhotoFile?.exists() == true) {
                savedPhotoPath = pendingPhotoFile!!.absolutePath
                photoStatus.text = "عکس خودرو ثبت شد"
            } else {
                pendingPhotoFile?.delete()
                photoStatus.text = "ثبت عکس انجام نشد؛ دوباره تلاش کنید"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showForm()
    }

    private fun showForm() {
        savedPhotoPath = null
        pendingPhotoFile = null

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFF101010.toInt())
        }

        val scroll = ScrollView(this).apply {
            addView(content)
        }

        setContentView(scroll)

        addText("تعمیرگاه پارس پژو", 26, 0xFFFFD700.toInt(), true)
        addText("ثبت پذیرش خودرو", 18, 0xFFFFFFFF.toInt(), true)

        customerName = addInput("نام و نام خانوادگی مشتری")
        phone = addInput(
            "شماره موبایل",
            android.text.InputType.TYPE_CLASS_PHONE
        )

        addText("نوع خودرو", 15, 0xFFFFD700.toInt())
        vehicleType = addSpinner(listOf("ایرانی", "خارجی"))

        plate = addInput("شماره پلاک (دستی وارد کنید)")
        model = addInput("مدل خودرو")

        mileage = addInput(
            "کارکرد خودرو (کیلومتر)",
            android.text.InputType.TYPE_CLASS_NUMBER
        )

        addText("نوع تعمیر", 15, 0xFFFFD700.toInt())
        repairType = addSpinner(
            listOf(
                "تعمیر موتور",
                "جلوبندی",
                "برق خودرو",
                "گیربکس",
                "سرویس دوره‌ای",
                "سایر"
            )
        )

        repairDetails = addInput("شرح تعمیرات و توضیحات")

        val plateHint = TextView(this).apply {
            text = "┌─────┬─────┬─────┬─────┐\n│   پلاک خودرو را دستی وارد کنید   │\n└─────┴─────┴─────┴─────┘"
            setTextColor(0xFFFFD700.toInt())
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        }

        content.addView(plateHint)

        photoStatus = addText(
            "هنوز عکسی ثبت نشده",
            14,
            0xFFFFFFFF.toInt()
        )

        addButton("📷 عکس‌برداری از خودرو / پلاک") {
            openCamera()
        }

        addButton("ثبت پذیرش و آماده‌سازی پیامک") {
            saveRecord()
        }

        addButton("مشاهده بایگانی پذیرش‌ها") {
            showArchive()
        }

        addButton("صفحه اینستاگرام تعمیرگاه") {
            openInstagram()
        }
    }

    private fun addText(
        text: String,
        size: Int,
        color: Int,
        bold: Boolean = false
    ): TextView {

        val v = TextView(this).apply {
            this.text = text
            textSize = size.toFloat()
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)

            if (bold) {
                setTypeface(null, android.graphics.Typeface.BOLD)
            }
        }

        content.addView(v)
        return v
    }

    private fun addInput(
        hintText: String,
        inputType: Int = android.text.InputType.TYPE_CLASS_TEXT
    ): EditText {

        val e = EditText(this).apply {
            hint = hintText
            setHintTextColor(0xFFBBBBBB.toInt())
            setTextColor(0xFFFFFFFF.toInt())
            textSize = 16f
            this.inputType = inputType
            setSingleLine(false)
            setPadding(14, 8, 14, 8)
            setBackgroundColor(0xFF292929.toInt())
        }

        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        lp.setMargins(0, 7, 0, 7)
        content.addView(e, lp)

        return e
    }

    private fun addSpinner(items: List<String>): Spinner {

        val s = Spinner(this)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            items
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        s.adapter = adapter
        content.addView(s)

        return s
    }

    private fun addButton(label: String, action: () -> Unit) {

        val b = Button(this).apply {
            text = label
            setTextColor(0xFF111111.toInt())
            setBackgroundColor(0xFFFFD700.toInt())
            textSize = 15f
            setOnClickListener {
                action()
            }
        }

        val lp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        lp.setMargins(0, 10, 0, 10)
        content.addView(b, lp)
    }

    private fun openCamera() {

        try {
            val dir = File(filesDir, "vehicle_photos")

            if (!dir.exists()) {
                dir.mkdirs()
            }

            val photo = File(
                dir,
                "car_${System.currentTimeMillis()}.jpg"
            )

            pendingPhotoFile = photo

            val uri: Uri = FileProvider.getUriForFile(
                this,
                "$packageName.fileprovider",
                photo
            )

            takePicture.launch(uri)

        } catch (e: Exception) {
            Toast.makeText(
                this,
                "باز کردن دوربین ممکن نشد: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun openInstagram() {

        try {
            val intent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://www.instagram.com/mostafaarefi06?avpt=YTV6eWF1a2VkeWZj")
            )

            startActivity(intent)

        } catch (_: Exception) {
            Toast.makeText(
                this,
                "باز کردن اینستاگرام ممکن نشد",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun persianDate(): String {

        return try {
            val locale = android.icu.util.ULocale(
                "fa_IR@calendar=persian"
            )

            val format = android.icu.text.SimpleDateFormat(
                "yyyy/MM/dd",
                locale
            )

            format.format(Date())

        } catch (_: Exception) {
            SimpleDateFormat(
                "yyyy/MM/dd",
                Locale.getDefault()
            ).format(Date())
        }
    }

    private fun persianTime(): String {
        return SimpleDateFormat(
            "HH:mm",
            Locale("fa", "IR")
        ).format(Date())
    }

    private fun saveRecord() {

        val name = customerName.text.toString().trim()
        val mobile = phone.text.toString().trim()

        if (name.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(
                this,
                "نام مشتری و شماره موبایل را وارد کنید",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val date = persianDate()
        val time = persianTime()

        val record = JSONObject().apply {
            put("id", System.currentTimeMillis().toString())
            put("name", name)
            put("phone", mobile)
            put("vehicleType", vehicleType.selectedItem.toString())
            put("plate", plate.text.toString())
            put("model", model.text.toString())
            put("mileage", mileage.text.toString())
            put("repairType", repairType.selectedItem.toString())
            put("details", repairDetails.text.toString())
            put("date", date)
            put("time", time)
            put("photo", savedPhotoPath ?: "")
        }

        val records = readRecords()
        records.put(record)

        prefs.edit()
            .putString("records", records.toString())
            .apply()

        val message =
            "مشتری گرامی $name، خودروی شما در تاریخ $date، ساعت $time در تعمیرگاه پارس پژو پذیرش شد.\n" +
            "https://www.instagram.com/mostafaarefi06?avpt=YTV6eWF1a2VkeWZj"

        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:${Uri.encode(mobile)}")
            putExtra("sms_body", message)
        }

        try {
            startActivity(smsIntent)
        } catch (_: Exception) {
            Toast.makeText(
                this,
                "برنامه پیامک در دسترس نیست؛ پذیرش ذخیره شد",
                Toast.LENGTH_LONG
            ).show()
        }

        showForm()
    }

    private fun readRecords(): JSONArray {

        return try {
            JSONArray(
                prefs.getString("records", "[]")
            )
        } catch (_: Exception) {
            JSONArray()
        }
    }

    private fun showArchive() {

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            setBackgroundColor(0xFF101010.toInt())
        }

        setContentView(
            ScrollView(this).apply {
                addView(content)
            }
        )

        addText(
            "بایگانی پذیرش‌ها",
            24,
            0xFFFFD700.toInt(),
            true
        )

        addButton("بازگشت به فرم ثبت پذیرش") {
            showForm()
        }

        val records = readRecords()

        if (records.length() == 0) {
            addText(
                "هنوز پذیرشی ثبت نشده است",
                16,
                0xFFFFFFFF.toInt()
            )
        }

        for (i in records.length() - 1 downTo 0) {

            val item = records.optJSONObject(i) ?: continue

            val summary = """
                مشتری: ${item.optString("name")}
                موبایل: ${item.optString("phone")}
                نوع خودرو: ${item.optString("vehicleType")}
                مدل: ${item.optString("model")}
                پلاک: ${item.optString("plate")}
                کارکرد: ${item.optString("mileage")}
                تعمیر: ${item.optString("repairType")}
                تاریخ: ${item.optString("date")} - ساعت: ${item.optString("time")}
                توضیحات: ${item.optString("details")}
            """.trimIndent()

            addText(
                summary,
                15,
                0xFFFFFFFF.toInt()
            )

            val photoPath = item.optString("photo")

            if (photoPath.isNotBlank()) {

                val imageFile = File(photoPath)

                if (imageFile.exists()) {

                    val bitmap = BitmapFactory.decodeFile(
                        imageFile.absolutePath
                    )

                    if (bitmap != null) {
                        val image = ImageView(this).apply {
                            setImageBitmap(bitmap)
                            adjustViewBounds = true
                            scaleType = ImageView.ScaleType.FIT_CENTER
                        }

                        val imageParams = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            300
                        )

                        imageParams.setMargins(0, 8, 0, 8)
                        content.addView(image, imageParams)
                    }
                }
            }

            addButton("حذف این پذیرش") {

                val builder = android.app.AlertDialog.Builder(this)

                builder.setTitle("حذف پذیرش")
                builder.setMessage(
                    "آیا از حذف این پذیرش مطمئن هستید؟"
                )

                builder.setNegativeButton("انصراف", null)

                builder.setPositiveButton("حذف") { _, _ ->

                    val photo = item.optString("photo")

                    if (photo.isNotBlank()) {
                        File(photo).delete()
                    }

                    records.remove(i)

                    prefs.edit()
                        .putString("records", records.toString())
                        .apply()

                    showArchive()
                }

                builder.show()
            }

            val separator = View(this).apply {
                setBackgroundColor(0xFFFFD700.toInt())
            }

            val separatorParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                2
            )

            separatorParams.setMargins(0, 16, 0, 16)
            content.addView(separator, separatorParams)
        }
    }
}
