package com.example.tiendarecyclerview.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.databinding.FragmentDetallesBinding
import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.ui.adapter.ChatMessageAdapter
import com.example.tiendarecyclerview.ui.viewmodel.ChatViewModel
import com.example.tiendarecyclerview.ui.viewmodel.CocheViewModel
import com.example.tiendarecyclerview.util.UrlUtils
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FragmentDetalles : Fragment(R.layout.fragment_detalles) {

    @Inject
    lateinit var sessionManager: SessionManager

    private var _binding: FragmentDetallesBinding? = null
    private val binding get() = _binding!!

    private val args: FragmentDetallesArgs by navArgs()
    private val viewModel: CocheViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    private lateinit var chatAdapter: ChatMessageAdapter

    private var myUserId: String = ""
    private var sellerId: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _binding = FragmentDetallesBinding.bind(view)

        val uid = sessionManager.getUserId()
        if (uid.isNullOrBlank()) {
            goToLogin()
            return
        }
        myUserId = uid

        setupChatUi()
        observarViewModels()

        viewModel.cargarCochePorId(args.itemId)
    }

    private fun observarViewModels() {
        val updateUI = { coche: Coche ->

            // Detalles coche
            binding.txtviewName.text = coche.marca
            binding.txtviewBrand.text = "Modelo: ${coche.modelo}"
            binding.txtviewPrice.text = "Precio: ${coche.precio} €"

            Glide.with(requireContext())
                .load(UrlUtils.absolute(requireContext(), coche.image))
                .centerCrop()
                .into(binding.ivCoche)

            val carTitle = listOf(coche.marca, coche.modelo)
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .joinToString(" ")

            binding.tvChatTitle.text =
                if (carTitle.isBlank()) "Chat con el vendedor" else "Chat · $carTitle"

            sellerId = coche.userId

            binding.tvChatSubtitle.text = when {
                sellerId.isNullOrBlank() -> "Vendedor no disponible"
                sellerId == myUserId -> "Este anuncio es tuyo"
                else -> "Escribe al vendedor"
            }

            chatViewModel.loadChat(vehicleId = coche.id)
        }

        viewModel.selectedCoche.observe(viewLifecycleOwner) { coche ->
            coche?.let { updateUI(it) }
        }

        chatViewModel.messages.observe(viewLifecycleOwner) { msgs ->
            chatAdapter.submitList(msgs)

            binding.tvChatEmpty.visibility = if (msgs.isEmpty()) View.VISIBLE else View.GONE

            if (msgs.isNotEmpty()) {
                binding.rvChat.scrollToPosition(msgs.size - 1)
            }
        }

        chatViewModel.error.observe(viewLifecycleOwner) { msg ->
            msg?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                chatViewModel.clearError()
            }
        }
    }

    private fun setupChatUi() {
        chatAdapter = ChatMessageAdapter(currentUserId = myUserId)

        binding.rvChat.apply {
            layoutManager = LinearLayoutManager(requireContext()).apply {
                stackFromEnd = true
            }
            adapter = chatAdapter
            isNestedScrollingEnabled = false
        }

        binding.btnSendMessage.setOnClickListener {
            val text = binding.etChatMessage.text?.toString().orEmpty().trim()
            if (text.isBlank()) return@setOnClickListener

            val toId = sellerId
            if (toId.isNullOrBlank()) {
                Toast.makeText(requireContext(), "No se ha podido determinar el vendedor", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            chatViewModel.sendMessage(
                vehicleId = args.itemId,
                fromUserId = myUserId,
                toUserId = toId,
                text = text
            )

            binding.etChatMessage.setText("")
        }
    }

    private fun goToLogin() {
        sessionManager.clear()
        val navOptions = NavOptions.Builder()
            .setPopUpTo(R.id.nav_graph, true)
            .setLaunchSingleTop(true)
            .build()
        findNavController().navigate(R.id.loginFragment, null, navOptions)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}