package com.example.mydemo.recognition

/**
 * 物体识别结果。
 *
 * @property label 识别得到的原始标签（英文/中文均可），用于回填昵称与查表。
 * @property confidence 置信度 0..1。
 * @property suggestedShelfLifeDays 来自云端的推荐保质期；为空表示需要走本地兜底。
 */
data class RecognitionResult(
    val label: String,
    val confidence: Float,
    val suggestedShelfLifeDays: Int? = null,
)
