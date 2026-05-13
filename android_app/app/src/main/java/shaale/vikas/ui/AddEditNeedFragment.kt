package shaale.vikas.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import shaale.vikas.databinding.FragmentAddEditNeedBinding
import shaale.vikas.models.Need
import java.util.UUID

class AddEditNeedFragment : Fragment() {
    private var _binding: FragmentAddEditNeedBinding? = null
    private val binding get() = _binding!!
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private var imageUri: Uri? = null

    private val getContent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            binding.uploadImageView.setImageURI(imageUri)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAddEditNeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.toolbar.title = "Add Need"
        binding.toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material)
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            getContent.launch(intent)
        }

        binding.btnSave.setOnClickListener {
            saveNeed()
        }
    }

    private fun saveNeed() {
        val title = binding.etTitle.text.toString().trim()
        val desc = binding.etDescription.text.toString().trim()
        val costStr = binding.etCost.text.toString().trim()

        if (title.isEmpty() || desc.isEmpty() || costStr.isEmpty()) {
            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val cost = costStr.toDoubleOrNull() ?: 0.0

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSave.isEnabled = false

        if (imageUri != null) {
            val ref = storage.reference.child("needs/${UUID.randomUUID()}")
            ref.putFile(imageUri!!).addOnSuccessListener {
                ref.downloadUrl.addOnSuccessListener { uri ->
                    saveToFirestore(title, desc, cost, uri.toString())
                }
            }.addOnFailureListener { e ->
                binding.progressBar.visibility = View.GONE
                binding.btnSave.isEnabled = true
                Toast.makeText(context, "Upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } else {
            saveToFirestore(title, desc, cost, "")
        }
    }

    private fun saveToFirestore(title: String, desc: String, cost: Double, imageUrl: String) {
        val need = Need(title = title, description = desc, costEstimate = cost, imageUrl = imageUrl)
        db.collection("needs").add(need).addOnSuccessListener {
            Toast.makeText(context, "Need added successfully", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }.addOnFailureListener {
            binding.progressBar.visibility = View.GONE
            binding.btnSave.isEnabled = true
            Toast.makeText(context, "Failed to save data", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
