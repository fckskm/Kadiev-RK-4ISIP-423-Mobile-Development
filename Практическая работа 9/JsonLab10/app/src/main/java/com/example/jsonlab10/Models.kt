package com.example.jsonlab10

/** Модели данных: структура классов повторяет структуру JSON. Имена полей совпадают с ключами. */
data class Customer(
    val name: String,
    val city: String
)

data class Order(
    val id: Int,
    val number: String,
    val total: Double,
    val paid: Boolean,
    val customer: Customer,
    val items: List<String>
)

data class OrderResponse(
    val orders: List<Order>,
    val total: Int
)
