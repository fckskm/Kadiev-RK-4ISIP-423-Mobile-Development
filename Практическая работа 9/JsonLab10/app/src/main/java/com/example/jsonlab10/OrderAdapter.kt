package com.example.jsonlab10

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.jsonlab10.databinding.ItemOrderBinding
import java.util.Locale

class OrderAdapter : RecyclerView.Adapter<OrderAdapter.Holder>() {

    private var items: List<Order> = emptyList()

    fun submit(list: List<Order>) {
        items = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder =
        Holder(ItemOrderBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: Holder, position: Int) = holder.bind(items[position])

    class Holder(private val binding: ItemOrderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(order: Order) {
            val ctx = binding.root.context
            binding.tvNumber.text = order.number
            binding.tvTotal.text = ctx.getString(R.string.order_total_format, money(order.total))
            binding.tvCustomer.text = ctx.getString(R.string.order_customer_format, order.customer.name, order.customer.city)
            binding.tvItems.text = ctx.getString(R.string.order_items_format, order.items.size) +
                " · " + ctx.getString(if (order.paid) R.string.paid_yes else R.string.paid_no)
        }
    }
}

/** Формат суммы с пробелом-разделителем тысяч и двумя знаками. */
fun money(value: Double): String = String.format(Locale("ru"), "%,.2f", value)
