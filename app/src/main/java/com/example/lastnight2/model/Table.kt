package com.example.lastnight2.model

import com.google.firebase.database.PropertyName


data class Table(
    var id: String = "",
    var name: String = "",
    @get:PropertyName("isOrdered")
    @set:PropertyName("isOrdered")
    var isOrdered: Boolean = false
)