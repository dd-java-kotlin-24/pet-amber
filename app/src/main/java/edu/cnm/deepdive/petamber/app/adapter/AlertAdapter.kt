package edu.cnm.deepdive.petamber.app.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.ItemAlertBinding
import edu.cnm.deepdive.petamber.app.model.AlertStatus
import edu.cnm.deepdive.petamber.app.model.AlertUiModel

class AlertAdapter(private val onAlertClick: (AlertUiModel) -> Unit) :
    ListAdapter<AlertUiModel, AlertAdapter.ViewHolder>(DIFF_CALLBACK) {

    private var compactMode: Boolean = false

    fun setCompactMode(compact: Boolean) {
        if (compactMode != compact) {
            compactMode = compact
            notifyItemRangeChanged(0, itemCount)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemAlertBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemAlertBinding) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onAlertClick(getItem(position))
                }
            }
        }

        fun bind(item: AlertUiModel) {
            val density = binding.root.resources.displayMetrics.density
            val paddingPx = ((if (compactMode) 8 else 12) * density).toInt()
            binding.cardContent.setPadding(paddingPx, paddingPx, paddingPx, paddingPx)

            val photoSizePx = ((if (compactMode) 48 else 72) * density).toInt()
            val photoParams = binding.petPhoto.layoutParams
            if (photoParams.width != photoSizePx || photoParams.height != photoSizePx) {
                photoParams.width = photoSizePx
                photoParams.height = photoSizePx
                binding.petPhoto.layoutParams = photoParams
            }

            binding.colorMarkings.visibility = if (compactMode) View.GONE else View.VISIBLE
            binding.lastSeenAddress.visibility = if (compactMode) View.GONE else View.VISIBLE

            binding.petName.text = item.petName
            binding.speciesBreed.text = listOfNotNull(item.species, item.breed?.takeIf { it.isNotBlank() }).joinToString(" • ")
            binding.colorMarkings.text = item.colorMarkings
            binding.lastSeenAddress.text = item.lastSeenAddress ?: "${item.lastSeenLatitude}, ${item.lastSeenLongitude}"
            binding.lastSeenTimestamp.text = item.lastSeenTimestamp
            binding.statusBadge.text = item.status.name
            val (bgRes, fgRes) = when (item.status) {
                AlertStatus.ACTIVE_SEARCH -> R.color.status_active_search_bg to R.color.status_active_search
                AlertStatus.REUNITED -> R.color.status_reunited_bg to R.color.status_reunited
                AlertStatus.CLOSED -> R.color.status_closed_bg to R.color.status_closed
            }
            binding.statusBadge.chipBackgroundColor = ContextCompat.getColorStateList(binding.root.context, bgRes)
            binding.statusBadge.setTextColor(ContextCompat.getColor(binding.root.context, fgRes))
            val uri = item.photoUrl?.takeIf { it.startsWith("content://") || it.startsWith("file://") }
            if (uri != null) {
                runCatching { binding.petPhoto.setImageURI(Uri.parse(uri)) }
                    .onFailure { binding.petPhoto.setImageResource(R.drawable.ic_pets) }
            } else {
                binding.petPhoto.setImageResource(R.drawable.ic_pets)
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<AlertUiModel>() {
            override fun areItemsTheSame(oldItem: AlertUiModel, newItem: AlertUiModel): Boolean {
                return oldItem.externalKey == newItem.externalKey
            }

            override fun areContentsTheSame(oldItem: AlertUiModel, newItem: AlertUiModel): Boolean {
                return oldItem == newItem
            }
        }
    }
}