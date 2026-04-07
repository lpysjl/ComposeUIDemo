package com.example.mydemo.recognition

import android.graphics.Bitmap

/** 物体识别接口。可由 ML Kit / 云端 AI 等不同后端实现。 */
interface ImageRecognizer {
    suspend fun recognize(bitmap: Bitmap): RecognitionResult?
}
