package com.vandatgsts.roombuilder.core.data.local

import android.content.Context
import androidx.core.content.edit

class UserDataManager(private val context: Context) {
    private val prefs = context.getSharedPreferences("room_builder_user_data", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_COINS = "user_coins"
        private const val KEY_UNLOCKED_ITEMS = "unlocked_item_ids"
        private const val KEY_LAST_CLAIM = "last_claim_timestamp"
    }

    // Lấy số coins hiện tại, mặc định tặng 500 coins cho người mới chơi
    fun getCoins(): Int {
        return prefs.getInt(KEY_COINS, 500)
    }

    fun addCoins(amount: Int) {
        val current = getCoins()
        prefs.edit { putInt(KEY_COINS, current + amount) }
    }

    fun spendCoins(amount: Int): Boolean {
        val current = getCoins()
        if (current >= amount) {
            prefs.edit { putInt(KEY_COINS, current - amount) }
            return true
        }
        return false
    }

    // Quản lý các vật phẩm đã mở khóa
    fun getUnlockedItemIds(): Set<String> {
        // Mặc định mở khóa các vật phẩm cơ bản lúc đầu
        val defaultUnlocked = setOf("desk_gaming", "pc_tower", "keyboard_mech", "plant_monstera")
        return prefs.getStringSet(KEY_UNLOCKED_ITEMS, defaultUnlocked) ?: defaultUnlocked
    }

    fun unlockItem(itemId: String): Boolean {
        val unlocked = getUnlockedItemIds().toMutableSet()
        if (unlocked.add(itemId)) {
            prefs.edit { putStringSet(KEY_UNLOCKED_ITEMS, unlocked) }
            return true
        }
        return false
    }

    fun isItemUnlocked(itemId: String): Boolean {
        return getUnlockedItemIds().contains(itemId)
    }

    // Kiểm tra và nhận Daily Reward (nhận 200 coins mỗi ngày)
    fun canClaimDailyReward(): Boolean {
        val lastClaim = prefs.getLong(KEY_LAST_CLAIM, 0L)
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        return (now - lastClaim) >= oneDayMs
    }

    fun claimDailyReward(): Boolean {
        if (canClaimDailyReward()) {
            addCoins(200)
            prefs.edit { putLong(KEY_LAST_CLAIM, System.currentTimeMillis()) }
            return true
        }
        return false
    }
}
