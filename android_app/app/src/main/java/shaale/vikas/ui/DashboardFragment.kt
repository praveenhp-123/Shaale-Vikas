package shaale.vikas.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import shaale.vikas.R
import shaale.vikas.adapters.NeedsAdapter
import shaale.vikas.databinding.FragmentDashboardBinding
import shaale.vikas.models.Need
import shaale.vikas.models.User

class DashboardFragment : Fragment() {
    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private lateinit var adapter: NeedsAdapter
    private var isAdmin = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Force a visible background
        view.setBackgroundColor(android.graphics.Color.WHITE)
        
        setupToolbar()
        checkUserRole()

        adapter = NeedsAdapter { need ->
            val action = DashboardFragmentDirections.actionDashboardFragmentToNeedDetailFragment(need)
            findNavController().navigate(action)
        }

        binding.recyclerViewNeeds.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewNeeds.adapter = adapter

        binding.fabAddNeed.setOnClickListener {
            findNavController().navigate(R.id.action_dashboardFragment_to_addEditNeedFragment)
        }

        loadNeeds()
    }

    private fun setupToolbar() {
        binding.toolbar.title = getString(R.string.needs_dashboard)
        binding.toolbar.inflateMenu(R.menu.dashboard_menu)
        binding.toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_logout -> {
                    auth.signOut()
                    findNavController().navigate(R.id.action_dashboardFragment_to_loginFragment)
                    true
                }
                else -> false
            }
        }
    }

    private fun checkUserRole() {
        val currentUser = auth.currentUser ?: return
        db.collection("users").document(currentUser.uid).get().addOnSuccessListener { doc ->
            val user = doc.toObject(User::class.java)
            if (user?.role == "admin") {
                isAdmin = true
                binding.fabAddNeed.visibility = View.VISIBLE
            }
        }
    }

    private fun loadNeeds() {
        _binding?.progressBar?.visibility = View.VISIBLE
        db.collection("needs")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                _binding?.let { it.progressBar.visibility = View.GONE }
                if (error != null) {
                    context?.let {
                        Toast.makeText(it, "Error loading data", Toast.LENGTH_SHORT).show()
                    }
                    return@addSnapshotListener
                }
                
                val needsList = mutableListOf<Need>()
                snapshot?.documents?.forEach { doc ->
                    try {
                        val need = doc.toObject(Need::class.java)
                        if (need != null) {
                            need.id = doc.id
                            needsList.add(need)
                        }
                    } catch (e: Exception) {
                        // Manual mapping fallback if toObject fails
                        val need = Need(
                            id = doc.id,
                            title = doc.getString("title") ?: "",
                            description = doc.getString("description") ?: "",
                            costEstimate = doc.getDouble("costEstimate") ?: 0.0,
                            pledgedAmount = doc.getDouble("pledgedAmount") ?: 0.0,
                            imageUrl = doc.getString("imageUrl") ?: "",
                            createdAt = when (val t = doc.get("createdAt")) {
                                is Long -> t
                                is Timestamp -> t.toDate().time
                                else -> System.currentTimeMillis()
                            }
                        )
                        needsList.add(need)
                    }
                }
                _binding?.let {
                    adapter.submitList(needsList)
                }
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
