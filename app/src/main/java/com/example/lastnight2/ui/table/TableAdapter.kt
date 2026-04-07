package com.example.lastnight2.ui.table

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.lastnight2.R
import com.example.lastnight2.model.Table
import com.example.lastnight2.ui.menu.MenuActivity

class TableAdapter(private val tableList: List<Table>) : RecyclerView.Adapter<TableAdapter.TableViewHolder>() {

    class TableViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val layoutTableBg: LinearLayout = itemView.findViewById(R.id.layoutTableBg)
        val tvTableName: TextView = itemView.findViewById(R.id.tvTableName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TableViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_table, parent, false)
        return TableViewHolder(view)
    }

    override fun onBindViewHolder(holder: TableViewHolder, position: Int) {
        val table = tableList[position]
        holder.tvTableName.text = table.name


        if (table.isOrdered) {
            holder.layoutTableBg.setBackgroundResource(R.color.red_background)
            holder.tvTableName.setTextColor(Color.WHITE)
        } else {
            holder.layoutTableBg.setBackgroundColor(Color.WHITE)
            holder.tvTableName.setTextColor(Color.BLACK)
        }

        // Sự kiện bấm vào bàn
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, MenuActivity::class.java)

            intent.putExtra("TABLE_NAME", table.name)
            intent.putExtra("TABLE_ID", table.id)
            context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int {
        return tableList.size
    }
}