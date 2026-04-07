package com.example.lastnight2.ui.cart

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.example.lastnight2.R
import com.example.lastnight2.model.CartManager
import com.google.firebase.database.FirebaseDatabase

class CartActivity : AppCompatActivity() {


    private var discountAmount = 0
    private var appliedVoucherCode = ""
    private var discountType = ""
    private var discountValue = 0

    // giao dien
    private lateinit var tvTotalPrice: TextView
    private lateinit var tvDiscount: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        // Ánh xạ View
        val btnAddMore: TextView = findViewById(R.id.btnAddMore)
        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        tvDiscount = findViewById(R.id.tvDiscount)
        val btnOrder: Button = findViewById(R.id.btnOrder)
        val btnCheckout: Button = findViewById(R.id.btnCheckout)
        val rvCartItems: RecyclerView = findViewById(R.id.rvCartItems)
        val etVoucher: EditText = findViewById(R.id.etVoucher)
        val btnApplyVoucher: Button = findViewById(R.id.btnApplyVoucher)

        // gio hang cua ban nao
        val tableId = intent.getStringExtra("TABLE_ID") ?: ""
        val myCart = CartManager.getCart(tableId)


        val databaseTable = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("tables")
        val databaseOrders = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("orders")

        // Nút quay lại
        btnAddMore.setOnClickListener { finish() }

        // Setup danh sách món ăn
        rvCartItems.layoutManager = LinearLayoutManager(this)
        val cartAdapter = CartAdapter(myCart) {
            updatePriceUI(tableId) // moi lan tang giam thi tinh lai tien
        }
        rvCartItems.adapter = cartAdapter

        updatePriceUI(tableId) // Hiện tiền lần đầu

