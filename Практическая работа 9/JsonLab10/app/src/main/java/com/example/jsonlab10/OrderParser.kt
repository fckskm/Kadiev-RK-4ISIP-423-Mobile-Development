package com.example.jsonlab10

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonParseException

/** Разбор и сборка JSON отделены от Activity: логика не зависит от интерфейса. */
object OrderParser {

    private val gson = Gson()
    private val prettyGson = GsonBuilder().setPrettyPrinting().create()

    /** JSON -> объекты. Бросает JsonParseException при неверном формате. */
    @Throws(JsonParseException::class)
    fun parse(json: String): OrderResponse {
        val response = gson.fromJson(json, OrderResponse::class.java)
            ?: throw JsonParseException("пустой документ")
        // Gson не знает про Kotlin и может оставить null в «ненулевом» поле: проверяем вручную
        @Suppress("SENSELESS_COMPARISON")
        if (response.orders == null) throw JsonParseException("нет поля orders")
        response.orders.forEach { order ->
            @Suppress("SENSELESS_COMPARISON")
            if (order.number == null || order.customer == null || order.items == null) {
                throw JsonParseException("в заказе ${order.id} не хватает полей")
            }
        }
        return response
    }

    /** Объекты -> JSON с отступами. Поле total пересчитывается по фактическому числу заказов. */
    fun toJson(orders: List<Order>): String =
        prettyGson.toJson(OrderResponse(orders, orders.size))

    /** Сумма всех заказов в списке. */
    fun sum(orders: List<Order>): Double = orders.sumOf { it.total }
}
