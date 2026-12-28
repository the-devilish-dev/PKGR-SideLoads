package com.gh0stb0i.ghostlog.data

import kotlinx.coroutines.flow.Flow

/**
 * Repository layer between the ViewModel and the DAO.  Encapsulates
 * retrieval and mutation operations on snapshots and computes the time
 * cutoff for recent entries (24 hours).  Using a repository makes
 * it easier to unit test business logic without depending on Room.
 */
class TextRepository(private val dao: TextSnapshotDao) {

    private val twentyFourHoursMillis = 24 * 60 * 60 * 1000L

    /**
     * Return a Flow of snapshots from the last 24 hours.  Consumers can
     * collect this flow to update UI when new entries are inserted.
     */
    fun getRecentSnapshots(): Flow<List<TextSnapshot>> {
        val cutoff = System.currentTimeMillis() - twentyFourHoursMillis
        return dao.getRecent(cutoff)
    }

    /**
     * Persist a new snapshot to the database.
     */
    suspend fun insert(snapshot: TextSnapshot) {
        dao.insert(snapshot)
    }

    /**
     * Delete any snapshots older than 24 hours.  This is invoked by a
     * periodic WorkManager job to control database size.
     */
    suspend fun deleteOldEntries() {
        val cutoff = System.currentTimeMillis() - twentyFourHoursMillis
        dao.deleteOlderThan(cutoff)
    }

    /**
     * Retrieve snapshots for a specific app package name.  Can be used to
     * filter the list or implement search functionality.
     */
    fun searchByApp(packageName: String): Flow<List<TextSnapshot>> {
        return dao.searchByApp(packageName)
    }
}