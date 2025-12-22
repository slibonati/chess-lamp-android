package com.chesslamp.ui

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.chesslamp.R
import com.chesslamp.models.Theme

class ThemeAdapter(
    private val onThemeClick: (Theme) -> Unit
) : ListAdapter<Theme, ThemeAdapter.ThemeViewHolder>(ThemeDiffCallback()) {
    
    private var selectedThemeId: String? = null
    
    fun setSelectedThemeId(themeId: String?) {
        val oldSelected = selectedThemeId
        selectedThemeId = themeId
        // Notify items changed to update selection state
        if (oldSelected != themeId) {
            notifyDataSetChanged()
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ThemeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_theme, parent, false)
        return ThemeViewHolder(view, onThemeClick)
    }
    
    override fun onBindViewHolder(holder: ThemeViewHolder, position: Int) {
        holder.bind(getItem(position), selectedThemeId == getItem(position).id)
    }
    
    class ThemeViewHolder(
        itemView: View,
        private val onThemeClick: (Theme) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        private val nameChip: Chip = itemView.findViewById(R.id.themeName)
        private val myColorView: View = itemView.findViewById(R.id.myColorPreview)
        private val opponentColorView: View = itemView.findViewById(R.id.opponentColorPreview)
        private val cardView: com.google.android.material.card.MaterialCardView = itemView as com.google.android.material.card.MaterialCardView
        
        fun bind(theme: Theme, isSelected: Boolean) {
            nameChip.text = theme.name
            myColorView.setBackgroundColor(Color.parseColor(theme.myTurnColor))
            opponentColorView.setBackgroundColor(Color.parseColor(theme.opponentTurnColor))
            
            // Highlight selected theme
            if (isSelected) {
                cardView.strokeWidth = 4
                cardView.strokeColor = Color.parseColor("#6C88BF") // primary color
                cardView.cardElevation = 6f
            } else {
                cardView.strokeWidth = 2
                cardView.strokeColor = Color.parseColor("#404040") // surface_variant
                cardView.cardElevation = 3f
            }
            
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

