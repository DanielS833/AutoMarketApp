package com.example.tiendarecyclerview.ui.fragments

import android.os.Bundle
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
import com.example.tiendarecyclerview.ui.activity.MainActivity
import com.example.tiendarecyclerview.ui.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FragmentLogin : Fragment(R.layout.fragment_login) {

    private val viewModel: LoginViewModel by viewModels()

    @Inject
    lateinit var sessionManager: SessionManager

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnRegister: Button
    private lateinit var btnBackend: Button
    private lateinit var progressBar: ProgressBar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (!sessionManager.getToken().isNullOrBlank() && !sessionManager.getUserId().isNullOrBlank()) {
            findNavController().navigate(R.id.action_loginFragment_to_fragmentTiendaCoches)
            return
        }

        etEmail = view.findViewById(R.id.etEmail)
        etPassword = view.findViewById(R.id.etPassword)
        btnLogin = view.findViewById(R.id.btnLogin)
        btnRegister = view.findViewById(R.id.btnRegister)
        btnBackend = view.findViewById(R.id.btnBackend)
        progressBar = view.findViewById(R.id.progressBar)

        btnLogin.setOnClickListener { hacerLogin() }

        btnRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        btnBackend.setOnClickListener {
            findNavController().navigate(R.id.fragmentSettings)
        }

        observarViewModel()
    }

    private fun hacerLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.login(email, password)
    }

    private fun observarViewModel() {

        viewModel.user.observe(viewLifecycleOwner) { user ->
            user?.let {
                // Guardar sesión de una vez (y sin olvidos).
                sessionManager.saveSession(
                    token = it.token,
                    userId = it.id,
                    username = it.username,
                    email = it.email,
                    userImage = it.urlImage
                )

                (activity as? MainActivity)?.updateDrawerUser(it)

                findNavController().navigate(R.id.action_loginFragment_to_fragmentTiendaCoches)

                viewModel.onLoginNavigated()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !isLoading
        }

    }
}