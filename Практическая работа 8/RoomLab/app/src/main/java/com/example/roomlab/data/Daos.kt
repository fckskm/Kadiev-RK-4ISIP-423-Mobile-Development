package com.example.roomlab.data

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Способ 1: общий интерфейс с готовыми аннотациями @Insert / @Update / @Delete. */
interface BaseDao<T> {
    @Insert
    suspend fun insert(item: T): Long

    @Insert
    suspend fun insertAll(items: List<T>): List<Long>

    @Update
    suspend fun update(item: T): Int

    @Delete
    suspend fun delete(item: T): Int
}

@androidx.room.Dao
interface MasterDao : BaseDao<Master> {
    @Query("SELECT * FROM masters ORDER BY id")
    suspend fun getAll(): List<Master>

    @Query("SELECT * FROM masters WHERE id = :id")
    suspend fun getById(id: Long): Master?
}

@androidx.room.Dao
interface OrderDao : BaseDao<Order> {
    @Query("SELECT * FROM orders ORDER BY id")
    suspend fun getAll(): List<Order>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getById(id: Long): Order?

    // ---- Способ 2: собственные запросы @Query ----

    /** Особый запрос варианта 10: заказы мастера дороже заданной суммы. */
    @Query("SELECT * FROM orders WHERE masterId = :masterId AND cost > :minCost ORDER BY cost DESC")
    suspend fun findExpensiveByMaster(masterId: Long, minCost: Double): List<Order>

    /** Агрегат варианта 10: выручка мастера. SUM вернёт NULL, если заказов нет. */
    @Query("SELECT SUM(cost) FROM orders WHERE masterId = :masterId")
    suspend fun revenueOfMaster(masterId: Long): Double?

    /** Запрос с JOIN: заказы вместе с именами мастеров. */
    @Query(
        "SELECT o.id AS orderId, o.car AS car, o.cost AS cost, o.date AS date, m.name AS masterName " +
            "FROM orders o INNER JOIN masters m ON m.id = o.masterId ORDER BY o.id"
    )
    suspend fun ordersWithMasters(): List<OrderWithMaster>

    /** Запрос, возвращающий Flow: при любом изменении таблицы Room присылает новый список. */
    @Query("SELECT * FROM orders WHERE masterId = :masterId ORDER BY id")
    fun observeByMaster(masterId: Long): Flow<List<Order>>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun count(): Int
}
