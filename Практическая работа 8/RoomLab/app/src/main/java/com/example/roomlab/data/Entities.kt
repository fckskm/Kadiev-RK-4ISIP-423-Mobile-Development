package com.example.roomlab.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.Date

/** Таблица 1 (родитель): мастер автосервиса. */
@Entity(tableName = "masters")
data class Master(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val experience: Int
)

/**
 * Таблица 2 (потомок): заказ. Внешний ключ masterId -> masters.id,
 * при удалении мастера его заказы удаляются каскадно. Индекс ускоряет выборки по мастеру.
 * Поле date хранится как Long через TypeConverter.
 */
@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = Master::class,
            parentColumns = ["id"],
            childColumns = ["masterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("masterId")]
)
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val masterId: Long,
    val car: String,
    val cost: Double,
    val date: Date
)

/** Результат JOIN-запроса: заказ вместе с именем мастера. */
data class OrderWithMaster(
    val orderId: Long,
    val car: String,
    val cost: Double,
    val date: Date,
    val masterName: String
)
