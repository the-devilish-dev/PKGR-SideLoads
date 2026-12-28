package com.gh0stb0i.ghostlog.ui

import android.content.Context
    import android.content.Intent
    import android.os.Bundle
    import android.provider.Settings
    import android.widget.Toast
    import androidx.activity.viewModels
    import androidx.appcompat.app.AppCompatActivity
    import androidx.core.content.ContextCompat
    import androidx.lifecycle.lifecycleScope
    import androidx.recyclerview.widget.DividerItemDecoration
    import androidx.work.ExistingPeriodicWorkPolicy
    import androidx.work.PeriodicWorkRequestBuilder
    import androidx.work.WorkManager
    import com.gh0stb0i.ghostlog.R
    import com.gh0stb0i.ghostlog.databinding.ActivityMainBinding
    import com.gh0stb0i.ghostlog.service.TextMonitoringService
    import com.gh0stb0i.ghostlog.worker.CleanupWorker
    import kotlinx.coroutines.launch
    import java.util.concurrent.TimeUnit

    /**
     * MainActivity displays a scrolling list of text snapshots captured within
     * the last 24 hours.  A floating action button opens the settings
     * screen.  The activity also schedules the periodic cleanup worker on
     * first launch and warns the user if the accessibility service is not
     * enabled.
     */
    class MainActivity : AppCompatActivity() {
        private lateinit var binding: ActivityMainBinding
        private lateinit var adapter: SnapshotAdapter
        private val viewModel: TextViewModel by viewModels()

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            // Initialise RecyclerView with adapter and divider.
            adapter = SnapshotAdapter(this)
            binding.recyclerView.adapter = adapter
            val divider = DividerItemDecoration(this, DividerItemDecoration.VERTICAL)
            divider.setDrawable(ContextCompat.getDrawable(this, R.drawable.divider_vertical)!!)
            binding.recyclerView.addItemDecoration(divider)

            // Observe snapshots from the ViewModel and submit to adapter.  Use
            // lifecycleScope to collect LiveData in a lifecycle-aware manner.
            viewModel.snapshots.observe(this) { snapshots ->
                adapter.submitList(snapshots)
            }

            // Set FAB click listener to open the settings activity.
            binding.fab.setOnClickListener {
                val intent = Intent(this, SettingsActivity::class.java)
                startActivity(intent)
            }

            // Enqueue the periodic cleanup worker once.  This ensures stale
            // entries are purged automatically every 24 hours.  Using a
            // unique name prevents duplicate work requests.
            scheduleCleanupWorker()

            // Notify the user if the accessibility service is not enabled.  If
            // disabled, show a toast and provide a quick link to the settings.
            if (!isServiceEnabled(this, TextMonitoringService::class.java)) {
                Toast.makeText(this, getString(R.string.service_not_enabled), Toast.LENGTH_LONG).show()
            }
        }

        /**
         * Schedule a unique periodic work request to run the CleanupWorker
         * once per day.  Existing work is kept to avoid duplicating tasks.
         */
        private fun scheduleCleanupWorker() {
            val workRequest = PeriodicWorkRequestBuilder<CleanupWorker>(24, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "cleanup_work",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        /**
         * Returns true if the specified accessibility service is enabled in
         * system settings.  AccessibilityManager APIs do not expose this
         * directly, so we read the colon-separated list of enabled services
         * from Settings.Secure.
         */
        private fun isServiceEnabled(context: Context, serviceClass: Class<*>): Boolean {
            val expectedComponent = "${context.packageName}/${serviceClass.canonicalName}"
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: return false
            return enabledServices.split(":").any { it.equals(expectedComponent, ignoreCase = true) }
        }
    }