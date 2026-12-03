text =) {("plate")}
                کارکرد: ${item.optString("mileage")}
                تعمیر: ${item.optString("repairType")}
                تاریخ: ${item.optString("date")} - ساعت: ${item.optString("time")}
                توضیحات: ${item.optString("details")}
            """.trimIndent()
            addText(summary, 15, 0xFFFFFFFF.toInt())

            val photoPath = item.optString("photo")
            if (photoPath.isNotBlank()) {
                val imageFile = File(photoPath)
                if (imageFile.exists()) {
                    val image = ImageView(this).apply {
                        setImageBitmap
