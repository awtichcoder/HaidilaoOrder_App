package com.example.lastnight2.ui.table

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.lastnight2.R
import com.example.lastnight2.model.Table
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class TableActivity : AppCompatActivity() {

    private lateinit var tvGreeting: TextView
    private lateinit var rvTables: RecyclerView


    private lateinit var database: DatabaseReference
    private lateinit var tableAdapter: TableAdapter
    private val tableList = mutableListOf<Table>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_table)

        tvGreeting = findViewById(R.id.tvGreeting)
        rvTables = findViewById(R.id.rvTables)

        val staffName = intent.getStringExtra("STAFF_NAME") ?: "Nhân viên"
        tvGreeting.text = "Xin chào, $staffName"


        tableAdapter = TableAdapter(tableList)
        rvTables.adapter = tableAdapter


        database = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("tables")        // Lắng nghe dữ liệu thay đổi theo thời gian thực (Realtime)
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tableList.clear()


                for (tableSnapshot in snapshot.children) {
                    val table = tableSnapshot.getValue(Table::class.java)
                    if (table != null) {
                        tableList.add(table)
                    }
                }


                tableAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@TableActivity, "Lỗi tải dữ liệu: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}