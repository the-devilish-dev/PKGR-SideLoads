package com.gh0stb0i.ghostlog.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.textguard.R
import com.example.textguard.databinding.ActivitySettingsBinding
import com.example.textguard.service.TextMonitoringService

/**
 * Settings screen allowing the user to manage the accessibility service,
 * clear the snapshot history, and view basic information about the app.
 * Toggling the service switch opens the system accessibility settings
 * where the user can enable or disable TextGuard manually.  Clearing
 * history invokes the ViewModel to delete old snapshots immediately.
 */
class SettingsActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: TextViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configure toolbar back navigation
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)

        // Initialise the service switch state
        binding.serviceSwitch.isChecked = isServiceEnabled(this, TextMonitoringService::class.java)
        binding.serviceSwitch.setOnCheckedChangeListener { _, isChecked ->
            // Open the system accessibility settings.  The user must
            // manually enable or disable the service.  After returning to
            // this activity, update the switch state accordingly.
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // Clear history button
        binding.clearHistoryButton.setOnClickListener {
            viewModel.clearHistory()
            Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show()
        }

        // About text: display version name
        val versionName = packageManager.getPackageInfo(packageName, 0).versionName
        binding.aboutText.text = getString(R.string.about_text, versionName)
    }

    override fun onResume() {
        super.onResume()
        // Refresh the switch state in case the user toggled the service
        binding.serviceSwitch.isChecked = isServiceEnabled(this, TextMonitoringService::class.java)
    }

    /**
     * Helper to determine whether the accessibility service is currently
     * enabled.  See MainActivity for details.
     */
    private fun isServiceEnabled(context: Context, serviceClass: Class<*>): Boolean {
        val expectedComponent = "${context.packageName}/${serviceClass.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.split(":").any { it.equals(expectedComponent, ignoreCase = true) }
    }

    // Handle toolbar back button
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}