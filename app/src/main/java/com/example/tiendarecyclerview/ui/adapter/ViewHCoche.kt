package com.example.tiendarecyclerview.ui.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.databinding.Vista2Binding
import com.example.tiendarecyclerview.domain.models.Coche
import com.example.tiendarecyclerview.util.UrlUtils

class ViewHCoche(
    private val binding: Vista2Binding,
    private val deleteOnClick: (Coche) -> Unit,
    private val updateOnClick: (Coche) -> Unit,
    private val itemOnClick: (Coche) -> Unit,
    private val currentUserId: String,
    private val isFavorite: (String) -> Boolean,
    private val onFavoriteClick: (String) -> Unit,
    private val showOwnerActions: Boolean
) : RecyclerView.ViewHolder(binding.root) {

    fun renderize(coche: Coche) {

        val canShowActions = showOwnerActions && (coche.userId == currentUserId)

        binding.btnDelete.visibility = if (canShowActions) View.VISIBLE else View.GONE
        binding.btnEdit.visibility = if (canShowActions) View.VISIBLE else View.GONE

        binding.txtviewName.text = coche.marca
        binding.txtviewBrand.text = "Modelo: ${coche.modelo}"
        binding.txtviewPrice.text = "${coche.precio} €"

        Glide.with(binding.root)
            .load(UrlUtils.absolute(binding.root.context, coche.image))
            .centerCrop()
            .into(binding.ivCoche)

        val fav = isFavorite(coche.id)
        binding.btnFavorite.setImageResource(
            if (fav) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        )
        binding.btnFavorite.setOnClickListener { onFavoriteClick(coche.id) }

        binding.btnDelete.setOnClickListener {
            if (canShowActions) deleteOnClick(coche)
        }
        binding.btnEdit.setOnClickListener {
            if (canShowActions) updateOnClick(coche)
        }

        binding.root.setOnClickListener { itemOnClick(coche) }
    }
}