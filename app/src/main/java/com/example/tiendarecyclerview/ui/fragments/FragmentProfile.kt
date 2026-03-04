package com.example.tiendarecyclerview.ui.fragments

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.ui.activity.MainActivity
import com.example.tiendarecyclerview.ui.viewmodel.ProfileViewModel
import com.example.tiendarecyclerview.util.UploadUtils
import com.example.tiendarecyclerview.util.UrlUtils
import dagger.hilt.android.AndroidEntryPoint
import java.io.File

@AndroidEntryPoint
class FragmentProfile : Fragment(R.layout.fragment_profile) {

    private val viewModel: ProfileViewModel by viewModels()

    private var pendingCameraUri: Uri? = null

    private lateinit var ivProfile: ImageView
    private lateinit var tvEmail: TextView
    private lateinit var etUsername: EditText
    private lateinit var etDescription: EditText
    private lateinit var etPhone: EditText
    private lateinit var progress: ProgressBar

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(requireContext(), "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
    }

    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            val uri = pendingCameraUri ?: return@registerForActivityResult
            uploadProfileImage(uri)
        }
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) uploadProfileImage(uri)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ivProfile = view.findViewById(R.id.ivProfile)
        tvEmail = view.findViewById(R.id.tvEmail)
        etUsername = view.findViewById(R.id.etUsername)
        etDescription = view.findViewById(R.id.etDescription)
        etPhone = view.findViewById(R.id.etPhone)
        progress = view.findViewById(R.id.progress)

        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnCamera = view.findViewById<Button>(R.id.btnCamera)
        val btnGallery = view.findViewById<Button>(R.id.btnGallery)

        btnSave.setOnClickListener {
            viewModel.saveProfile(
                username = etUsername.text.toString(),
                description = etDescription.text.toString(),
                phone = etPhone.text.toString()
            )
        }

        btnCamera.setOnClickListener {
            ensureCameraPermissionAndLaunch()
        }

        btnGallery.setOnClickListener {
            pickImage.launch("image/*")
        }

        viewModel.user.observe(viewLifecycleOwner) { user ->
            user ?: return@observe
            tvEmail.text = user.email
            etUsername.setText(user.username)
            etDescription.setText(user.description ?: "")
            etPhone.setText(user.phone ?: "")

            Glide.with(this)
                .load(UrlUtils.absolute(requireContext(), user.urlImage) ?: R.drawable.foto)
                .circleCrop()
                .into(ivProfile)

            // Actualizar drawer
            (activity as? MainActivity)?.updateDrawerUser(user)
        }

        viewModel.loading.observe(viewLifecycleOwner) {
            progress.visibility = if (it) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.loadProfile()
    }

    private fun ensureCameraPermissionAndLaunch() {
        val granted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) launchCamera() else requestCameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun launchCamera() {
        val uri = createTempImageUri()
        pendingCameraUri = uri
        takePicture.launch(uri)
    }

    private fun createTempImageUri(): Uri {
        val file = File.createTempFile("profile_", ".jpg", requireContext().cacheDir)
        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
    }

    private fun uploadProfileImage(uri: Uri) {
        Glide.with(this).load(uri).circleCrop().into(ivProfile)

        try {
            val part = UploadUtils.uriToMultipart(requireContext(), uri, partName = "image")
            viewModel.uploadProfileImage(part)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "No se pudo preparar la imagen", Toast.LENGTH_SHORT).show()
        }
    }
}
