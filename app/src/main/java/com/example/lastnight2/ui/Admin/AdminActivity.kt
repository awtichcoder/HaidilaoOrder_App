package com.example.lastnight2.ui.Admin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lastnight2.R
import com.example.lastnight2.model.Food
import com.example.lastnight2.ui.login.StaffLoginActivity // Đổi import này theo đúng file Login của bạn
import com.google.firebase.database.FirebaseDatabase

class AdminActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)
        supportActionBar?.hide()

        val btnAddFood: Button = findViewById(R.id.btnAddFood)
        val btnAddUser: Button = findViewById(R.id.btnAddUser)
        val btnLogoutAdmin: Button = findViewById(R.id.btnLogoutAdmin)

        btnAddFood.setOnClickListener { showAddFoodDialog() }
        btnAddUser.setOnClickListener { showAddUserDialog() }

        btnLogoutAdmin.setOnClickListener {
            val intent = Intent(this, StaffLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }


    private fun showAddFoodDialog() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)


        val etName = EditText(this).apply { hint = "Tên món ăn " }
        val etPrice = EditText(this).apply {
            hint = "Giá tiền "
            inputType = InputType.TYPE_CLASS_NUMBER
        }
        val etImageUrl = EditText(this).apply { hint = "Link ảnh " }

        layout.addView(etName)
        layout.addView(etPrice)
        layout.addView(etImageUrl)

        AlertDialog.Builder(this)
            .setTitle("Thêm Món Ăn Mới")
            .setView(layout)
            .setPositiveButton("Thêm") { _, _ ->
                val name = etName.text.toString().trim()
                val priceStr = etPrice.text.toString().trim()
                val imgUrl = etImageUrl.text.toString().trim()

                if (name.isEmpty() || priceStr.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập đủ thông tin!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val price = priceStr.toIntOrNull() ?: 0
                val databaseFoods = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("foods")


                databaseFoods.get().addOnSuccessListener { snapshot ->
                    var maxNumber = 0
                    for (foodSnapshot in snapshot.children) {
                        val key = foodSnapshot.key ?: ""
                        if (key.startsWith("F")) {
                            // Cắt chữ F đi, lấy phần số đằng sau (VD: "F03" -> Lấy số 3)
                            val number = key.substring(1).toIntOrNull() ?: 0
                            if (number > maxNumber) {
                                maxNumber = number
                            }
                        }
                    }


                    val newId = String.format("F%02d", maxNumber + 1)


                    val newFood = Food(newId, name, price, imgUrl)
                    databaseFoods.child(newId).setValue(newFood).addOnSuccessListener {
                        Toast.makeText(this, "Đã thêm món $name (Mã: $newId)!", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }


    private fun showAddUserDialog() {
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)

        val etUsername = EditText(this).apply { hint = "Tên đăng nhập " }
        val etRealName = EditText(this).apply { hint = "Tên hiển thị " }
        val etPassword = EditText(this).apply { hint = "Mật khẩu" }

        layout.addView(etUsername)
        layout.addView(etRealName)
        layout.addView(etPassword)

        AlertDialog.Builder(this)
            .setTitle("Thêm Tài Khoản Nhân Viên")
            .setView(layout)
            .setPositiveButton("Tạo tài khoản") { _, _ ->
                val username = etUsername.text.toString().trim()
                val realName = etRealName.text.toString().trim()
                val password = etPassword.text.toString().trim()

                if (username.isEmpty() || password.isEmpty() || realName.isEmpty()) {
                    Toast.makeText(this, "Không được để trống!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val databaseStaffs = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("staffs")


                databaseStaffs.child(username).get().addOnSuccessListener { snapshot ->
                    if (snapshot.exists()) {

                        Toast.makeText(this, "Tài khoản '$username' ĐÃ TỒN TẠI! Vui lòng chọn tên khác.", Toast.LENGTH_LONG).show()
                    } else {

                        val newStaff = hashMapOf(
                            "id" to username,
                            "name" to realName,
                            "password" to password,
                            "role" to "staff"
                        )

                        databaseStaffs.child(username).setValue(newStaff).addOnSuccessListener {
                            Toast.makeText(this, "Đã tạo tài khoản $username thành công!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}