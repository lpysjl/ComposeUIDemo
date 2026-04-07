package com.example.mydemo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "items")
data class Item(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nickname: String,
    /** 购入日期，epoch day（自 1970-01-01 起的天数）。 */
    val purchaseDate: Long,
    /** 保质期天数。 */
    val shelfLifeDays: Int,
    /** 图片本地路径，可空。 */
    val imagePath: String? = null,
    /** ML Kit / 云端识别得到的原始标签，便于后续优化推荐。 */
    val recognizedLabel: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)
