package com.example.lifeinpoints.Settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeinpoints.core.ui.theme.ThemeType
import com.example.lifeinpoints.data.outbox.SyncStatus
import com.example.lifeinpoints.data.outbox.SyncStatusRepository
import com.example.lifeinpoints.data.remote.auth.AuthRepository
import com.example.lifeinpoints.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repo: SettingsRepository,
    private val authRepository: AuthRepository,
    syncStatusRepository: SyncStatusRepository
) : ViewModel() {

    private val _manualSyncState = MutableStateFlow(ManualSyncState())
    val manualSyncState: StateFlow<ManualSyncState> = _manualSyncState.asStateFlow()

    val syncStatus = syncStatusRepository.observeSyncStatus()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            SyncStatus.NotLoggedIn
        )

    val currentTheme: StateFlow<ThemeType> = repo.currentTheme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ThemeType.SYSTEM
    )

    val gameModeEnabled: StateFlow<Boolean> = repo.gameModeEnabled.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val isLoggedIn: StateFlow<Boolean> = authRepository.currentUser
        .map { it != null }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun setTheme(theme: ThemeType) {
        viewModelScope.launch { repo.updateTheme(theme) }
    }

    fun toggleGameMode() {
        viewModelScope.launch {
            repo.updateGameMode(!gameModeEnabled.value)
        }
    }

    fun logout() {
        authRepository.logout()
    }

    fun syncNow() {
        viewModelScope.launch {
            syncCloud(showError = true)
        }
    }

    fun syncOnAppOpen() {
        if (!isLoggedIn.value || manualSyncState.value.isSyncing) {
            return
        }
        viewModelScope.launch {
            syncCloud(showError = false)
        }
    }

    private suspend fun syncCloud(showError: Boolean) {
        _manualSyncState.update { it.copy(isSyncing = true, error = null) }
        try {
            authRepository.syncCloud()
            _manualSyncState.update { it.copy(isSyncing = false, error = null) }
        } catch (e: Exception) {
            Log.e("SettingsViewModel", "Cloud sync failed", e)
            _manualSyncState.update {
                it.copy(
                    isSyncing = false,
                    error = if (showError) e.message else null
                )
            }
        }
    }
}

data class ManualSyncState(
    val isSyncing: Boolean = false,
    val error: String? = null
)
