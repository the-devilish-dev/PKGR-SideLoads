package com.gh0stb0i.ghostlog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.textguard.data.TextDatabase
import com.example.textguard.data.TextRepository
import com.example.textguard.data.TextSnapshot
import kotlinx.coroutines.launch

/**
 * ViewModel exposing snapshots from the last 24 hours and providing
 * operations to insert new snapshots and purge old ones.  The ViewModel
 * survives configuration changes and ensures data is only loaded once.
 */
class TextViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TextRepository
    val snapshots: LiveData<List<TextSnapshot>>

    init {
        val dao = TextDatabase.getInstance(application).textSnapshotDao()
        repository = TextRepository(dao)
        snapshots = repository.getRecentSnapshots().asLiveData()
    }

    /**
     * Launch a coroutine to delete entries older than 24 hours.  This can
     * be invoked from the settings screen when the user clears history.
     */
    fun clearHistory() {
        viewModelScope.launch {
            repository.deleteOldEntries()
        }
    }

    /**
     * Retrieve snapshots for a given package name as LiveData.  Use this
     * method to implement search or filters.
     */
    fun searchByApp(packageName: String): LiveData<List<TextSnapshot>> {
        return repository.searchByApp(packageName).asLiveData()
    }
}