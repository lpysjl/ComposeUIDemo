package com.example.mydemo

import android.app.Application
import com.example.mydemo.data.AppDatabase
import com.example.mydemo.data.ItemRepository
import com.example.mydemo.notification.ExpiryCheckWorker
import com.example.mydemo.notification.NotificationHelper
import com.example.mydemo.recognition.RecognitionService
import com.example.mydemo.settings.SettingsRepository

/** 应用入口，承担手动 DI（无框架）。 */
class PantryApp : Application() {

    val itemRepository: ItemRepository by lazy {
        ItemRepository(AppDatabase.get(this).itemDao())
    }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val recognitionService: RecognitionService by lazy { RecognitionService() }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannel(this)
        ExpiryCheckWorker.schedule(this)
    }
}
