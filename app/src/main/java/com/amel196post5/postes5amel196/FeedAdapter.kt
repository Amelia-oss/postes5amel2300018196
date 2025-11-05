package com.amel196post5.postes5amel196

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.amel196post5.postes5amel196.databinding.ItemPostBinding

class FeedAdapter(private val posts: List<Post>) :
    RecyclerView.Adapter<FeedAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val post = posts[position]

        holder.binding.apply {
            tvUsernamePost.text = post.username
            imgProfilePost.setImageResource(post.profileImageRes)
            tvCaption.text = post.caption

            // 🔹 Terapkan warna teks & jenis huruf berbeda
            val colors = listOf(
                android.R.color.holo_blue_dark,
                android.R.color.holo_red_dark,
                android.R.color.holo_green_dark,
                android.R.color.holo_orange_dark,
                android.R.color.holo_purple
            )

            val fonts = listOf(
                Typeface.SERIF,
                Typeface.SANS_SERIF,
                Typeface.MONOSPACE
            )

            // Warna & font berdasarkan posisi item
            tvUsernamePost.setTextColor(holder.itemView.context.getColor(colors[position % colors.size]))
            tvUsernamePost.typeface = fonts[position % fonts.size]

            // 🔹 Menampilkan gambar posting
            when {
                post.postImageUri != null -> {
                    imgPost.setImageURI(post.postImageUri)
                }
                post.postImageRes != null -> {
                    imgPost.setImageResource(post.postImageRes)
                }
                else -> {
                    imgPost.setImageResource(R.drawable.ic_launcher_foreground)
                }
            }
        }

        // 🔹 Animasi fade-in tiap item muncul
        holder.itemView.alpha = 0f
        holder.itemView.animate()
            .alpha(1f)
            .setDuration(600)
            .start()
    }

    override fun getItemCount(): Int = posts.size
}
