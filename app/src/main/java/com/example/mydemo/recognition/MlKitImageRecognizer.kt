package com.example.mydemo.recognition

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.tasks.await

/**
 * 基于 ML Kit Image Labeling 的端上识别实现。
 * 仅返回置信度最高的标签，保质期推荐留空交给上层用本地映射表兜底。
 */
class MlKitImageRecognizer : ImageRecognizer {

    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(0.6f)
            .build()
    )

    override suspend fun recognize(bitmap: Bitmap): RecognitionResult? {
        val image = InputImage.fromBitmap(bitmap, 0)
        val labels = labeler.process(image).await()
        val top = labels.maxByOrNull { it.confidence } ?: return null
        return RecognitionResult(
            label = top.text,
            confidence = top.confidence,
            suggestedShelfLifeDays = null,
        )
    }
}
