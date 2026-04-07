package com.example.lastnight2.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.lastnight2.R
import com.example.lastnight2.ui.Admin.AdminActivity
import com.example.lastnight2.ui.table.TableActivity

class StaffLoginActivity : AppCompatActivity() {

    private lateinit var edtStaffId: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_staff_login)


        edtStaffId = findViewById(R.id.edtStaffId)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)


        btnLogin.setOnClickListener {
            val staffId = edtStaffId.text.toString().trim()
            val password = edtPassword.text.toString().trim()

            if (staffId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            } else {

                performLogin(staffId, password)
            }
        }
    }

    private fun performLogin(staffId: String, pass: String) {
        Toast.makeText(this, "Đang kiểm tra thông tin...", Toast.LENGTH_SHORT).show()


        val database = com.google.firebase.database.FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("staffs")


        database.child(staffId).get().addOnSuccessListener { snapshot ->
            if (snapshot.exists()) {

                val staff = snapshot.getValue(com.example.lastnight2.model.Staff::class.java)


                if (staff?.password == pass) {
                    Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()

                    if (staff?.role == "admin") {

                        val intent = Intent(this, AdminActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {

                        val intent = Intent(this, TableActivity::class.java)

                        intent.putExtra("STAFF_NAME", staff?.name)
                        startActivity(intent)
                        finish()
                    }

                } else {
                    Toast.makeText(this, "Sai mật khẩu!", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Tài khoản không tồn tại!", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Lỗi kết nối mạng!", Toast.LENGTH_SHORT).show()
        }
    }
}