package com.example.lastnight2.ui.cart



import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lastnight2.R
import com.example.lastnight2.model.CartItem

class CartAdapter(
    private val cartList: MutableList<CartItem>,
    private val onCartUpdated: () -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>()
{

    class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCartFoodName: TextView = itemView.findViewById(R.id.tvCartFoodName)
        val tvCartFoodPrice: TextView = itemView.findViewById(R.id.tvCartFoodPrice)
        val tvCartFoodQuantity: TextView = itemView.findViewById(R.id.tvCartFoodQuantity)
        val btnDeleteCartItem: ImageView = itemView.findViewById(R.id.btnDeleteCartItem)
        val btnMinus: TextView = itemView.findViewById(R.id.btnMinus)
        val btnPlus: TextView = itemView.findViewById(R.id.btnPlus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartList[position]
        holder.tvCartFoodPrice.text = "%,d đ".format(item.food.price)
        holder.tvCartFoodQuantity.text = item.quantity.toString() // Chỉ hiện số

        if (item.isSentToKitchen) {

            holder.itemView.setBackgroundColor(Color.parseColor("#E0E0E0"))
            holder.tvCartFoodName.text = "${item.food.name} (Đã báo bếp)"
            holder.tvCartFoodQuantity.text = "SL: ${item.quantity}"

            holder.btnDeleteCartItem.visibility = View.GONE
            holder.btnMinus.visibility = View.GONE
            holder.btnPlus.visibility = View.GONE
        } else {

            holder.itemView.setBackgroundColor(Color.WHITE)
            holder.tvCartFoodName.text = item.food.name

            holder.btnDeleteCartItem.visibility = View.VISIBLE
            holder.btnMinus.visibility = View.VISIBLE
            holder.btnPlus.visibility = View.VISIBLE


            holder.btnPlus.setOnClickListener {
                item.quantity++
                notifyItemChanged(holder.adapterPosition)
                onCartUpdated()

            }

            // tru san pham
            holder.btnMinus.setOnClickListener {
                if (item.quantity > 1) {
                    item.quantity--
                    notifyItemChanged(holder.adapterPosition)
                    onCartUpdated()
                }
            }

            // Bấm THÙNG RÁC
            holder.btnDeleteCartItem.setOnClickListener {
                cartList.removeAt(holder.adapterPosition)// xoa ra khoi order
                notifyItemRemoved(holder.adapterPosition)
                notifyItemRangeChanged(holder.adapterPosition, cartList.size)
                onCartUpdated()
            }
        }
    }

    override fun getItemCount() = cartList.size
}