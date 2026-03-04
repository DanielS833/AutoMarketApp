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
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.ui.viewmodel.CocheViewModel
import com.example.tiendarecyclerview.util.UploadUtils
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class Fragmentejemplo : Fragment(R.layout.fragment_fragmentejemplo) {

    @Inject lateinit var sessionManager: SessionManager

    private val viewModel: CocheViewModel by viewModels()

    private var selectedImageUri: Uri? = null
    private var pendingCameraUri: Uri? = null

    private lateinit var ivPreview: ImageView
    private lateinit var progress: ProgressBar
    private lateinit var btnCrear: Button

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(requireContext(), "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            selectedImageUri = pendingCameraUri
            showPreview(selectedImageUri)
        }
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            showPreview(uri)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = sessionManager.getUserId() ?: return

        val etName = view.findViewById<EditText>(R.id.etName)
        val etBrand = view.findViewById<EditText>(R.id.etBrand)
        val etPrice = view.findViewById<EditText>(R.id.etPrice)
        val etImage = view.findViewById<EditText>(R.id.etImage)
        btnCrear = view.findViewById(R.id.btnCrear)
        val btnCamera = view.findViewById<Button>(R.id.btnCamera)
        val btnGallery = view.findViewById<Button>(R.id.btnGallery)

        ivPreview = view.findViewById(R.id.ivPreview)
        progress = view.findViewById(R.id.progressUpload)

        viewModel.publishState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is CocheViewModel.PublishState.Idle -> Unit

                is CocheViewModel.PublishState.Loading -> {
                    progress.visibility = View.VISIBLE
                    btnCrear.isEnabled = false
                }

                is CocheViewModel.PublishState.Success -> {
                    progress.visibility = View.GONE
                    btnCrear.isEnabled = true
                    viewModel.resetPublishState()

                    findNavController().navigate(R.id.fragmentDaniel)
                }

                is CocheViewModel.PublishState.Error -> {
                    progress.visibility = View.GONE
                    btnCrear.isEnabled = true
                    Toast.makeText(requireContext(), state.msg, Toast.LENGTH_SHORT).show()
                    viewModel.resetPublishState()
                }
            }
        }

        btnCamera.setOnClickListener {
            ensureCameraPermissionAndLaunch()
        }

        btnGallery.setOnClickListener {
            pickImage.launch("image/*")
        }

        btnCrear.setOnClickListener {
            val marca = etName.text.toString().trim()
            val modelo = etBrand.text.toString().trim()
            val priceStr = etPrice.text.toString().trim()
            val url = etImage.text.toString().trim().ifBlank { null }

            if (marca.isEmpty() || modelo.isEmpty() || priceStr.isEmpty()) {
                Toast.makeText(requireContext(), "Rellena marca, modelo y precio", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val price = priceStr.toDoubleOrNull()
            if (price == null) {
                Toast.makeText(requireContext(), "Precio inválido", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (url == null && selectedImageUri == null) {
                Toast.makeText(requireContext(), "Tienes que poner una imagen: URL o subir foto", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val vehicleId = UUID.randomUUID().toString()

            val nuevoCoche = Coche(
                id = vehicleId,
                marca = marca,
                modelo = modelo,
                ano = 2024,
                precio = price,
                kilometros = 0,
                potencia = 120,
                image = url,
                status = "En venta",
                userId = userId
            )

            val part = selectedImageUri?.let {
                try {
                    UploadUtils.uriToMultipart(requireContext(), it, partName = "image")
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "No se pudo preparar la imagen", Toast.LENGTH_SHORT).show()
                    null
                }
            }

            viewModel.agregarCocheConImagen(nuevoCoche, part)

        }
    }

    private fun ensureCameraPermissionAndLaunch() {
        val granted = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            launchCamera()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun launchCamera() {
        val uri = createTempImageUri()
        pendingCameraUri = uri
        takePicture.launch(uri)
    }

    private fun createTempImageUri(): Uri {
        val file = File.createTempFile("vehicle_", ".jpg", requireContext().cacheDir)
        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
    }

    private fun showPreview(uri: Uri?) {
        if (uri == null) return
        Glide.with(this)
            .load(uri)
            .centerCrop()
            .into(ivPreview)
    }
}