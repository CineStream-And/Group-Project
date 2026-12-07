package com.example.startercode.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.startercode.R
import com.example.startercode.data.model.CastMember

/**
 * RecyclerView adapter for rendering cast members on the [MovieDetailsActivity].
 */
class CastAdapter : RecyclerView.Adapter<CastAdapter.CastViewHolder>() {

    private val castMembers = mutableListOf<CastMember>()

    fun submitList(newCast: List<CastMember>) {
        castMembers.clear()
        castMembers.addAll(newCast)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CastViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cast, parent, false)
        return CastViewHolder(view)
    }

    override fun onBindViewHolder(holder: CastViewHolder, position: Int) {
        holder.bind(castMembers[position])
    }

    override fun getItemCount(): Int = castMembers.size

    inner class CastViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivCastProfile: ImageView = itemView.findViewById(R.id.ivCastProfile)
        private val tvCastName: TextView = itemView.findViewById(R.id.tvCastName)
        private val tvCharacterName: TextView = itemView.findViewById(R.id.tvCharacterName)

        fun bind(castMember: CastMember) {
            tvCastName.text = castMember.name
            val character = castMember.character?.trim()
            if (!character.isNullOrEmpty()) {
                tvCharacterName.visibility = View.VISIBLE
                tvCharacterName.text = character
            } else {
                tvCharacterName.visibility = View.GONE
            }

            val profileUrl = castMember.profileUrl()
            if (profileUrl != null) {
                Glide.with(itemView)
                    .load(profileUrl)
                    .placeholder(R.drawable.ic_person_placeholder)
                    .error(R.drawable.ic_person_placeholder)
                    .centerCrop()
                    .into(ivCastProfile)
            } else {
                Glide.with(itemView)
                    .load(R.drawable.ic_person_placeholder)
                    .centerInside()
                    .into(ivCastProfile)
            }
        }
    }
}
