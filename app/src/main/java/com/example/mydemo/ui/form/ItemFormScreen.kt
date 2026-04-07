package com.example.mydemo.ui.form

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.mydemo.PantryApp
import com.example.mydemo.ui.ImageStorage
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemFormScreen(
    itemId: Long,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val app = context.applicationContext as PantryApp
    val vm: ItemFormViewModel = viewModel(
        key = "form-$itemId",
        factory = ItemFormViewModel.factory(app, itemId),
    )
    val state by vm.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    var pendingCaptureFile by remember { mutableStateOf<File?>(null) }
    val takePicture = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCaptureFile
        if (success && file != null) {
            vm.onPhotoCaptured(file.absolutePath)
        }
        pendingCaptureFile = null
    }

    val cameraPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera(context, takePicture) { pendingCaptureFile = it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (itemId == 0L) "添加物品" else "编辑物品") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (itemId != 0L) {
                        IconButton(onClick = { vm.delete() }) {
                            Icon(Icons.Default.Delete, contentDescription = "删除")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PhotoArea(
                imagePath = state.imagePath,
                recognizing = state.recognizing,
                onCapture = {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        launchCamera(context, takePicture) { pendingCaptureFile = it }
                    } else {
                        cameraPermission.launch(Manifest.permission.CAMERA)
                    }
                },
            )

            state.recognitionMessage?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }

            SuggestableField(
                label = "昵称",
                value = state.nickname,
                isSuggestion = state.nicknameIsSuggestion,
                onValueChange = vm::onNicknameChange,
                keyboardType = KeyboardType.Text,
            )

            PurchaseDateField(
                epochDay = state.purchaseDate,
                onChange = vm::onPurchaseDateChange,
            )

            SuggestableField(
                label = "保质期（天）",
                value = state.shelfLifeDays.toString(),
                isSuggestion = state.shelfLifeIsSuggestion,
                onValueChange = { v -> vm.onShelfLifeChange(v.toIntOrNull() ?: 0) },
                keyboardType = KeyboardType.Number,
            )

            Button(
                onClick = { vm.save() },
                modifier = Modifier.fillMaxWidth(),
                enabled = state.nickname.isNotBlank() && state.shelfLifeDays > 0,
            ) { Text("保存") }
        }
    }
}

@Composable
private fun PhotoArea(
    imagePath: String?,
    recognizing: Boolean,
    onCapture: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (imagePath != null && File(imagePath).exists()) {
            AsyncImage(
                model = File(imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (imagePath == null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(48.dp))
                Text("点击拍照识别", color = MaterialTheme.colorScheme.outline)
            }
        }
        if (recognizing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
        }
        OutlinedButton(
            onClick = onCapture,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null)
            Text(if (imagePath == null) "拍照" else "重拍", modifier = Modifier.padding(start = 6.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SuggestableField(
    label: String,
    value: String,
    isSuggestion: Boolean,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        supportingText = {
            if (isSuggestion) Text("推荐值，可修改", color = MaterialTheme.colorScheme.outline)
        },
        colors = if (isSuggestion) {
            TextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.outline,
                unfocusedTextColor = MaterialTheme.colorScheme.outline,
            )
        } else TextFieldDefaults.colors(),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PurchaseDateField(epochDay: Long, onChange: (Long) -> Unit) {
    val date = LocalDate.ofEpochDay(epochDay)
    var showPicker by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = date.format(DATE_FMT),
        onValueChange = {},
        readOnly = true,
        label = { Text("购入日期") },
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            OutlinedButton(onClick = { showPicker = true }) { Text("选择") }
        },
    )
    if (showPicker) {
        val datePickerState = androidx.compose.material3.rememberDatePickerState(
            initialSelectedDateMillis = epochDay * 86_400_000L
        )
        androidx.compose.material3.DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onChange(it / 86_400_000L)
                    }
                    showPicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showPicker = false }) { Text("取消") }
            },
        ) {
            androidx.compose.material3.DatePicker(state = datePickerState)
        }
    }
}

private val DATE_FMT: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

private fun launchCamera(
    context: android.content.Context,
    launcher: androidx.activity.result.ActivityResultLauncher<Uri>,
    onFile: (File) -> Unit,
) {
    val (file, uri) = ImageStorage.createCaptureFile(context)
    onFile(file)
    launcher.launch(uri)
}
