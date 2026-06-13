package com.personal.applock.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.applock.AppLockApplication
import com.personal.applock.data.AutoLockMode
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SettingsUiState(
    val fingerprintEnabled: Boolean = true,
    val autoLockMode: AutoLockMode = AutoLockMode.IMMEDIATELY,
    val lockNewApps: Boolean = false
)

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as AppLockApplication).settings

    val uiState: StateFlow<SettingsUiState> =
        combine(repo.fingerprintEnabled, repo.autoLockMode, repo.lockNewApps) { fp, mode, lockNew ->
            SettingsUiState(fp, mode, lockNew)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    fun setFingerprint(enabled: Boolean) = viewModelScope.launch { repo.setFingerprint(enabled) }
    fun setAutoLock(mode: AutoLockMode) = viewModelScope.launch { repo.setAutoLockMode(mode) }
    fun setLockNewApps(enabled: Boolean) = viewModelScope.launch { repo.setLockNewApps(enabled) }
}
