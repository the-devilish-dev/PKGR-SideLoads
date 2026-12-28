package com.gh0stb0i.ghostlog.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.textguard.R
import com.example.textguard.data.TextSnapshot
import com.example.textguard.databinding.ItemSnapshotBinding
import java.text.DateFormat
import java.util.Date

/**
 * RecyclerView adapter for displaying captured text snapshots.  Uses
 * ListAdapter with DiffUtil to efficiently update the list when new
 * entries arrive.  Each row shows the app icon, app name, a preview
 * of the captured text, and the timestamp.  A copy button allows
 * copying the full text to the clipboard.
 */
class SnapshotAdapter(private val context: Context) :
    ListAdapter<TextSnapshot, SnapshotAdapter.SnapshotViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SnapshotViewHolder {
        val binding = ItemSnapshotBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SnapshotViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SnapshotViewHolder, position: Int) {
        val snapshot = getItem(position)
        holder.bind(snapshot)
    }

    inner class SnapshotViewHolder(private val binding: ItemSnapshotBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TextSnapshot) {
            // Load app icon.  Use package manager to resolve the application
            // icon; fall back to a default icon if resolution fails.
            val pm = context.packageManager
            val icon: Drawable = try {
                val appInfo = pm.getApplicationInfo(item.appPackageName, 0)
                pm.getApplicationIcon(appInfo)
            } catch (e: Exception) {
                context.getDrawable(R.mipmap.ic_launcher)!!
            }
            binding.appIcon.setImageDrawable(icon)

            // Set the app name and timestamp.  Format the timestamp using
            // locale-aware date/time representation.  Limit preview to
            // the first 100 characters as specified.
            binding.appName.text = item.appName
            val formattedDate = DateFormat.getDateTimeInstance().format(Date(item.timestamp))
            binding.timestamp.text = formattedDate
            val preview = if (item.textContent.length > 100) {
                item.textContent.substring(0, 100) + "…"
            } else {
                item.textContent
            }
            binding.preview.text = preview

            // Copy button action.  Copy the full text to the clipboard and
            // display a toast for feedback.
            binding.copyButton.setOnClickListener {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("text", item.textContent)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, context.getString(R.string.copied_to_clipboard), Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<TextSnapshot>() {
        override fun areItemsTheSame(oldItem: TextSnapshot, newItem: TextSnapshot): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TextSnapshot, newItem: TextSnapshot): Boolean {
            return oldItem == newItem
        }
    }
}