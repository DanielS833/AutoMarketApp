package com.example.tiendarecyclerview.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.config.BackendConfig
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FragmentSettings : Fragment(R.layout.fragment_settings) {

    @Inject lateinit var backendConfig: BackendConfig

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etBaseUrl = view.findViewById<EditText>(R.id.etBaseUrl)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnReset = view.findViewById<Button>(R.id.btnReset)

        etBaseUrl.setText(backendConfig.getBaseUrl())

        btnSave.setOnClickListener {
            val input = etBaseUrl.text.toString()
            backendConfig.setBaseUrl(input)
            Toast.makeText(requireContext(), "Guardado. Ya no hace falta recompilar cuando cambie ngrok.", Toast.LENGTH_SHORT).show()
        }

        btnReset.setOnClickListener {
            backendConfig.reset()
            etBaseUrl.setText(backendConfig.getBaseUrl())
            Toast.makeText(requireContext(), "Restaurado.", Toast.LENGTH_SHORT).show()
        }
    }
}
