package com.gh0stb0i.ghostlog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Data access object for reading and writing text snapshots from the Room
 * database.  Provides convenience queries to return snapshots from the
 * last 24 hours and to delete older entries.
 */
@Dao
interface TextSnapshotDao {
    /**
     * Insert a new snapshot.  Existing rows with the same id are replaced.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(snapshot: TextSnapshot)

    /**
     * Return all snapshots newer than the provided cutoff time.  The
     * results are ordered by descending timestamp so the most recent
     * entries appear first.
     */
    @Query("SELECT * FROM text_snapshot WHERE timestamp >= :cutoff ORDER BY timestamp DESC")
    fun getRecent(cutoff: Long): Flow<List<TextSnapshot>>

    /**
     * Delete snapshots older than the given cutoff time.  This method is
     * called from a background worker to keep the database size bounded.
     */
    @Query("DELETE FROM text_snapshot WHERE timestamp < :cutoff")
    suspend fun deleteOlderThan(cutoff: Long)

    /**
     * Retrieve snapshots associated with a specific application package.  The
     * list is ordered by descending timestamp.
     */
    @Query("SELECT * FROM text_snapshot WHERE appPackageName = :packageName ORDER BY timestamp DESC")
    fun searchByApp(packageName: String): Flow<List<TextSnapshot>>
}