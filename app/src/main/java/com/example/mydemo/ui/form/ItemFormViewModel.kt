package com.example.mydemo.ui.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mydemo.PantryApp
import com.example.mydemo.data.Item
import com.example.mydemo.data.ItemRepository
import com.example.mydemo.data.ShelfLifeMap
import com.example.mydemo.recognition.RecognitionService
import com.example.mydemo.ui.ImageStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ItemFormUiState(
    val id: Long = 0,
    val nickname: String = "",
    val purchaseDate: Long = LocalDate.now().toEpochDay(),
    val shelfLifeDays: Int = ShelfLifeMap.DEFAULT_DAYS,
    val imagePath: String? = null,
    val recognizedLabel: String? = null,
    /** 标记建议字段尚未被用户编辑，UI 据此显示灰色推荐值。 */
    val nicknameIsSuggestion: Boolean = false,
    val shelfLifeIsSuggestion: Boolean = false,
    val recognizing: Boolean = false,
    val recognitionMessage: String? = null,
    val saved: Boolean = false,
)

class ItemFormViewModel(
    private val repo: ItemRepository,
    private val recognition: RecognitionService,
    private val itemId: Long,
) : ViewModel() {

    private val _state = MutableStateFlow(ItemFormUiState())
    val state: StateFlow<ItemFormUiState> = _state.asStateFlow()

    init {
        if (itemId > 0) {
            viewModelScope.launch {
                repo.getById(itemId)?.let { item ->
                    _state.value = ItemFormUiState(
                        id = item.id,
                        nickname = item.nickname,
                        purchaseDate = item.purchaseDate,
                        shelfLifeDays = item.shelfLifeDays,
                        imagePath = item.imagePath,
                        recognizedLabel = item.recognizedLabel,
                    )
                }
            }
        }
    }

    fun onNicknameChange(value: String) {
        _state.update { it.copy(nickname = value, nicknameIsSuggestion = false) }
    }

    fun onShelfLifeChange(value: Int) {
        _state.update { it.copy(shelfLifeDays = value, shelfLifeIsSuggestion = false) }
    }

    fun onPurchaseDateChange(epochDay: Long) {
        _state.update { it.copy(purchaseDate = epochDay) }
    }

    fun onPhotoCaptured(path: String) {
        _state.update { it.copy(imagePath = path, recognizing = true, recognitionMessage = null) }
        viewModelScope.launch {
            val bmp = ImageStorage.decodeForRecognition(path)
            if (bmp == null) {
                _state.update { it.copy(recognizing = false, recognitionMessage = "图片解析失败") }
                return@launch
            }
            val suggestion = recognition.suggest(bmp)
            if (suggestion == null) {
                _state.update {
                    it.copy(recognizing = false, recognitionMessage = "未识别到物品，请手动填写")
                }
                return@launch
            }
            _state.update { current ->
                current.copy(
                    nickname = if (current.nickname.isBlank() || current.nicknameIsSuggestion) suggestion.label else current.nickname,
                    nicknameIsSuggestion = current.nickname.isBlank() || current.nicknameIsSuggestion,
                    shelfLifeDays = if (current.shelfLifeIsSuggestion || current.id == 0L) suggestion.shelfLifeDays else current.shelfLifeDays,
                    shelfLifeIsSuggestion = true,
                    recognizedLabel = suggestion.label,
                    recognizing = false,
                    recognitionMessage = when (suggestion.source) {
                        RecognitionService.Suggestion.Source.CLOUD -> "云端识别：${suggestion.label}"
                        RecognitionService.Suggestion.Source.LOCAL_MAP -> "识别：${suggestion.label}（保质期来自本地表）"
                        RecognitionService.Suggestion.Source.DEFAULT -> "识别：${suggestion.label}（无匹配，使用默认 ${ShelfLifeMap.DEFAULT_DAYS} 天）"
                    },
                )
            }
        }
    }

    fun save() {
        val s = _state.value
        if (s.nickname.isBlank()) return
        viewModelScope.launch {
            repo.upsert(
                Item(
                    id = s.id,
                    nickname = s.nickname.trim(),
                    purchaseDate = s.purchaseDate,
                    shelfLifeDays = s.shelfLifeDays.coerceAtLeast(1),
                    imagePath = s.imagePath,
                    recognizedLabel = s.recognizedLabel,
                )
            )
            _state.update { it.copy(saved = true) }
        }
    }

    fun delete() {
        val s = _state.value
        if (s.id == 0L) return
        viewModelScope.launch {
            repo.getById(s.id)?.let { repo.delete(it) }
            _state.update { it.copy(saved = true) }
        }
    }

    companion object {
        fun factory(app: PantryApp, itemId: Long): ViewModelProvider.Factory = viewModelFactory {
            initializer { ItemFormViewModel(app.itemRepository, app.recognitionService, itemId) }
        }
    }
}
