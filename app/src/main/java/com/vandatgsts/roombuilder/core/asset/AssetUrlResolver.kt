package com.vandatgsts.roombuilder.core.asset

import android.content.Context
import com.vandatgsts.roombuilder.core.model.ItemCategory

object AssetUrlResolver {

    // Danh sách các link ảnh Unsplash chất lượng cao tương ứng cho từng loại Category trang trí
    private val CATEGORY_REMOTE_URLS = mapOf(
        ItemCategory.DESK to "https://images.unsplash.com/photo-1618424181497-157f25b6ddd5?w=500&auto=format&fit=crop",
        ItemCategory.CHAIR to "https://images.unsplash.com/photo-1505797149-43b0069ec26b?w=500&auto=format&fit=crop",
        ItemCategory.MONITOR to "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?w=500&auto=format&fit=crop",
        ItemCategory.KEYBOARD to "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=500&auto=format&fit=crop",
        ItemCategory.PC to "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?w=500&auto=format&fit=crop",
        ItemCategory.LAMP to "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=500&auto=format&fit=crop",
        ItemCategory.PLANT to "https://images.unsplash.com/photo-1545241047-6083a3684587?w=500&auto=format&fit=crop",
        ItemCategory.PET to "https://images.unsplash.com/photo-1514888286974-6c03e2ca1dba?w=500&auto=format&fit=crop",
        ItemCategory.WALL_DECOR to "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?w=500&auto=format&fit=crop"
    )

    fun resolveAssetUrl(context: Context, imagePath: String, category: ItemCategory): String {
        val exists = try {
            context.assets.open(imagePath).use { }
            true
        } catch (e: Exception) {
            false
        }

        if (exists) {
            return "file:///android_asset/$imagePath"
        }

        // Tự động tải từ remote URL Unsplash nếu thiếu file local
        return CATEGORY_REMOTE_URLS[category] ?: "https://images.unsplash.com/photo-1618424181497-157f25b6ddd5?w=500"
    }
}
