package com.vandatgsts.roombuilder.core.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import com.vandatgsts.roombuilder.core.asset.AssetUrlResolver
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.PlacedItem
import com.vandatgsts.roombuilder.core.model.RoomScene
import com.vandatgsts.roombuilder.core.model.RoomWorld
import java.io.File
import java.io.FileOutputStream

class SceneExporter(private val context: Context) {

    fun exportToPng(scene: RoomScene, catalogItems: List<DecorItem>): File? {
        val width = RoomWorld.EXPORT_WIDTH_PIXELS.toInt()
        val height = RoomWorld.EXPORT_HEIGHT_PIXELS.toInt()

        // 1. Tạo Bitmap trống với kích thước hệ tọa độ thế giới (W = 1000, H = 1600)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 2. Vẽ nền Cozy Floor (màu gỗ ấm áp tương tự như trên UI canvas)
        canvas.drawColor(android.graphics.Color.parseColor("#DDB892"))

        // 3. Sắp xếp items theo Layer và zIndex để đảm bảo draw order chính xác
        val sortedItems = scene.placedItems.sortedWith(
            compareBy<PlacedItem> { it.layer.ordinal }
                .thenBy { it.zIndex }
        )

        // 4. Vẽ từng vật phẩm lên Canvas thế giới
        sortedItems.forEach { placedItem ->
            val catalogItem = catalogItems.find { it.id == placedItem.itemId }
            if (catalogItem != null) {
                try {
                    val imageUrl = AssetUrlResolver.resolveAssetUrl(context, catalogItem.imagePath, catalogItem.category)
                    var itemBitmap: Bitmap? = null

                    try {
                        if (imageUrl.startsWith("file:///android_asset/")) {
                            val relativeAssetPath = imageUrl.substringAfter("file:///android_asset/")
                            context.assets.open(relativeAssetPath).use { inputStream ->
                                itemBitmap = BitmapFactory.decodeStream(inputStream)
                            }
                        } else if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                            // Tải ảnh từ internet với timeout để an toàn
                            val connection = java.net.URL(imageUrl).openConnection() as java.net.HttpURLConnection
                            connection.connectTimeout = 5000
                            connection.readTimeout = 5000
                            connection.inputStream.use { inputStream ->
                                itemBitmap = BitmapFactory.decodeStream(inputStream)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }

                    if (itemBitmap != null) {
                        val targetWidth = catalogItem.defaultWidth * placedItem.scale
                        val targetHeight = catalogItem.defaultHeight * placedItem.scale

                        val left = placedItem.x - (catalogItem.anchorX * targetWidth)
                        val top = placedItem.y - (catalogItem.anchorY * targetHeight)

                        val srcRect = Rect(0, 0, itemBitmap!!.width, itemBitmap!!.height)
                        val destRect = RectF(left, top, left + targetWidth, top + targetHeight)

                        canvas.drawBitmap(itemBitmap!!, srcRect, destRect, paint)
                        itemBitmap!!.recycle()
                    } else {
                        // Fallback: Vẽ hình khối màu cozy kèm chữ nếu chưa có asset PNG và tải remote thất bại
                        val targetWidth = catalogItem.defaultWidth * placedItem.scale
                        val targetHeight = catalogItem.defaultHeight * placedItem.scale
                        val left = placedItem.x - (catalogItem.anchorX * targetWidth)
                        val top = placedItem.y - (catalogItem.anchorY * targetHeight)

                        val rectPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = when (catalogItem.category) {
                                ItemCategory.DESK -> android.graphics.Color.parseColor("#8B5A2B")
                                ItemCategory.CHAIR -> android.graphics.Color.parseColor("#E07A5F")
                                ItemCategory.MONITOR -> android.graphics.Color.parseColor("#3D5A80")
                                ItemCategory.KEYBOARD -> android.graphics.Color.parseColor("#E9C46A")
                                ItemCategory.PC -> android.graphics.Color.parseColor("#457B9D")
                                ItemCategory.LAMP -> android.graphics.Color.parseColor("#F4A261")
                                ItemCategory.PLANT -> android.graphics.Color.parseColor("#52B788")
                                ItemCategory.PET -> android.graphics.Color.parseColor("#F15BB5")
                                ItemCategory.WALL_DECOR -> android.graphics.Color.parseColor("#D62828")
                            }
                            style = Paint.Style.FILL
                        }

                        val destRect = RectF(left, top, left + targetWidth, top + targetHeight)
                        canvas.drawRoundRect(destRect, 12f, 12f, rectPaint)

                        // Vẽ nhãn văn bản tên item ở giữa khối
                        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = android.graphics.Color.WHITE
                            textSize = 20f
                            textAlign = Paint.Align.CENTER
                            isFakeBoldText = true
                        }
                        canvas.drawText(catalogItem.name, destRect.centerX(), destRect.centerY() + 8f, textPaint)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }

        // 5. Lưu Bitmap thành file PNG trong cache của app
        return try {
            val exportDir = File(context.cacheDir, "exports")
            if (!exportDir.exists()) exportDir.mkdirs()
            
            val file = File(exportDir, "room_${scene.id}_${System.currentTimeMillis()}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
