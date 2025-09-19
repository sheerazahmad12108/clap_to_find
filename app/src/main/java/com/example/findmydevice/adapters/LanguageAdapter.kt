package com.example.findmydevice.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.findmydevice.R
import com.example.findmydevice.model.LanguageItem
import com.google.android.material.card.MaterialCardView

class LanguageAdapter(
    private val languageItem: ArrayList<LanguageItem>,
    private val context: Context
) :
    RecyclerView.Adapter<LanguageAdapter.LanguageItemViewHolder>() {

    private var selectedPosition = -1

    private var onClickListener: OnClickListener? = null

    inner class LanguageItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val languageIcon = view.findViewById<ImageView>(R.id.ivFlagLanguageItem)
        val languageName = view.findViewById<TextView>(R.id.tvNameLanguageItem)
        val checkBtn = view.findViewById<ImageView>(R.id.ivSelectLanguageItem)!!
        val llMain = view.findViewById<LinearLayout>(R.id.llMain)!!

        fun bind(languageItem: LanguageItem) {
            languageIcon.setImageResource(languageItem.icon)
            languageName.text = languageItem.name
        }
    }

    fun setSingleSelection(adapterPosition: Int) {
        if (adapterPosition == RecyclerView.NO_POSITION) return
        notifyItemChanged(selectedPosition)
        selectedPosition = adapterPosition
        notifyItemChanged(selectedPosition)
    }

    interface OnClickListener {
        fun onClick(position: Int, model: LanguageItem?)
    }

    // Setter for the click listener
    fun setOnClickListener(onClickListener: OnClickListener?) {
        this.onClickListener = onClickListener!!
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): LanguageItemViewHolder {
        return LanguageItemViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.language_item,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: LanguageItemViewHolder,
        position: Int
    ) {
        val item = languageItem[position]
        holder.bind(languageItem[position])
        if (selectedPosition == position) {
            holder.languageName.setTextColor(context.resources.getColor(R.color.white))
            holder.checkBtn.setImageResource(R.drawable.checked)
            holder.llMain.background =
                context.resources.getDrawable(R.drawable.language_selected, null)
        } else {
            holder.languageName.setTextColor(context.resources.getColor(R.color.black))
            holder.checkBtn.setImageResource(R.drawable.unchecked)
            holder.llMain.background =
                context.resources.getDrawable(R.drawable.language_unselected, null)
        }

        holder.itemView.setOnClickListener {
            onClickListener?.onClick(position, item)
            setSingleSelection(position)
        }
    }

    override fun getItemCount(): Int {
        return languageItem.size
    }
}