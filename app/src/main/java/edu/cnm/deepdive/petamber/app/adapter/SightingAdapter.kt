package edu.cnm.deepdive.petamber.app.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import edu.cnm.deepdive.petamber.app.databinding.ItemSightingBinding
import edu.cnm.deepdive.petamber.app.model.SightingUiModel

class SightingAdapter : ListAdapter<SightingUiModel, SightingAdapter.ViewHolder>(DIFF_CALLBACK) {

    class ViewHolder(private val binding: ItemSightingBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: SightingUiModel) {
            binding.sightingTimestamp.text = item.sightingTimestamp
            binding.sightingDirection.text = item.direction.name
            binding.sightingLocation.text = item.locationDescription ?: "${item.latitude}, ${item.longitude}"
            binding.sightingDirectionNotes.apply {
                text = item.directionNotes.orEmpty()
                visibility = if (item.directionNotes.isNullOrBlank()) View.GONE else View.VISIBLE
            }
            binding.sightingNotes.apply {
                text = item.notes.orEmpty()
                visibility = if (item.notes.isNullOrBlank()) View.GONE else View.VISIBLE
            }
            val uri = item.photoUrl?.takeIf { it.startsWith("content://") || it.startsWith("file://") }
            if (uri != null) {
                binding.sightingPhoto.visibility = View.VISIBLE
                runCatching { binding.sightingPhoto.setImageURI(Uri.parse(uri)) }
                    .onFailure { binding.sightingPhoto.visibility = View.GONE }
            } else {
                binding.sightingPhoto.visibility = View.GONE
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemSightingBinding.inflate(inflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<SightingUiModel>() {
            override fun areItemsTheSame(oldItem: SightingUiModel, newItem: SightingUiModel): Boolean {
                return oldItem.externalKey == newItem.externalKey
            }

            override fun areContentsTheSame(oldItem: SightingUiModel, newItem: SightingUiModel): Boolean {
                return oldItem == newItem
            }
        }
    }
}