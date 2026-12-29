package com.gh0stb0i.ghostlog.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.example.textguard.data.TextDatabase
import com.example.textguard.data.TextSnapshot

/**
 * Accessibility service that listens for text change events from editable
 * fields (EditText and other input controls) across all applications.  When
 * the user types new content, the service stores a snapshot containing the
 * text, application package, readable app name, timestamp and character
 * count.  A simple debounce mechanism prevents excessive writes: snapshots
 * are saved at most every 5 seconds per app or whenever the text changes
 * significantly.
 */
class TextMonitoringService : AccessibilityService() {

    // Coroutine scope tied to the lifecycle of the service.  Using a
    // SupervisorJob allows children coroutines to fail independently without
    // cancelling the entire scope.
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    // Cache the last saved text and timestamp for each package.  Used to
    // implement a simple debounce so that we do not flood the database
    // with updates on every key press.
    private val lastSavedMap: MutableMap<String, Pair<String, Long>> = mutableMapOf()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return

        // The source node describes the view that generated the event.  We
        // require the node to be editable or of class EditText to avoid
        // capturing unintended text changes.
        val source: AccessibilityNodeInfo = event.source ?: return
        val className = source.className?.toString() ?: return
        val isEditable = source.isEditable || className.contains("EditText", ignoreCase = true)
        if (!isEditable) return

        // The event may contain multiple CharSequences; join them into one
        // string.  Many input methods produce an empty string as the first
        // element, so filter blank entries.
        val textSequences = event.text ?: return
        val text = textSequences.joinToString(separator = "").trim()
        if (text.isBlank()) return

        val packageName = event.packageName?.toString() ?: return
        val now = System.currentTimeMillis()
        val last = lastSavedMap[packageName]

        // Determine whether this snapshot should be saved.  We save when
        // there is no previous entry, when the text has changed and at least
        // 5 seconds have passed since the last save, or unconditionally
        // after 10 seconds to capture extended edits.
        val shouldSave = when {
            last == null -> true
            last.first != text && now - last.second >= 5000L -> true
            now - (last.second) >= 10000L -> true
            else -> false
        }
        if (!shouldSave) return

        // Update the cache so subsequent events can be debounced.
        lastSavedMap[packageName] = text to now

        // Resolve the human‑readable application name.  If the package
        // manager cannot find an entry (unlikely), fall back to the
        // package name itself.
        val pm = applicationContext.packageManager
        val appName: String = try {
            val appInfo = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(appInfo).toString()
        } catch (e: Exception) {
            packageName
        }

        // Build the snapshot object.  Character count is computed from the
        // captured text length.
        val snapshot = TextSnapshot(
            textContent = text,
            appPackageName = packageName,
            appName = appName,
            timestamp = now,
            characterCount = text.length
        )

        // Insert the snapshot in a background coroutine.
        serviceScope.launch(Dispatchers.IO) {
            val dao = TextDatabase.getInstance(applicationContext).textSnapshotDao()
            dao.insert(snapshot)
        }
    }

    override fun onInterrupt() {
        // Called when the system wants to interrupt the feedback this
        // service is providing.  We have no ongoing speech or haptics to
        // interrupt, so this method is intentionally empty.
    }

    override fun onDestroy() {
        // Cancel any running coroutines when the service is destroyed to
        // prevent memory leaks.
        serviceScope.cancel()
        super.onDestroy()
    }
}