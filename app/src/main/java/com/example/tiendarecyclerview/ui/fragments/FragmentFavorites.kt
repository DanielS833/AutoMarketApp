package com.example.tiendarecyclerview.ui.fragments

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.ui.adapter.AdapterCoche
import com.example.tiendarecyclerview.ui.fragments.FragmentFavoritesDirections
import com.example.tiendarecyclerview.ui.viewmodel.CocheViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FragmentFavorites : Fragment(R.layout.fragment_tienda_coches) {

    @Inject lateinit var sessionManager: SessionManager

    private val viewModel: CocheViewModel by viewModels()

    private lateinit var recycler: RecyclerView
    private lateinit var crearButton: ImageButton
    private lateinit var adapter: AdapterCoche

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = sessionManager.getUserId() ?: return

        recycler = view.findViewById(R.id.myrecyclerview)
        crearButton = view.findViewById(R.id.crear)
        crearButton.visibility = View.GONE

        adapter = AdapterCoche(
            showOwnerActions = false,
            currentUserId = userId,
            deleteOnClick = { /* en favoritos no borramos anuncio */ },
            updateOnClick = { /* idem */ },
            itemOnClick = { coche ->
                val action =
                    FragmentFavoritesDirections
                        .actionFragmentFavoritesToFragmentDetalles(coche.id)
                findNavController().navigate(action)
            },
            isFavorite = { id -> viewModel.isFavorite(id) },
            onFavoriteClick = { id ->
                viewModel.toggleFavorito(id)
                viewModel.cargarFavoritos()
            }
        )

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.adapter = adapter

        viewModel.favoriteIds.observe(viewLifecycleOwner) {
            adapter.notifyDataSetChanged()
        }

        viewModel.favorites.observe(viewLifecycleOwner) {
            adapter.submitList(it)
        }

        viewModel.cargarFavoritosIds()
        viewModel.cargarFavoritos()
    }
}
