package shaale.vikas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import shaale.vikas.R
import shaale.vikas.databinding.ItemNeedBinding
import shaale.vikas.models.Need

class NeedsAdapter(private val onNeedClicked: (Need) -> Unit) :
    ListAdapter<Need, NeedsAdapter.NeedViewHolder>(NeedDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NeedViewHolder {
        val binding = ItemNeedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NeedViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NeedViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NeedViewHolder(private val binding: ItemNeedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(need: Need) {
            binding.titleTextView.text = if (need.title.isNotBlank()) need.title else "Untitled Need"
            binding.descTextView.text = if (need.description.isNotBlank()) need.description else "No description available."
            binding.costTextView.text = "Goal: ₹${need.costEstimate.toInt()}"
            
            var progress = 0
            if (need.costEstimate > 0) {
                progress = ((need.pledgedAmount / need.costEstimate) * 100).toInt()
            } else if (need.pledgedAmount > 0) {
                progress = 100 // Fully funded/overfunded if no cost is set but has pledges
            }
            
            val displayProgress = if (progress > 100) 100 else progress
            binding.progressIndicator.progress = displayProgress
            binding.progressPercentageTextView.text = "$progress%"
            binding.progressTextView.text = "Raised ₹${need.pledgedAmount.toInt()} of ₹${need.costEstimate.toInt()}"

            if (need.imageUrl.isNotBlank()) {
                // Reset padding, tint, background to show actual image
                binding.needImageView.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                binding.needImageView.setBackgroundResource(0)
                binding.needImageView.scaleX = 1f
                binding.needImageView.scaleY = 1f
                binding.needImageView.clearColorFilter()
                
                Glide.with(binding.root.context)
                    .load(need.imageUrl.trim())
                    .centerCrop()
                    .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                        override fun onLoadFailed(e: com.bumptech.glide.load.engine.GlideException?, model: Any?, target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>, isFirstResource: Boolean): Boolean {
                            android.util.Log.e("GLIDE_ERROR", "Adapter load failed for URL: ${need.imageUrl}", e)
                            return false
                        }
                        override fun onResourceReady(resource: android.graphics.drawable.Drawable, model: Any, target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?, dataSource: com.bumptech.glide.load.DataSource, isFirstResource: Boolean): Boolean {
                            return false
                        }
                    })
                    .into(binding.needImageView)
            } else {
                // Show placeholder styling
                binding.needImageView.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                binding.needImageView.setBackgroundColor(android.graphics.Color.parseColor("#E5E7EB"))
                binding.needImageView.scaleX = 0.5f
                binding.needImageView.scaleY = 0.5f
                binding.needImageView.setColorFilter(android.graphics.Color.parseColor("#9CA3AF"))
                binding.needImageView.setImageResource(android.R.drawable.ic_menu_gallery)
            }

            binding.root.setOnClickListener { onNeedClicked(need) }
        }
    }

    class NeedDiffCallback : DiffUtil.ItemCallback<Need>() {
        override fun areItemsTheSame(oldItem: Need, newItem: Need): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Need, newItem: Need): Boolean = oldItem == newItem
    }
}
