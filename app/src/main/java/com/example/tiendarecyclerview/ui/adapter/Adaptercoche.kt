package com.example.tiendarecyclerview.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendarecyclerview.databinding.Vista2Binding
import com.example.tiendarecyclerview.domain.models.Coche

class AdapterCoche(
    private val showOwnerActions: Boolean,
    private val currentUserId: String,
    private val deleteOnClick: (Coche) -> Unit,
    private val updateOnClick: (Coche) -> Unit,
    private val itemOnClick: (Coche) -> Unit,
    private val isFavorite: (String) -> Boolean,
    private val onFavoriteClick: (String) -> Unit
) : RecyclerView.Adapter<ViewHCoche>() {

    private val listCoches = mutableListOf<Coche>()

    fun submitList(newList: List<Coche>) {
        listCoches.clear()
        listCoches.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHCoche {
        val binding = Vista2Binding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHCoche(
            binding = binding,
            deleteOnClick = deleteOnClick,
            updateOnClick = updateOnClick,
            itemOnClick = itemOnClick,
            currentUserId = currentUserId,
            isFavorite = isFavorite,
            onFavoriteClick = onFavoriteClick,
            showOwnerActions = showOwnerActions
        )
    }

    override fun onBindViewHolder(holder: ViewHCoche, position: Int) {
        holder.renderize(listCoches[position])
    }

    override fun getItemCount(): Int = listCoches.size
}