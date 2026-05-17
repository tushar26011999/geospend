package com.geospend.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.geospend.R
import com.geospend.model.PaymentLocation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PaymentAdapter(
    private val onLongClick: (PaymentLocation) -> Unit
) : ListAdapter<PaymentLocation, PaymentAdapter.VH>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<PaymentLocation>() {
            override fun areItemsTheSame(a: PaymentLocation, b: PaymentLocation) = a.id == b.id
            override fun areContentsTheSame(a: PaymentLocation, b: PaymentLocation) = a == b
        }
        private val DATE_FMT = SimpleDateFormat("dd MMM", Locale.getDefault())
        private val TIME_FMT = SimpleDateFormat("hh:mm a", Locale.getDefault())
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val tvAmount:   TextView = view.findViewById(R.id.tv_amount)
        val tvMerchant: TextView = view.findViewById(R.id.tv_merchant)
        val tvLocation: TextView = view.findViewById(R.id.tv_location)
        val tvDate:     TextView = view.findViewById(R.id.tv_date)
        val tvTime:     TextView = view.findViewById(R.id.tv_time)
        val tvApp:      TextView = view.findViewById(R.id.tv_app)
        val tvPending:  TextView = view.findViewById(R.id.tv_pending)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_payment, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val entry = getItem(position)
        val d = Date(entry.timestamp)

        holder.tvAmount.text   = entry.amount
        holder.tvMerchant.text = entry.merchant.ifBlank { "UPI Payment" }
        holder.tvDate.text     = DATE_FMT.format(d)
        holder.tvTime.text     = TIME_FMT.format(d)
        holder.tvApp.text      = entry.sourceApp

        if (entry.locationResolved) {
            holder.tvPending.visibility = View.GONE
            val loc = buildString {
                if (entry.area.isNotBlank()) append(entry.area)
                if (entry.city.isNotBlank() && entry.city != entry.area) append(", ${entry.city}")
            }
            holder.tvLocation.text = loc.ifBlank { entry.address.take(60) }
        } else {
            holder.tvPending.visibility = View.VISIBLE
            holder.tvLocation.text = "Fetching location…"
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(entry)
            true
        }
    }
}
