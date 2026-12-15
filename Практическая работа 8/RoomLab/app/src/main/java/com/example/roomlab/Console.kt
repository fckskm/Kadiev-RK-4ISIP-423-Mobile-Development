package com.example.roomlab

import android.database.sqlite.SQLiteConstraintException
import androidx.room.withTransaction
import com.example.roomlab.data.AppDatabase
import com.example.roomlab.data.Master
import com.example.roomlab.data.Order
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlin.system.measureTimeMillis

/** Ошибка пользовательского ввода: сообщение показывается в консоли, приложение продолжает работу. */
class CommandException(message: String) : Exception(message)

/**
 * «Консоль»: разбирает текстовые команды и выполняет их через Room.
 * Команды: reset, add, addmany, update, delete, list, find, stat, join, watch, dump, bench.
 */
class Console(
    private val db: AppDatabase,
    private val scope: CoroutineScope,
    private val print: (String) -> Unit
) {
    private val masters = db.masterDao()
    private val orders = db.orderDao()
    private var watchJob: Job? = null

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).apply { isLenient = false }

    suspend fun execute(line: String): String {
        val parts = line.trim().split(Regex("\\s+"))
        return try {
            when (parts[0].lowercase(Locale.ROOT)) {
                "reset" -> reset()
                "add" -> add(parts)
                "addmany" -> addMany(parts)
                "update" -> update(parts)
                "delete" -> delete(parts)
                "list" -> list(parts)
                "find" -> find(parts)
                "stat" -> stat(parts)
                "join" -> join()
                "watch" -> watch(parts)
                "dump" -> dump()
                "bench" -> bench(parts)
                else -> throw CommandException("неизвестная команда «${parts[0]}»")
            }
        } catch (e: CommandException) {
            "ОШИБКА: ${e.message}"
        } catch (e: SQLiteConstraintException) {
            "ОШИБКА БАЗЫ ДАННЫХ: нарушено ограничение (${e.message?.substringBefore(" (code") ?: "constraint"})"
        }
    }

    // ------------------------------------------------------------------ разбор аргументов

    private fun intArg(parts: List<String>, index: Int, name: String): Int =
        parts.getOrNull(index)?.toIntOrNull() ?: throw CommandException("$name должно быть целым числом")

    private fun longArg(parts: List<String>, index: Int, name: String): Long =
        parts.getOrNull(index)?.toLongOrNull() ?: throw CommandException("$name должен быть целым числом")

    private fun doubleArg(parts: List<String>, index: Int, name: String): Double =
        parts.getOrNull(index)?.replace(',', '.')?.toDoubleOrNull() ?: throw CommandException("$name должна быть числом")

    private fun textFrom(parts: List<String>, from: Int, name: String): String {
        val text = parts.drop(from).joinToString(" ").trim()
        if (text.isEmpty()) throw CommandException("$name не может быть пустым")
        return text
    }

    private fun parseDate(text: String?): Date =
        try {
            dateFormat.parse(text ?: "") ?: throw CommandException("неверная дата")
        } catch (e: ParseException) {
            throw CommandException("дата «$text» должна иметь формат ДД.ММ.ГГГГ")
        }

    private fun fmt(date: Date): String = dateFormat.format(date)

    private fun money(value: Double): String = String.format(Locale("ru"), "%,.2f", value)

    private fun orderLine(o: Order) =
        "  #${o.id} | мастер ${o.masterId} | ${o.car} | ${money(o.cost)} руб. | ${fmt(o.date)}"

    private fun masterLine(m: Master) = "  #${m.id} | ${m.name} | стаж ${m.experience} лет"

    // ------------------------------------------------------------------ команды

    private suspend fun reset(): String {
        watchJob?.cancel()
        // clearAllTables() блокирующий: Room запрещает вызывать его в главном потоке
        withContext(Dispatchers.IO) {
            db.clearAllTables()
            // сбрасываем счётчики AUTOINCREMENT, чтобы идентификаторы снова начались с 1
            db.openHelper.writableDatabase.execSQL("DELETE FROM sqlite_sequence")
        }
        return "база очищена"
    }

    /** add master <стаж> <имя...>  |  add order <idМастера> <сумма> <ДД.ММ.ГГГГ> <автомобиль...> */
    private suspend fun add(parts: List<String>): String {
        return when (parts.getOrNull(1)) {
            "master" -> {
                val experience = intArg(parts, 2, "стаж")
                if (experience < 0) throw CommandException("стаж не может быть отрицательным")
                val name = textFrom(parts, 3, "имя мастера")
                val id = masters.insert(Master(name = name, experience = experience))
                "добавлен мастер id=$id: $name, стаж $experience"
            }
            "order" -> {
                val masterId = longArg(parts, 2, "id мастера")
                val cost = doubleArg(parts, 3, "сумма")
                if (cost < 0) throw CommandException("сумма не может быть отрицательной")
                val date = parseDate(parts.getOrNull(4))
                val car = textFrom(parts, 5, "автомобиль")
                val id = orders.insert(Order(masterId = masterId, car = car, cost = cost, date = date))
                "добавлен заказ id=$id: $car, ${money(cost)} руб., мастер $masterId"
            }
            else -> throw CommandException("используйте: add master <стаж> <имя>  или  add order <idМастера> <сумма> <дата> <авто>")
        }
    }

    /** addmany <N>: N случайных заказов одной транзакцией. */
    private suspend fun addMany(parts: List<String>): String {
        val n = intArg(parts, 1, "количество")
        if (n <= 0 || n > 100000) throw CommandException("количество должно быть от 1 до 100000")
        val all = masters.getAll()
        if (all.isEmpty()) throw CommandException("нет ни одного мастера: сначала выполните add master")
        val cars = listOf("Lada Vesta", "Kia Rio", "Toyota Camry", "BMW X5", "Skoda Octavia", "Renault Logan", "Audi A4")
        val random = Random(42)
        val list = List(n) {
            Order(
                masterId = all[random.nextInt(all.size)].id,
                car = cars[random.nextInt(cars.size)],
                cost = 3000.0 + random.nextInt(97000),
                date = Date(1_760_000_000_000L + random.nextLong(0, 60L * 24 * 3600 * 1000))
            )
        }
        // withTransaction: либо добавятся все записи, либо ни одной
        db.withTransaction { orders.insertAll(list) }
        return "в одной транзакции добавлено заказов: $n"
    }

    /** update master <id> <стаж> <имя...>  |  update order <id> <сумма> */
    private suspend fun update(parts: List<String>): String {
        return when (parts.getOrNull(1)) {
            "master" -> {
                val id = longArg(parts, 2, "id")
                val experience = intArg(parts, 3, "стаж")
                if (experience < 0) throw CommandException("стаж не может быть отрицательным")
                val name = textFrom(parts, 4, "имя мастера")
                val old = masters.getById(id) ?: throw CommandException("мастер с id=$id не найден")
                masters.update(old.copy(name = name, experience = experience))
                "мастер id=$id обновлён: $name, стаж $experience"
            }
            "order" -> {
                val id = longArg(parts, 2, "id")
                val cost = doubleArg(parts, 3, "сумма")
                if (cost < 0) throw CommandException("сумма не может быть отрицательной")
                val old = orders.getById(id) ?: throw CommandException("заказ с id=$id не найден")
                orders.update(old.copy(cost = cost))
                "заказ id=$id: сумма ${money(old.cost)} -> ${money(cost)} руб."
            }
            else -> throw CommandException("используйте: update master <id> <стаж> <имя>  или  update order <id> <сумма>")
        }
    }

    /** delete master <id>  |  delete order <id> */
    private suspend fun delete(parts: List<String>): String {
        return when (parts.getOrNull(1)) {
            "master" -> {
                val id = longArg(parts, 2, "id")
                val master = masters.getById(id) ?: throw CommandException("мастер с id=$id не найден")
                val before = orders.count()
                masters.delete(master)
                "мастер id=$id (${master.name}) удалён, заказов удалено каскадом: ${before - orders.count()}"
            }
            "order" -> {
                val id = longArg(parts, 2, "id")
                val order = orders.getById(id) ?: throw CommandException("заказ с id=$id не найден")
                orders.delete(order)
                "заказ id=$id удалён"
            }
            else -> throw CommandException("используйте: delete master <id>  или  delete order <id>")
        }
    }

    /** list masters  |  list orders: фильтрация и преобразование лямбдами в Kotlin (getAll + filter/map/sortedBy). */
    private suspend fun list(parts: List<String>): String {
        return when (parts.getOrNull(1)) {
            "masters" -> {
                val rows = masters.getAll().sortedByDescending { it.experience }.map { masterLine(it) }
                "мастера (по убыванию стажа), всего ${rows.size}:\n" + rows.joinToString("\n")
            }
            "orders" -> {
                val all = orders.getAll()
                val shown = all.sortedByDescending { it.cost }.take(MAX_ROWS).map { orderLine(it) }
                val tail = if (all.size > MAX_ROWS) "\n  ... и ещё ${all.size - MAX_ROWS}" else ""
                "заказы (по убыванию суммы), всего ${all.size}:\n" + shown.joinToString("\n") + tail
            }
            else -> throw CommandException("используйте: list masters  или  list orders")
        }
    }

    /** find <idМастера> <сумма>: способ 2, @Query с параметрами. */
    private suspend fun find(parts: List<String>): String {
        val masterId = longArg(parts, 1, "id мастера")
        val minCost = doubleArg(parts, 2, "сумма")
        val found = orders.findExpensiveByMaster(masterId, minCost)
        return "заказы мастера $masterId дороже ${money(minCost)} руб.: ${found.size}\n" +
            found.take(MAX_ROWS).joinToString("\n") { orderLine(it) }
    }

    /** stat <idМастера>: агрегат SUM (выручка). */
    private suspend fun stat(parts: List<String>): String {
        val masterId = longArg(parts, 1, "id мастера")
        val master = masters.getById(masterId) ?: throw CommandException("мастер с id=$masterId не найден")
        val revenue = orders.revenueOfMaster(masterId) ?: 0.0
        return "выручка мастера ${master.name}: ${money(revenue)} руб."
    }

    private suspend fun join(): String {
        val rows = orders.ordersWithMasters()
        return "JOIN заказов и мастеров, строк: ${rows.size}\n" +
            rows.take(MAX_ROWS).joinToString("\n") {
                "  заказ #${it.orderId} | ${it.car} | ${money(it.cost)} руб. | ${fmt(it.date)} | мастер: ${it.masterName}"
            }
    }

    /** watch <idМастера>: подписка на Flow. Каждое изменение таблицы приводит к новому выводу. */
    private fun watch(parts: List<String>): String {
        val masterId = longArg(parts, 1, "id мастера")
        watchJob?.cancel()
        watchJob = scope.launch {
            orders.observeByMaster(masterId).collect { list ->
                print("  [Flow] заказов мастера $masterId: ${list.size}, на сумму ${money(list.sumOf { it.cost })} руб.")
            }
        }
        return "подписка на Flow оформлена"
    }

    /** dump: содержимое таблиц (аналог просмотра в Database Inspector). */
    private suspend fun dump(): String {
        val m = masters.getAll()
        val o = orders.getAll()
        return "таблица masters (${m.size} строк):\n" + m.joinToString("\n") { masterLine(it) } +
            "\nтаблица orders (${o.size} строк, показаны первые $MAX_ROWS):\n" + o.take(MAX_ROWS).joinToString("\n") { orderLine(it) }
    }

    /** bench <idМастера> <сумма>: сравнение find через filter() и через @Query. */
    private suspend fun bench(parts: List<String>): String {
        val masterId = longArg(parts, 1, "id мастера")
        val minCost = doubleArg(parts, 2, "сумма")
        val total = orders.count()
        val runs = 20
        var viaFilter = 0
        var viaQuery = 0
        orders.getAll()   // прогрев: первый запрос открывает базу и кэширует план
        orders.findExpensiveByMaster(masterId, minCost)
        val filterTotal = measureTimeMillis {
            repeat(runs) { viaFilter = orders.getAll().filter { it.masterId == masterId && it.cost > minCost }.size }
        }
        val queryTotal = measureTimeMillis {
            repeat(runs) { viaQuery = orders.findExpensiveByMaster(masterId, minCost).size }
        }
        val filterMs = filterTotal.toDouble() / runs
        val queryMs = queryTotal.toDouble() / runs
        return "сравнение способов find на $total заказах (среднее за $runs запусков):\n" +
            String.format(Locale.ROOT, "  getAll().filter { }: %.2f мс (всего %d мс), найдено %d\n", filterMs, filterTotal, viaFilter) +
            String.format(Locale.ROOT, "  @Query с параметрами: %.2f мс (всего %d мс), найдено %d\n", queryMs, queryTotal, viaQuery) +
            String.format(Locale.ROOT, "  @Query быстрее в %.1f раза", filterMs / queryMs)
    }

    companion object {
        private const val MAX_ROWS = 8
    }
}