       // voucher
        btnApplyVoucher.setOnClickListener {
            val code = etVoucher.text.toString().trim().uppercase()

            if (myCart.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống, không thể áp dụng!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (code.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val databaseVouchers = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("vouchers")
            databaseVouchers.child(code).get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    val isActive = snapshot.child("isActive").getValue(Boolean::class.java) ?: false
                    if (isActive) {
                        discountType = snapshot.child("type").getValue(String::class.java) ?: ""
                        discountValue = snapshot.child("value").getValue(Long::class.java)?.toInt() ?: 0
                        appliedVoucherCode = code

                        Toast.makeText(this, "Áp dụng mã thành công!", Toast.LENGTH_SHORT).show()
                        updatePriceUI(tableId)
                    } else {
                        resetVoucher(tableId)
                        Toast.makeText(this, "Mã này đã bị khóa hoặc hết hạn!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    resetVoucher(tableId)
                    Toast.makeText(this, "Mã không tồn tại!", Toast.LENGTH_SHORT).show()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Lỗi kết nối mạng!", Toast.LENGTH_SHORT).show()
            }
        }

        // order
        btnOrder.setOnClickListener {
            if (myCart.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống!", Toast.LENGTH_SHORT).show()
            } else {
                myCart.forEach { it.isSentToKitchen = true }
                cartAdapter.notifyDataSetChanged()

                if (tableId.isNotEmpty()) {
                    databaseTable.child(tableId).child("isOrdered").setValue(true)
                    databaseOrders.child(tableId).setValue(myCart)
                }
                Toast.makeText(this, "Đã gửi đơn xuống Bếp!", Toast.LENGTH_SHORT).show()
            }
        }

        // nut thanh toan
        btnCheckout.setOnClickListener {
            if (myCart.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng trống!", Toast.LENGTH_SHORT).show()
            } else {
                val hasUnorderedItems = myCart.any { !it.isSentToKitchen }

                if (hasUnorderedItems) {
                    Toast.makeText(this, " Cảnh báo: Có món chưa Báo Bếp!", Toast.LENGTH_LONG).show()
                } else {
                    val options = arrayOf(" Tiền mặt", " Chuyển khoản ")

                    AlertDialog.Builder(this@CartActivity)
                        .setTitle("Khách thanh toán bằng gì?")
                        .setItems(options) { dialog, which ->

                            val finalTotal = CartManager.getTotalPrice(tableId) - discountAmount
                            val payAmount = if (finalTotal > 0) finalTotal else 0

                            if (which == 0) {
                                // Trả tiền mặt
                                processCheckoutToFirebase(tableId, "Tiền mặt")
                            } else {
                                // Chuyển khoản
                                showQrDialog(tableId, payAmount)
                            }
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                }
            }
        }
    }



    private fun resetVoucher(tableId: String) {
        discountType = ""
        discountValue = 0
        appliedVoucherCode = ""
        updatePriceUI(tableId)
    }
// ham tinh tong
    private fun updatePriceUI(tableId: String) {
        val subTotal = CartManager.getTotalPrice(tableId)
        discountAmount = if (discountType == "PERCENT") {
            (subTotal * discountValue / 100)
        } else if (discountType == "FIXED") {
            discountValue
        } else {
            0
        }

        if (discountAmount > subTotal) discountAmount = subTotal

        val finalTotal = subTotal - discountAmount
        tvTotalPrice.text = "Tổng: %,d đ".format(finalTotal)

        if (discountAmount > 0) {
            tvDiscount.text = "Đã giảm: -%,d đ ($appliedVoucherCode)".format(discountAmount)
            tvDiscount.visibility = View.VISIBLE
        } else {
            tvDiscount.visibility = View.GONE
        }
    }


    // ma qr

    private fun showQrDialog(tableId: String, finalTotal: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_qr_payment, null)
        val imgQrCode: ImageView = dialogView.findViewById(R.id.imgQrCode)
        val tvQrAmount: TextView = dialogView.findViewById(R.id.tvQrAmount)
        val tvQrContent: TextView = dialogView.findViewById(R.id.tvQrContent)
        val btnConfirmReceived: Button = dialogView.findViewById(R.id.btnConfirmReceived)
        val btnCancelQr: Button = dialogView.findViewById(R.id.btnCancelQr)

        tvQrAmount.text = "%,d đ".format(finalTotal)
        val transferContent = "Thanh toan $tableId"
        tvQrContent.text = transferContent

        //
        val bankName = "techcombank"
        val accountNumber = "19050450774012"
        val accountName = "PHUNG ANH KIET"

        val qrUrl = "https://img.vietqr.io/image/$bankName-$accountNumber-compact2.png?amount=$finalTotal&addInfo=$transferContent&accountName=$accountName"

        imgQrCode.load(qrUrl) {
            crossfade(true)
            placeholder(android.R.drawable.progress_horizontal)
        }

        val qrDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        qrDialog.show()

        btnConfirmReceived.setOnClickListener {
            qrDialog.dismiss()
            processCheckoutToFirebase(tableId, "Chuyển khoản")
        }

        btnCancelQr.setOnClickListener {
            qrDialog.dismiss()
        }
    }


    // LƯU HÓA ĐƠN LÊN MÂY

    private fun processCheckoutToFirebase(tableId: String, paymentMethod: String) {
        val myCart = CartManager.getCart(tableId)
        val databaseInvoices = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("invoices")
        val invoiceId = databaseInvoices.push().key ?: "HOADON_LOI"

        val groupedItems = myCart.groupBy { it.food.id }
        val aggregatedItems = groupedItems.values.map { items ->
            val firstFood = items.first().food
            val totalQuantity = items.sumOf { it.quantity }
            hashMapOf<String, Any>(
                "id" to firstFood.id,
                "name" to firstFood.name,
                "price" to firstFood.price,
                "quantity" to totalQuantity,
                "totalItemPrice" to (firstFood.price * totalQuantity)
            )
        }

        val subTotal = CartManager.getTotalPrice(tableId)
        val finalTotal = subTotal - discountAmount
        val payAmount = if (finalTotal > 0) finalTotal else 0

        val invoiceData = hashMapOf(
            "tableId" to tableId,
            "subTotal" to subTotal,
            "discountAmount" to discountAmount,
            "voucherCode" to appliedVoucherCode,
            "totalPrice" to payAmount,
            "timestamp" to System.currentTimeMillis(),
            "paymentMethod" to paymentMethod,
            "items" to aggregatedItems
        )

        databaseInvoices.child(invoiceId).setValue(invoiceData)

        val databaseTable = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("tables")
        val databaseOrders = FirebaseDatabase.getInstance("https://hadlilaomodel-default-rtdb.asia-southeast1.firebasedatabase.app/").getReference("orders")
        databaseTable.child(tableId).child("isOrdered").setValue(false)
        databaseOrders.child(tableId).removeValue()

        // Gọi hàm in hóa đơn
        showReceiptDialog(tableId, aggregatedItems, discountAmount, payAmount, paymentMethod)
    }


    //  HIỂN THỊ TỜ BILL

    private fun showReceiptDialog(
        tableId: String,
        items: List<HashMap<String, Any>>,
        discount: Int,
        total: Int,
        paymentMethod: String
    ) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_receipt, null)
        val tvReceiptTable: TextView = dialogView.findViewById(R.id.tvReceiptTable)
        val tvReceiptDate: TextView = dialogView.findViewById(R.id.tvReceiptDate)
        val tvReceiptItems: TextView = dialogView.findViewById(R.id.tvReceiptItems)
        val tvReceiptDiscount: TextView = dialogView.findViewById(R.id.tvReceiptDiscount)
        val tvReceiptTotal: TextView = dialogView.findViewById(R.id.tvReceiptTotal)
        val tvReceiptMethod: TextView = dialogView.findViewById(R.id.tvReceiptMethod)
        val btnCloseReceipt: Button = dialogView.findViewById(R.id.btnCloseReceipt)

        tvReceiptTable.text = "Bàn: $tableId"

        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss", java.util.Locale.getDefault())
        tvReceiptDate.text = "Ngày: ${sdf.format(java.util.Date())}"

        val itemsBuilder = StringBuilder()
        for (item in items) {
            val name = item["name"]
            val qty = item["quantity"]
            val totalItemPrice = item["totalItemPrice"] as Int
            itemsBuilder.append("${qty}x $name\n   -> %,d đ\n\n".format(totalItemPrice))
        }
        tvReceiptItems.text = itemsBuilder.toString().trim()

        if (discount > 0) {
            tvReceiptDiscount.text = "Giảm giá ($appliedVoucherCode): -%,d đ".format(discount)
            tvReceiptDiscount.visibility = View.VISIBLE
        }

        tvReceiptTotal.text = "TỔNG CỘNG: %,d đ".format(total)
        tvReceiptMethod.text = "(Thanh toán qua $paymentMethod)"

        val receiptDialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(false)
            .create()

        receiptDialog.show()

        btnCloseReceipt.setOnClickListener {
            receiptDialog.dismiss()
            CartManager.clearCart(tableId)
            Toast.makeText(this, "Hoàn tất đơn hàng!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

}