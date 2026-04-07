package com.example.mydemo.recognition

import android.graphics.Bitmap
import com.example.mydemo.data.ShelfLifeMap

/**
 * 识别 + 保质期推荐的统一入口。
 * 优先使用云端识别（带保质期）；若云端不可用或没有保质期，则用 ML Kit 识别 +
 * 本地映射表兜底。
 */
class RecognitionService(
    private val cloud: ImageRecognizer = CloudImageRecognizer(),
    private val onDevice: ImageRecognizer = MlKitImageRecognizer(),
) {

    /** 最终给 UI 的建议值。 */
    data class Suggestion(
        val label: String,
        val shelfLifeDays: Int,
        val source: Source,
    ) {
        enum class Source { CLOUD, LOCAL_MAP, DEFAULT }
    }

    suspend fun suggest(bitmap: Bitmap): Suggestion? {
        val cloudResult = runCatching { cloud.recognize(bitmap) }.getOrNull()
        if (cloudResult != null) {
            val days = cloudResult.suggestedShelfLifeDays
            if (days != null) {
                return Suggestion(cloudResult.label, days, Suggestion.Source.CLOUD)
            }
            return Suggestion(
                label = cloudResult.label,
                shelfLifeDays = ShelfLifeMap.lookup(cloudResult.label),
                source = Suggestion.Source.LOCAL_MAP,
            )
        }
        val local = runCatching { onDevice.recognize(bitmap) }.getOrNull() ?: return null
        val days = ShelfLifeMap.lookup(local.label)
        return Suggestion(
            label = local.label,
            shelfLifeDays = days,
            source = if (days == ShelfLifeMap.DEFAULT_DAYS) Suggestion.Source.DEFAULT
            else Suggestion.Source.LOCAL_MAP,
        )
    }
}
