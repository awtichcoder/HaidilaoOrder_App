package com.example.lastnight2.model

data class CartItem(
    var food: Food = Food(), // Quan trọng: Phải có = Food() để Firebase hiểu
    var quantity: Int = 0,   // Phải có = 0
    var isSentToKitchen: Boolean = false
)