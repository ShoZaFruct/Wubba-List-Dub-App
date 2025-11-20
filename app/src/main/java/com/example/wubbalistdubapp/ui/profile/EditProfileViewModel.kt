package com.example.wubbalistdubapp.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wubbalistdubapp.di.ServiceLocator
import com.example.wubbalistdubapp.domain.model.Profile
import com.example.wubbalistdubapp.notifications.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

data class EditProfileState(
    val fullName: String = "",
    val resumeUrl: String = "",
    val avatarUri: String = "",
    val favoritePairTime: String = "",
    val isTimeValid: Boolean = true,
    val isSaving: Boolean = false
)

class EditProfileViewModel : ViewModel() {

    // Репозиторий из ServiceLocator (DataStore под капотом)
    private val repo = ServiceLocator.profileRepository

    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state

    init {
        // Загружаем профиль при старте
        viewModelScope.launch {
            val profile = repo.get()
            _state.value = EditProfileState(
                fullName = profile.fullName.orEmpty(),
                resumeUrl = profile.resumeUrl.orEmpty(),
                avatarUri = profile.avatarUri.orEmpty(),
                favoritePairTime = profile.favoritePairTime.orEmpty(),
                isTimeValid = profile.favoritePairTime?.let { isValidTime(it) } ?: true
            )
        }
    }

    // -------- изменение полей --------

    fun onNameChange(value: String) {
        _state.value = _state.value.copy(fullName = value)
    }

    fun onResumeChange(value: String) {
        _state.value = _state.value.copy(resumeUrl = value)
    }

    fun onAvatarChange(value: String) {
        _state.value = _state.value.copy(avatarUri = value)
    }

    fun onFavoriteTimeChange(value: String) {
        _state.value = _state.value.copy(
            favoritePairTime = value,
            // Пустое поле считаем «не задано», но валидным
            isTimeValid = value.isBlank() || isValidTime(value)
        )
    }

    // -------- сохранение и уведомление --------

    fun save(onFinished: () -> Unit, context: Context) {
        val current = _state.value

        // Проверяем формат времени
        val timeStr = current.favoritePairTime
        val valid = timeStr.isNotBlank() && isValidTime(timeStr)
        if (!valid) {
            _state.value = current.copy(isTimeValid = false)
            return
        }

        viewModelScope.launch {
            _state.value = current.copy(isSaving = true)

            // Собираем доменную модель
            val profile = Profile(
                fullName = current.fullName.ifBlank { null },
                resumeUrl = current.resumeUrl.ifBlank { null },
                avatarUri = current.avatarUri.ifBlank { null },
                favoritePairTime = timeStr
            )

            // Сохраняем в DataStore
            repo.save(profile)

            // Планируем уведомление
            val time = LocalTime.parse(timeStr, formatter)
            NotificationScheduler.scheduleToday(
                context = context,
                time = time,
                owner = current.fullName.ifBlank { "Студент" }
            )

            _state.value = _state.value.copy(isSaving = false)
            onFinished()
        }
    }

    // -------- утилиты времени --------

    companion object {
        private val formatter: DateTimeFormatter =
            DateTimeFormatter
                .ofPattern("HH:mm")
                .withResolverStyle(ResolverStyle.STRICT)

        fun isValidTime(value: String): Boolean =
            runCatching { LocalTime.parse(value, formatter) }.isSuccess

        fun formatTime(hour: Int, minute: Int): String =
            "%02d:%02d".format(hour, minute)
    }
}
