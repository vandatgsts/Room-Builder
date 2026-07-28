package com.vandatgsts.roombuilder.core.asset

import android.content.Context
import com.vandatgsts.roombuilder.core.model.DecorItem
import com.vandatgsts.roombuilder.core.model.ItemCategory
import com.vandatgsts.roombuilder.core.model.LayerType
import com.vandatgsts.roombuilder.core.model.Rarity
import org.json.JSONArray
import java.io.IOException

class AssetCatalogLoader(private val context: Context) {

    fun loadDefaultDecorItems(): List<DecorItem> {
        val items = mutableListOf<DecorItem>()
        try {
            val jsonString = context.assets.open("items/decor_items.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val id = jsonObject.getString("id")
                val name = jsonObject.getString("name")
                
                val category = try {
                    ItemCategory.valueOf(jsonObject.getString("category"))
                } catch (e: Exception) {
                    ItemCategory.DESK
                }

                val layer = try {
                    LayerType.valueOf(jsonObject.getString("layer"))
                } catch (e: Exception) {
                    LayerType.FURNITURE
                }

                val rarity = try {
                    Rarity.valueOf(jsonObject.getString("rarity"))
                } catch (e: Exception) {
                    Rarity.COMMON
                }

                val imagePath = jsonObject.getString("imagePath")
                val defaultWidth = jsonObject.getDouble("defaultWidth").toFloat()
                val defaultHeight = jsonObject.getDouble("defaultHeight").toFloat()
                val anchorX = jsonObject.getDouble("anchorX").toFloat()
                val anchorY = jsonObject.getDouble("anchorY").toFloat()
                val modelPath = jsonObject.optString("modelPath").takeIf { it.isNotBlank() }
                val modelSizeMeters = if (jsonObject.has("modelSizeMeters")) {
                    jsonObject.getDouble("modelSizeMeters").toFloat()
                } else {
                    null
                }
                val modelElevationMeters = jsonObject.optDouble("modelElevationMeters", 0.0).toFloat()
                val modelRotationOffsetDegrees = jsonObject.optDouble("modelRotationOffsetDegrees", 0.0).toFloat()

                items.add(
                    DecorItem(
                        id = id,
                        name = name,
                        category = category,
                        layer = layer,
                        rarity = rarity,
                        imagePath = imagePath,
                        defaultWidth = defaultWidth,
                    defaultHeight = defaultHeight,
                    anchorX = anchorX,
                    anchorY = anchorY,
                    modelPath = modelPath,
                    modelSizeMeters = modelSizeMeters,
                    modelElevationMeters = modelElevationMeters,
                    modelRotationOffsetDegrees = modelRotationOffsetDegrees
                )
                )
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return items
    }
}
