package com.gh0stb0i.ghostlog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents a single text entry captured by the accessibility service.
 * Each snapshot stores the original text, the package and human-readable
 * application name where the text was entered, a timestamp in epoch
 * milliseconds, and the character count for quick metrics.  Entries are
 * automatically pruned after 24 hours by the cleanup worker.
 */
@Entity(tableName = "text_snapshot")
data class TextSnapshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val textContent: String,
    val appPackageName: String,
    val appName: String,
    val timestamp: Long,
    val characterCount: Int
)