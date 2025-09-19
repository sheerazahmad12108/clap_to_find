package com.example.findmydevice.adapters

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import com.example.findmydevice.R
import com.example.findmydevice.model.SoundItem
import com.example.findmydevice.utils.Utils.isPremiumUser

class SoundAdapter(private val context: Context) : RecyclerView.Adapter<SoundAdapter.ViewHolder>() {

    private var list = ArrayList<SoundItem>()
    private var onItemClick: OnItemClick? = null
    private var selectedPosition = -1
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = View.inflate(parent.context, R.layout.sound_item_adapter, null)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.bind(list[position])
        holder.itemView.setOnClickListener {
//            if (context.isPremiumUser()) {
                onItemClick?.onItemClick(position)
//            }
//            else {
//                if (position in 6..11) {
//                    onItemClick?.onLockedItemClick(position)
//                } else {
//                    onItemClick?.onItemClick(position)
//                }
//            }
        }
//        if (context.isPremiumUser()) {
            holder.ivLock.visibility = View.GONE
            holder.ivSoundItem.alpha = 1.0f
            holder.tvSoundItem.alpha = 1.0f
            if (position == selectedPosition) {
                holder.rlMain.setBackgroundResource(R.drawable.sound_selected_bg)
            } else {
                holder.rlMain.setBackgroundResource(R.drawable.sound_unselected_bg)
            }
//        }
//        else {
//            if (position in 6..11) {
//                holder.ivLock.visibility = View.VISIBLE
//                holder.ivSoundItem.alpha = 0.2f
//                holder.tvSoundItem.alpha = 0.5f
//                holder.rlMain.setBackgroundResource(R.drawable.sound_unselected_bg)
//            } else {
//                holder.ivLock.visibility = View.GONE
//                holder.ivSoundItem.alpha = 1.0f
//                holder.tvSoundItem.alpha = 1.0f
//                if (position == selectedPosition) {
//                    holder.rlMain.setBackgroundResource(R.drawable.sound_selected_bg)
//                } else {
//                    holder.rlMain.setBackgroundResource(R.drawable.sound_unselected_bg)
//                }
//            }
//
//        }
    }

    override fun getItemCount() = list.size

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivSoundItem = view.findViewById<ImageView>(R.id.ivSoundItem)!!
        val tvSoundItem = view.findViewById<TextView>(R.id.tvSoundItem)!!
        val rlMain = view.findViewById<RelativeLayout>(R.id.rlMain)!!
        val ivLock = view.findViewById<ImageView>(R.id.ivLock)!!

        fun bind(soundItem: SoundItem) {
            ivSoundItem.setImageResource(soundItem.ivSoundItem)
            tvSoundItem.text = soundItem.tvSoundItem
        }

    }

    fun updateList(list: ArrayList<SoundItem>) {
        this.list = list
        notifyDataSetChanged()
    }

    fun updatePosition(position: Int) {
        selectedPosition = position
        notifyDataSetChanged()
    }

    interface OnItemClick {
        fun onItemClick(position: Int)
        fun onLockedItemClick(position: Int)
    }

    fun onItemClick(onItemClick: OnItemClick) {
        this.onItemClick = onItemClick
    }
}