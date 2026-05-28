package com.example.roomio.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.roomio.R
import com.example.roomio.data.Listing
import android.content.Intent
import com.example.roomio.ListingDetailActivity

class ListingAdapter(
    private var listings: List<Listing>
) : RecyclerView.Adapter<ListingAdapter.ListingViewHolder>() {

    class ListingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val image: ImageView = itemView.findViewById(R.id.ivPropertyImage)
        val name: TextView = itemView.findViewById(R.id.tvPropertyName)
        val location: TextView = itemView.findViewById(R.id.tvLocation)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
        val status: TextView = itemView.findViewById(R.id.tvStatus)
        val editBtn: ImageButton = itemView.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_landlord_listing, parent, false)

        return ListingViewHolder(view)
    }

    override fun onBindViewHolder(holder: ListingViewHolder, position: Int) {

        val listing = listings[position]

        // TEXT FIELDS
        holder.name.text = listing.title
        holder.location.text = listing.location
        holder.price.text = "BWP ${listing.price} /mo"

        // STATUS
        if (listing.isReserved) {
            holder.status.text = "RESERVED"
        } else {
            holder.status.text = "AVAILABLE"
        }

        // IMAGE (simple version for now)
        if (listing.imageUrl.isNotEmpty()) {
            // If you add Glide later, we load images properly
            // Glide.with(holder.itemView).load(listing.imageUrl).into(holder.image)
        } else {
            holder.image.setImageResource(R.color.border_gray)
        }


        holder.itemView.setOnClickListener {
            val context = holder.itemView.context

            val intent = Intent(context, ListingDetailActivity::class.java)
            intent.putExtra("listing_id", listing.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listings.size

    fun updateData(newList: List<Listing>) {
        listings = newList
        notifyDataSetChanged()
    }
}