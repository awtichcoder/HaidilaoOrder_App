package com.example.lastnight2.ui.menu


import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lastnight2.R
import com.example.lastnight2.model.CartItem
import com.example.lastnight2.model.CartManager
import com.example.lastnight2.model.Food
import com.example.lastnight2.ui.cart.CartActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MenuActivity : AppCompatActivity() {

    private lateinit var tvCartCount: TextView
    private lateinit var adapter: FoodAdapter
    private var currentTableId: String = ""


    private val fullMenuList = mutableListOf<Food>()    // Kho chứa tất cả món ăn tải từ Firebase
    private val displayMenuList = mutableListOf<Food>() // Kho chứa những món đã lọc để hiện lên màn hình

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu)

        supportActionBar?.hide()

        val btnBack: TextView = findViewById(R.id.btnBack)
        val tvTableNameMenu: TextView = findViewById(R.id.tvTableNameMenu)
        tvCartCount = findViewById(R.id.tvCartCount)
        val rvFoods: RecyclerView = findViewById(R.id.rvFoods)
        val etSearchFood: EditText = findViewById(R.id.etSearchFood)

        // Lấy thông tin Bàn từ màn hình trước truyền sang
        val tableName = intent.getStringExtra("TABLE_NAME") ?: "Bàn"
        currentTableId = intent.getStringExtra("TABLE_ID") ?: ""
        tvTableNameMenu.text = tableName

        btnBack.setOnClickListener { finish() }

        tvCartCount.setOnClickListener {
            val intent = Intent(this, CartActivity::class.java)
            intent.putExtra("TABLE_ID", currentTableId)
            startActivity(intent)
        }

        rvFoods.layoutManager = LinearLayoutManager(this)
        adapter = FoodAdapter(displayMenuList) { selectedFood ->
            CartManager.addFood(currentTableId, selectedFood)
            updateCartCountDisplay()
            Toast.makeText(this, "Đã thêm ${selectedFood.name}", Toast.LENGTH_SHORT).show()
        }
        rvFoods.adapter = adapter


        val databaseFoods = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("foods")
        databaseFoods.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                fullMenuList.clear()
                for (foodSnapshot in snapshot.children) {
                    val food = foodSnapshot.getValue(Food::class.java)
                    if (food != null) {
                        fullMenuList.add(food)
                    }
                }

                filterList(etSearchFood.text.toString())
            }

            override fun onCancelled(error: DatabaseError) {}
        })


        etSearchFood.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {

                filterList(s.toString())
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


        if (currentTableId.isNotEmpty()) {
            val databaseOrders = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("orders").child(currentTableId)

            databaseOrders.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val cart = CartManager.getCart(currentTableId)
                    val unorderedItems = cart.filter { !it.isSentToKitchen }.toMutableList()

                    cart.clear()
                    for (itemSnapshot in snapshot.children) {
                        val item = itemSnapshot.getValue(CartItem::class.java)
                        if (item != null) {
                            item.isSentToKitchen = true
                            cart.add(item)
                        }
                    }
                    cart.addAll(unorderedItems)
                    updateCartCountDisplay()
                }

                override fun onCancelled(error: DatabaseError) {}
            })
        }
    }

    override fun onResume() {
        super.onResume()
        updateCartCountDisplay()
    }

    private fun updateCartCountDisplay() {
        val totalQuantity = CartManager.getCart(currentTableId).sumOf { it.quantity }
        tvCartCount.text = "Giỏ ($totalQuantity)"
    }


    private fun filterList(query: String) {
        displayMenuList.clear()

        if (query.isEmpty()) {

            displayMenuList.addAll(fullMenuList)
        } else {

            val filtered = fullMenuList.filter {
                it.name.contains(query, ignoreCase = true)
            }
            displayMenuList.addAll(filtered)
        }


        adapter.notifyDataSetChanged()
    }
}