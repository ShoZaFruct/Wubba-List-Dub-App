package com.example.wubbalistdubapp.ui.profile

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.wubbalistdubapp.notifications.NotificationUtils
import com.example.wubbalistdubapp.ui.components.Avatar
import com.example.wubbalistdubapp.utils.FileUtils
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun EditProfileRoute(
    onBack: () -> Unit,
    vm: EditProfileViewModel = viewModel()
) {
    val state by vm.state.collectAsState()
    val ctx = LocalContext.current

    EditProfileScreen(
        fullName = state.fullName,
        resumeUrl = state.resumeUrl,
        avatarUri = state.avatarUri,
        favoritePairTime = state.favoritePairTime,
        isTimeValid = state.isTimeValid,
        onBack = onBack,
        onNameChange = { vm.onNameChange(it) },
        onResumeChange = { vm.onResumeChange(it) },
        onAvatarChange = { vm.onAvatarChange(it) },
        onFavoriteTimeChange = { vm.onFavoriteTimeChange(it) },
        onSave = { vm.save(onFinished = onBack, context = ctx) }
    )
}

@Composable
fun EditProfileScreen(
    fullName: String,
    resumeUrl: String,
    avatarUri: String,
    favoritePairTime: String,
    isTimeValid: Boolean,
    onBack: () -> Unit,
    onNameChange: (String) -> Unit,
    onResumeChange: (String) -> Unit,
    onAvatarChange: (String) -> Unit,
    onFavoriteTimeChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val ctx = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Канал уведомлений
    LaunchedEffect(Unit) { NotificationUtils.ensureChannel(ctx) }

    // --- POST_NOTIFICATIONS (Android 13+) ---
    if (Build.VERSION.SDK_INT >= 33) {
        val notifPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { /* ничего не делаем, это просто запрос */ }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(
                    ctx,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // ---- Разрешение на медиа при входе ----
    val storagePermission =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

    var askedOnce by remember { mutableStateOf(false) }
    val storagePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) onBack()
    }

    LaunchedEffect(Unit) {
        if (!askedOnce) {
            askedOnce = true
            val granted = ContextCompat.checkSelfPermission(ctx, storagePermission) ==
                    PackageManager.PERMISSION_GRANTED
            if (!granted) storagePermissionLauncher.launch(storagePermission)
        }
    }

    // ---- Галерея ----
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            val persisted = FileUtils.persistImageFromUri(ctx, it)
            onAvatarChange(persisted.toString())
        }
    }

    val openDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val persisted = FileUtils.persistImageFromUri(ctx, it)
            onAvatarChange(persisted.toString())
        }
    }

    fun pickFromGallery() {
        if (Build.VERSION.SDK_INT >= 33) {
            photoPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        } else {
            openDocument.launch(arrayOf("image/*"))
        }
    }

    // ---- Камера ----
    var pendingCameraUri by remember { mutableStateOf(Uri.EMPTY) }

    val takePicture = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && pendingCameraUri != Uri.EMPTY) {
            onAvatarChange(pendingCameraUri.toString())
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val dest = FileUtils.createImageUriInAppStorage(ctx)
            pendingCameraUri = dest
            takePicture.launch(dest)
        } else {
            scope.launch { snackbarHostState.showSnackbar("Доступ к камере отклонён") }
        }
    }

    fun captureFromCamera() {
        val granted = ContextCompat.checkSelfPermission(
            ctx,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            val dest = FileUtils.createImageUriInAppStorage(ctx)
            pendingCameraUri = dest
            takePicture.launch(dest)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // ---- Диалог выбора источника фото ----
    var showPicker by remember { mutableStateOf(false) }

    // ---- Диалог времени ----
    fun openTimePicker() {
        val cal = Calendar.getInstance()

        val (h0, m0) =
            favoritePairTime.takeIf { EditProfileViewModel.isValidTime(it) }
                ?.split(":")
                ?.map { it.toInt() }
                ?.let { it[0] to it[1] }
                ?: (cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE))

        val dlg = TimePickerDialog(
            ctx,
            { _, h, m ->
                onFavoriteTimeChange(EditProfileViewModel.formatTime(h, m))
            },
            h0,
            m0,
            true
        )
        dlg.show()
    }

    Scaffold(
        topBar = {
            Surface(tonalElevation = 2.dp, shadowElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                    TextButton(
                        onClick = onSave,
                        enabled = favoritePairTime.isBlank() ||
                                EditProfileViewModel.isValidTime(favoritePairTime)
                    ) {
                        Text("Готово")
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { inner ->
        Column(
            Modifier
                .padding(inner)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Avatar(
                uri = avatarUri,
                size = 120.dp,
                onClick = { showPicker = true }
            )

            OutlinedTextField(
                value = fullName,
                onValueChange = onNameChange,
                label = { Text("Имя") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = resumeUrl,
                onValueChange = onResumeChange,
                label = { Text("Ссылка") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = favoritePairTime,
                onValueChange = { onFavoriteTimeChange(it) },
                label = { Text("Время любимой пары") },
                placeholder = { Text("HH:mm") },
                isError = !isTimeValid,
                trailingIcon = {
                    IconButton(onClick = { openTimePicker() }) {
                        Icon(
                            imageVector = Icons.Outlined.Schedule,
                            contentDescription = "Выбрать время"
                        )
                    }
                },
                supportingText = {
                    if (!isTimeValid) {
                        Text(
                            text = "Некорректный формат времени",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Выбрать изображение") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            showPicker = false
                            pickFromGallery()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Галерея")
                    }
                    Button(
                        onClick = {
                            showPicker = false
                            captureFromCamera()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Камера")
                    }
                    OutlinedButton(
                        enabled = avatarUri.isNotBlank(),
                        onClick = {
                            showPicker = false
                            FileUtils.deleteAvatarByUri(ctx, avatarUri)
                            onAvatarChange("")
                            scope.launch {
                                snackbarHostState.showSnackbar("Аватар удалён")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Удалить аватар")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}
