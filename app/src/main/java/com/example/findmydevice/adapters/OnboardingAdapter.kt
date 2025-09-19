package com.example.findmydevice.adapters

import android.graphics.Matrix
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.findmydevice.R
import com.example.findmydevice.model.OnboardingItem

class OnboardingAdapter(private val items: List<OnboardingItem>): RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): OnboardingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_onboarding, parent, false)
        return OnboardingViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: OnboardingViewHolder,
        position: Int
    ) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class OnboardingViewHolder(view:View): RecyclerView.ViewHolder(view){
        private val imageView: ImageView = view.findViewById(R.id.imageView)
        private val titleTextView: TextView = view.findViewById(R.id.titleTextView)

        fun bind(item: OnboardingItem) {

            val matrix = Matrix()

// Vertical scale only (e.g., scale height 1.5x, keep width same)
//            val scaleX = 1f     // no width change
//            val scaleY = 1.1f   // increase height
//            matrix.setScale(scaleX, scaleY)

            imageView.setImageResource(item.imageResId)
//            imageView.scaleType = ImageView.ScaleType.MATRIX
            titleTextView.text = item.title
        }
    }
}