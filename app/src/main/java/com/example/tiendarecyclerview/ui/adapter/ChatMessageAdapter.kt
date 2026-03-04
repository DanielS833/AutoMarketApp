package com.example.tiendarecyclerview.ui.adapter

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.tiendarecyclerview.R
import com.example.tiendarecyclerview.databinding.ItemChatMessageBinding
import com.example.tiendarecyclerview.domain.models.ChatMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatMessageAdapter(
    private val currentUserId: String
) : RecyclerView.Adapter<ChatMessageAdapter.ChatVH>() {

    private val items = mutableListOf<ChatMessage>()

    fun submitList(newList: List<ChatMessage>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatVH {
        val binding = ItemChatMessageBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChatVH(binding)
    }

    override fun onBindViewHolder(holder: ChatVH, position: Int) {
        holder.bind(items[position], currentUserId)
    }

    override fun getItemCount(): Int = items.size

    class ChatVH(private val binding: ItemChatMessageBinding) : RecyclerView.ViewHolder(binding.root) {

        private val df = SimpleDateFormat("HH:mm", Locale.getDefault())

        fun bind(msg: ChatMessage, currentUserId: String) {
            val isMine = msg.fromUserId == currentUserId

            binding.tvMessageText.text = msg.text
            binding.tvMessageMeta.text = df.format(Date(msg.timestamp))

            val bubbleParams = binding.cardBubble.layoutParams as FrameLayout.LayoutParams
            bubbleParams.gravity = if (isMine) Gravity.END else Gravity.START
            binding.cardBubble.layoutParams = bubbleParams

            val ctx = binding.root.context

            if (isMine) {
                binding.cardBubble.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.purple)
                )
                binding.tvMessageText.setTextColor(ContextCompat.getColor(ctx, R.color.white))
                binding.tvMessageMeta.setTextColor(ContextCompat.getColor(ctx, R.color.white))
            } else {
                binding.cardBubble.setCardBackgroundColor(
                    ContextCompat.getColor(ctx, R.color.card_background)
                )
                binding.tvMessageText.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary))
                binding.tvMessageMeta.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary))
            }

            binding.tvMessageMeta.visibility = View.VISIBLE
        }
    }
}