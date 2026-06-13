package com.personal.applock.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.personal.applock.AppLockApplication
import com.personal.applock.util.AppInfo
import com.personal.applock.util.AppListLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class HomeUiState(
    val loading: Boolean = true,
    val apps: List<AppInfo> = emptyList(),
    val locked: Set<String> = emptySet(),
    val query: String = "",
    val showLockedOnly: Boolean = false
) {
    val filtered: List<AppInfo>
        get() = apps.filter { app ->
            (query.isBlank() || app.label.contains(query, ignoreCase = true)) &&
                (!showLockedOnly || locked.contains(app.packageName))
        }
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as AppLockApplication).settings

    private val _query = MutableStateFlow("")
    private val _showLockedOnly = MutableStateFlow(false)
    private val _apps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _loading = MutableStateFlow(true)

    val uiState: StateFlow<HomeUiState> =
        combine(_apps, repo.lockedApps, _query, _showLockedOnly, _loading) {
            apps, locked, query, lockedOnly, loading ->
            HomeUiState(loading, apps, locked, query, lockedOnly)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    init { loadApps() }

    private fun loadApps() {
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { AppListLoader.loadApps(getApplication()) }
            _apps.value = list
            _loading.value = false
        }
    }

    fun setQuery(q: String) { _query.value = q }
    fun toggleShowLockedOnly() { _showLockedOnly.value = !_showLockedOnly.value }

    fun setLocked(pkg: String, locked: Boolean) {
        viewModelScope.launch { repo.setLocked(pkg, locked) }
    }
}
