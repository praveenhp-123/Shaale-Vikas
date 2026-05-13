package shaale.vikas.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import shaale.vikas.R
import shaale.vikas.adapters.DonorAdapter
import shaale.vikas.databinding.FragmentNeedDetailBinding
import shaale.vikas.models.Need
import shaale.vikas.models.Pledge
import shaale.vikas.models.User

class NeedDetailFragment : Fragment() {
    private var _binding: FragmentNeedDetailBinding? = null
    private val binding get() = _binding!!
    private val args: NeedDetailFragmentArgs by navArgs()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var donorAdapter: DonorAdapter
    private var currentNeed: Need? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNeedDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        currentNeed = args.need
        binding.toolbar.title = currentNeed?.title
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        donorAdapter = DonorAdapter()
        binding.donorsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.donorsRecyclerView.adapter = donorAdapter

        updateUI(currentNeed!!)
        listenForNeedUpdates()
        loadDonors()

        binding.pledgeButton.setOnClickListener {
            pledgeSupport()
        }
    }

    private fun updateUI(need: Need) {
        val binding = _binding ?: return
        binding.detailTitleTextView.text = if (need.title.isNotBlank()) need.title else "Untitled Need"
        binding.detailDescTextView.text = if (need.description.isNotBlank()) need.description else "No description available."
        binding.detailCostTextView.text = "Goal: ₹${need.costEstimate.toInt()}"
        
        var progress = 0
        if (need.costEstimate > 0) {
            progress = ((need.pledgedAmount / need.costEstimate) * 100).toInt()
        } else if (need.pledgedAmount > 0) {
            progress = 100 // Fully funded/overfunded if no cost is set but has pledges
        }
        
        val displayProgress = if (progress > 100) 100 else progress
        binding.detailProgressIndicator.progress = displayProgress
        binding.detailProgressPercentageTextView.text = "$progress%"
        binding.detailProgressTextView.text = "Raised ₹${need.pledgedAmount.toInt()} of ₹${need.costEstimate.toInt()}"

        if (need.imageUrl.isNotBlank()) {
            binding.detailImageView.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            binding.detailImageView.setBackgroundResource(0)
            binding.detailImageView.scaleX = 1f
            binding.detailImageView.scaleY = 1f
            binding.detailImageView.clearColorFilter()
            
            Glide.with(this)
                .load(need.imageUrl.trim())
                .centerCrop()
                .listener(object : com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {
                    override fun onLoadFailed(e: com.bumptech.glide.load.engine.GlideException?, model: Any?, target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>, isFirstResource: Boolean): Boolean {
                        android.util.Log.e("GLIDE_ERROR", "Detail load failed for URL: ${need.imageUrl}", e)
                        return false
                    }
                    override fun onResourceReady(resource: android.graphics.drawable.Drawable, model: Any, target: com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable>?, dataSource: com.bumptech.glide.load.DataSource, isFirstResource: Boolean): Boolean {
                        return false
                    }
                })
                .into(binding.detailImageView)
        } else {
            binding.detailImageView.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
            binding.detailImageView.setBackgroundColor(android.graphics.Color.parseColor("#E5E7EB"))
            binding.detailImageView.scaleX = 0.5f
            binding.detailImageView.scaleY = 0.5f
            binding.detailImageView.setColorFilter(android.graphics.Color.parseColor("#9CA3AF"))
            binding.detailImageView.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun listenForNeedUpdates() {
        db.collection("needs").document(args.need.id).addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
            try {
                val updatedNeed = snapshot.toObject(Need::class.java)
                updatedNeed?.id = snapshot.id
                if (updatedNeed != null) {
                    currentNeed = updatedNeed
                    updateUI(updatedNeed)
                }
            } catch (e: Exception) {
                // Manual mapping fallback
                val updatedNeed = Need(
                    id = snapshot.id,
                    title = snapshot.getString("title") ?: "",
                    description = snapshot.getString("description") ?: "",
                    costEstimate = snapshot.getDouble("costEstimate") ?: 0.0,
                    pledgedAmount = snapshot.getDouble("pledgedAmount") ?: 0.0,
                    imageUrl = snapshot.getString("imageUrl") ?: "",
                    createdAt = when (val t = snapshot.get("createdAt")) {
                        is Long -> t
                        is Timestamp -> t.toDate().time
                        else -> System.currentTimeMillis()
                    }
                )
                currentNeed = updatedNeed
                updateUI(updatedNeed)
            }
        }
    }

    private fun loadDonors() {
        db.collection("pledges")
            .whereEqualTo("needId", args.need.id)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val pledges = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        doc.toObject(Pledge::class.java)?.apply { id = doc.id }
                    } catch (e: Exception) {
                        Pledge(
                            id = doc.id,
                            needId = doc.getString("needId") ?: "",
                            userId = doc.getString("userId") ?: "",
                            userName = doc.getString("userName") ?: "",
                            amount = doc.getDouble("amount") ?: 0.0,
                            timestamp = when (val t = doc.get("timestamp")) {
                                is Long -> t
                                is Timestamp -> t.toDate().time
                                else -> System.currentTimeMillis()
                            }
                        )
                    }
                }
                _binding?.let {
                    donorAdapter.submitList(pledges ?: emptyList())
                }
            }
    }

    private fun pledgeSupport() {
        val user = auth.currentUser ?: return
        val fixedPledgeAmount = 500.0

        binding.progressBar.visibility = View.VISIBLE
        binding.pledgeButton.isEnabled = false

        db.collection("users").document(user.uid).get().addOnSuccessListener { doc ->
            val userData = doc.toObject(User::class.java)
            val userName = userData?.name ?: "Anonymous Alumni"

            val pledge = Pledge(
                needId = args.need.id,
                userId = user.uid,
                userName = userName,
                amount = fixedPledgeAmount
            )

            db.collection("pledges").add(pledge).addOnSuccessListener {
                db.collection("needs").document(args.need.id)
                    .update("pledgedAmount", FieldValue.increment(fixedPledgeAmount))
                    .addOnSuccessListener {
                        _binding?.let {
                            it.progressBar.visibility = View.GONE
                            it.pledgeButton.isEnabled = true
                            Toast.makeText(context, "Pledge successful! Thank you.", Toast.LENGTH_SHORT).show()
                        }
                    }
            }.addOnFailureListener {
                _binding?.let {
                    it.progressBar.visibility = View.GONE
                    it.pledgeButton.isEnabled = true
                    Toast.makeText(context, "Pledge failed.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
