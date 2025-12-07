package com.example.traveljournal

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class ImageGridAdapter(
    private val images: MutableList<Uri>,
    private val onAddClick: () -> Unit,
    private val onRemoveClick: (position: Int) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_IMAGE = 0
        private const val TYPE_ADD = 1
    }

    override fun getItemCount(): Int {
        return if (images.isEmpty()) 1 else images.size + 1
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < images.size) TYPE_IMAGE else TYPE_ADD
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_IMAGE) {
            val view = inflater.inflate(R.layout.item_image, parent, false)
            ImageViewHolder(view)
        } else {
            val view = inflater.inflate(R.layout.add_img_btn, parent, false)
            AddButtonViewHolder(view)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ImageViewHolder) {
            holder.bind(images[position], onRemoveClick)
        } else if (holder is AddButtonViewHolder) {
            holder.bind(onAddClick)
        }
    }

    class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.imageViewItem)

        fun bind(uri: Uri, onRemoveClick: (position: Int) -> Unit) {
            imageView.setImageURI(uri)

            itemView.setOnLongClickListener {
                onRemoveClick(adapterPosition)
                true  // consume the event
            }
        }
    }

    class AddButtonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val addButton: Button = itemView.findViewById(R.id.addButton)
        fun bind(onClick: () -> Unit) {
            addButton.setOnClickListener { onClick() }
        }
    }
}
