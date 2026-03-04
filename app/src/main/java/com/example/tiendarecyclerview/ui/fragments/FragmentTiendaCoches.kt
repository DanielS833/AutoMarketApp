package com.example.tiendarecyclerview.ui

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.data.repository.SessionManager
import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.ui.adapter.AdapterCoche
import com.example.tiendarecyclerview.ui.viewmodel.CocheViewModel
import com.google.android.material.appbar.MaterialToolbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class FragmentTiendaCoches : Fragment(R.layout.fragment_tienda_coches) {

    @Inject
    lateinit var sessionManager: SessionManager

    private lateinit var recyclerView: RecyclerView
    private lateinit var crearButton: ImageButton
    private lateinit var adapter: AdapterCoche

    private val viewModel: CocheViewModel by viewModels()

    private var currentQuery: String? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = sessionManager.getUserId() ?: return

        recyclerView = view.findViewById(R.id.myrecyclerview)
        crearButton = view.findViewById(R.id.crear)
        crearButton.visibility = View.GONE // Marketplace

        setupRecycler(userId)
        observeViewModel()

        // Favoritos
        viewModel.cargarFavoritosIds()

        // Mercado
        viewModel.cargarTodosCoches()

        // Search en toolbar
        val toolbar = requireActivity().findViewById<MaterialToolbar>(R.id.toolbar)
        val searchItem = toolbar.menu.findItem(R.id.action_search)
        val searchView = searchItem?.actionView as? SearchView

        searchView?.queryHint = "Buscar marca / modelo"
        searchView?.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                currentQuery = query?.trim()?.ifBlank { null }
                viewModel.cargarTodosCoches(q = currentQuery)
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                return true
            }
        })
    }

    private fun setupRecycler(userId: String) {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = AdapterCoche(
            showOwnerActions = false,
            currentUserId = userId,
            deleteOnClick = { /* no-op en mercado */ },
            updateOnClick = { /* no-op en mercado */ },
            itemOnClick = { coche ->
                val action =
                    FragmentTiendaCochesDirections
                        .actionFragmentTiendaCochesToFragmentDetalles(coche.id)

                findNavController().navigate(action)
            },
            isFavorite = { id -> viewModel.isFavorite(id) },
            onFavoriteClick = { id -> viewModel.toggleFavorito(id) }
        )

        recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.mercadoCoches.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista.asReversed())
            recyclerView.scrollToPosition(0)
        }

        viewModel.favoriteIds.observe(viewLifecycleOwner) {
            adapter.notifyDataSetChanged()
        }
    }

    private fun showEditDialog(coche: Coche) {

        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_coche, null)

        val etMarca = dialogView.findViewById<EditText>(R.id.etName)
        val etModelo = dialogView.findViewById<EditText>(R.id.etBrand)
        val etPrecio = dialogView.findViewById<EditText>(R.id.etPrice)
        val etImagen = dialogView.findViewById<EditText>(R.id.etImage)

        etMarca.setText(coche.marca)
        etModelo.setText(coche.modelo)
        etPrecio.setText(coche.precio.toString())
        etImagen.setText(coche.image ?: "")

        AlertDialog.Builder(requireContext())
            .setTitle("Editar Coche")
            .setView(dialogView)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()
            .apply {
                show()

                getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {

                    val precio = etPrecio.text.toString().toDoubleOrNull()

                    if (precio == null) {
                        etPrecio.error = "Precio inválido"
                        return@setOnClickListener
                    }

                    val cocheActualizado = coche.copy(
                        marca = etMarca.text.toString(),
                        modelo = etModelo.text.toString(),
                        precio = precio,
                        image = etImagen.text.toString().ifBlank { null }
                    )

                    viewModel.actualizarCoche(cocheActualizado)

                    dismiss()
                }
            }
    }
}
