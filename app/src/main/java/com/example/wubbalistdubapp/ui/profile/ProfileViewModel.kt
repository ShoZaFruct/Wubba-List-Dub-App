package com.example.wubbalistdubapp.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wubbalistdubapp.di.ServiceLocator
import com.example.wubbalistdubapp.domain.model.Profile
import com.example.wubbalistdubapp.domain.repository.ProfileRepository
import com.example.wubbalistdubapp.utils.FileUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repo: ProfileRepository = ServiceLocator.profileRepository
) : ViewModel() {

    private val _profile = MutableStateFlow(
        Profile(
            fullName = "",
            resumeUrl = "",
            avatarUri = "",
            favoritePairTime = ""
        )
    )
    val profile: StateFlow<Profile> = _profile.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            // поправь имена методов, если в интерфейсе другие
            val loaded = repo.get()
            _profile.value = loaded
        }
    }

    fun downloadResume(context: Context) {
        val url = _profile.value.resumeUrl
        if (!url.isNullOrBlank()) {
            FileUtils.enqueueDownloadPdf(context, url)
        }
    }
}
