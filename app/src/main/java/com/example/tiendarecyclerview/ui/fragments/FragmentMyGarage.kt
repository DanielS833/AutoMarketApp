package com.example.tiendarecyclerview.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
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
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
@AndroidEntryPoint
class FragmentDaniel : Fragment(R.layout.fragment_tienda_coches) {

    @Inject
    lateinit var sessionManager: SessionManager

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: AdapterCoche
    private lateinit var crearButton: ImageButton

    private val viewModel: CocheViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = sessionManager.getUserId() ?: return

        recyclerView = view.findViewById(R.id.myrecyclerview)
        crearButton = view.findViewById(R.id.crear)
        crearButton.visibility = View.GONE // ya existe la pantalla Vender

        setupRecycler(userId)
        observeViewModel()

        viewModel.cargarFavoritosIds()
        viewModel.cargarCoches()
    }

    private fun setupRecycler(userId: String) {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        adapter = AdapterCoche(
            showOwnerActions = true,
            currentUserId = userId,

            deleteOnClick = { coche ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Borrar vehículo")
                    .setMessage("¿Seguro que quieres borrar ${coche.marca} ${coche.modelo}?")
                    .setPositiveButton("Borrar") { _, _ ->
                        viewModel.eliminarCoche(coche.id)
                        Toast.makeText(requireContext(), "Borrando...", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            },

            updateOnClick = { coche ->
                showEditDialog(coche)
            },

            itemOnClick = { coche ->

                val bundle = Bundle().apply { putString("itemId", coche.id) }
                findNavController().navigate(R.id.fragmentDetalles, bundle)
            },

            isFavorite = { id -> viewModel.isFavorite(id) },
            onFavoriteClick = { id -> viewModel.toggleFavorito(id) }
        )

        recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.coches.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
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
