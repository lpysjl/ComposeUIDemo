package com.example.mydemo.recognition

import android.graphics.Bitmap

/**
 * 云端 AI 识别（Gemini / Claude Vision 等）实现的占位。
 *
 * 接入步骤（TODO）：
 *  1. 在 BuildConfig / local.properties 注入 API Key。
 *  2. 将 Bitmap 压缩 + Base64 编码后调用对应 Vision API。
 *  3. 在 prompt 中要求模型同时返回物品名称、类别、推荐保质期天数（JSON）。
 *  4. 解析后构造 RecognitionResult；suggestedShelfLifeDays 用模型给的天数。
 *
 * 当前实现始终返回 null，调用方将自动回退到 [MlKitImageRecognizer] + 本地映射表。
 */
class CloudImageRecognizer : ImageRecognizer {
    override suspend fun recognize(bitmap: Bitmap): RecognitionResult? = null
}
