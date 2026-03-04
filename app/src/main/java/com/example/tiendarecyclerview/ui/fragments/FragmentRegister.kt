package com.example.tiendarecyclerview.ui.fragments

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.domain.models.RegisterRequest
import com.example.tiendarecyclerview.ui.activity.MainActivity
import com.example.tiendarecyclerview.ui.viewmodel.RegisterViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class FragmentRegister : Fragment(R.layout.fragment_register) {

    private val viewModel: RegisterViewModel by viewModels()

    @Inject lateinit var sessionManager: SessionManager

    private lateinit var etEmail: EditText
    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var etDescription: EditText
    private lateinit var etPhone: EditText
    private lateinit var etUrlImage: EditText
    private lateinit var btnRegister: Button
    private lateinit var progressBar: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etEmail = view.findViewById(R.id.etEmail)
        etUsername = view.findViewById(R.id.etUsername)
        etPassword = view.findViewById(R.id.etPassword)
        etDescription = view.findViewById(R.id.etDescription)
        etPhone = view.findViewById(R.id.etPhone)
        etUrlImage = view.findViewById(R.id.etUrlImage)
        btnRegister = view.findViewById(R.id.btnRegister)
        progressBar = view.findViewById(R.id.progressBar)

        btnRegister.setOnClickListener { doRegister() }

        observeViewModel()
    }

    private fun doRegister() {
        val username = etUsername.text.toString().trim()
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()
        val description = etDescription.text.toString().trim().ifBlank { null }
        val phone = etPhone.text.toString().trim().ifBlank { null }
        val urlImage = etUrlImage.text.toString().trim().ifBlank { null }

        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos obligatorios", Toast.LENGTH_SHORT).show()
            return
        }

        val id = UUID.randomUUID().toString()

        val request = RegisterRequest(
            id = id,
            username = username,
            email = email,
            password = password,
            description = description,
            phone = phone,
            urlImage = urlImage
        )

        Log.d("RegisterFragment", "Registrando usuario: $request")

        viewModel.register(request)
    }

    private fun observeViewModel() {
        val navController = findNavController()

        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                // Guardar sesión como en login
                sessionManager.saveToken(it.token)
                sessionManager.saveUserId(it.id)
                sessionManager.saveUsername(it.username)
                sessionManager.saveUserEmail(it.email)
                sessionManager.saveUserImage(it.urlImage)

                (activity as? MainActivity)?.updateDrawerUser(it)

                navController.navigate(R.id.action_registerFragment_to_fragmentTiendaCoches)
                viewModel.onRegisterNavigated()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                progressBar.visibility = View.GONE
                btnRegister.isEnabled = true
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnRegister.isEnabled = !isLoading
        }
    }
}
