package com.itjima.reminder.ui.permission

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.itjima.reminder.data.SettingsStore
import kotlinx.coroutines.launch

class PermissionViewModel(private val settingsStore: SettingsStore) : ViewModel() {

    fun onOnboardingClosed() {
        viewModelScope.launch { settingsStore.setSeenOnboarding() }
    }
}
