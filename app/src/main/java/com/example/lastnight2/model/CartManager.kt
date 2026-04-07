package com.example.lastnight2.model





object CartManager {
    // Tủ đồ: Mỗi Mã Bàn (String) sẽ giữ 1 Giỏ hàng riêng (MutableList)
    private val tableCarts = mutableMapOf<String, MutableList<CartItem>>()

    // Hàm lấy đúng giỏ hàng của Bàn đang chọn
    fun getCart(tableId: String): MutableList<CartItem> {
        // Nếu bàn này chưa có giỏ, thì mua cho nó 1 cái giỏ mới tinh
        if (!tableCarts.containsKey(tableId)) {
            tableCarts[tableId] = mutableListOf()
        }
        return tableCarts[tableId]!!
    }

    // Khi thêm món, phải chỉ định rõ là thêm vào bàn nào
    fun addFood(tableId: String, food: Food) {
        val cart = getCart(tableId) // Kéo đúng giỏ của bàn đó ra

        val existingItem = cart.find { it.food.id == food.id && !it.isSentToKitchen }
        if (existingItem != null) {
            existingItem.quantity++
        } else {
            cart.add(CartItem(food, 1, false))
        }
    }

    // Tính tiền cũng phải tính theo từng bàn
    fun getTotalPrice(tableId: String): Int {
        return getCart(tableId).sumOf { it.food.price * it.quantity }
    }

    // Dọn sạch giỏ của 1 bàn cụ thể
    fun clearCart(tableId: String) {
        tableCarts[tableId]?.clear()
    }
}