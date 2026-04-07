package com.example.lastnight2.ui.menu



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.transform.RoundedCornersTransformation
import com.example.lastnight2.R
import com.example.lastnight2.model.Food



class FoodAdapter(
    private val foodList: List<Food>,
    private val onAddClick: (Food) -> Unit
) : RecyclerView.Adapter<FoodAdapter.FoodViewHolder>() {

    class FoodViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgFood: ImageView = itemView.findViewById(R.id.imgFood)
        val tvFoodName: TextView = itemView.findViewById(R.id.tvFoodName)
        val tvFoodPrice: TextView = itemView.findViewById(R.id.tvFoodPrice)
        val btnAddCart: Button = itemView.findViewById(R.id.btnAddCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FoodViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_food, parent, false)
        return FoodViewHolder(view)
    }

    override fun onBindViewHolder(holder: FoodViewHolder, position: Int) {
        val food = foodList[position]
        holder.tvFoodName.text = food.name
        holder.tvFoodPrice.text = "%,d đ".format(food.price)


        holder.imgFood.load(food.imageUrl) {
            crossfade(true)
            placeholder(android.R.drawable.progress_horizontal)
            error(android.R.drawable.stat_notify_error)
            transformations(RoundedCornersTransformation(12f))
        }

        holder.btnAddCart.setOnClickListener {
            onAddClick(food)
        }
    }

    override fun getItemCount() = foodList.size
}