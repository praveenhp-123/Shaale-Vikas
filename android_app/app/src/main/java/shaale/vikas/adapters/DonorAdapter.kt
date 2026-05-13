package shaale.vikas.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import shaale.vikas.databinding.ItemDonorBinding
import shaale.vikas.models.Pledge
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DonorAdapter : ListAdapter<Pledge, DonorAdapter.DonorViewHolder>(DonorDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonorViewHolder {
        val binding = ItemDonorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DonorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DonorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DonorViewHolder(private val binding: ItemDonorBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(pledge: Pledge) {
            binding.donorNameTextView.text = pledge.userName
            binding.pledgeAmountTextView.text = "+ ₹${pledge.amount.toInt()}"
            
            val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            binding.pledgeDateTextView.text = sdf.format(Date(pledge.timestamp))
        }
    }

    class DonorDiffCallback : DiffUtil.ItemCallback<Pledge>() {
        override fun areItemsTheSame(oldItem: Pledge, newItem: Pledge): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Pledge, newItem: Pledge): Boolean = oldItem == newItem
    }
}
