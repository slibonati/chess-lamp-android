package com.chesslamp.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.chesslamp.R
import com.chesslamp.models.Theme

class ThemeAdapter(
    private val onThemeClick: (Theme) -> Unit
) : ListAdapter<Theme, ThemeAdapter.ThemeViewHolder>(ThemeDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThemeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_theme, parent, false)
        return ThemeViewHolder(view, onThemeClick)
    }
    
    override fun onBindViewHolder(holder: ThemeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    class ThemeViewHolder(
        itemView: View,
        private val onThemeClick: (Theme) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val nameText: TextView = itemView.findViewById(R.id.themeName)
        private val myColorView: View = itemView.findViewById(R.id.myColorPreview)
        private val opponentColorView: View = itemView.findViewById(R.id.opponentColorPreview)
        
        fun bind(theme: Theme) {
            nameText.text = theme.name
            myColorView.setBackgroundColor(Color.parseColor(theme.myTurnColor))
            opponentColorView.setBackgroundColor(Color.parseColor(theme.opponentTurnColor))
            
            itemView.setOnClickListener {
                onThemeClick(theme)
            }
        }
    }
    
    class ThemeDiffCallback : DiffUtil.ItemCallback<Theme>() {
        override fun areItemsTheSame(oldItem: Theme, newItem: Theme): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Theme, newItem: Theme): Boolean {
            return oldItem == newItem
        }
    }
}

