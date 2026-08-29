package com.example.lifeinpoints.data.sync

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class SyncPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        private val LAST_SYNC_TIME =
            stringPreferencesKey("last_sync_time")
    }

    suspend fun getLastSyncTime(): String? {
        return dataStore.data.first()[LAST_SYNC_TIME]
    }

    suspend fun setLastSyncTime(value: String) {
        dataStore.edit {
            it[LAST_SYNC_TIME] = value
        }
    }

    suspend fun clearLastSyncTime() {
        dataStore.edit {
            it.remove(LAST_SYNC_TIME)
        }
    }
}