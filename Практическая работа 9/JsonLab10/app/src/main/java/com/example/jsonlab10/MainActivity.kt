package com.example.jsonlab10

import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.jsonlab10.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.gson.JsonParseException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val adapter = OrderAdapter()

    /** Полный список заказов (источник правды). На экране может быть показана его часть. */
    private var allOrders: MutableList<Order> = mutableListOf()
    /** То, что сейчас показано: после фильтра и/или сортировки. */
    private var shown: List<Order> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = adapter

        binding.btnFilter.setOnClickListener { applyFilter() }
        binding.etFilter.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) applyFilter()
            true
        }
        binding.btnSort.setOnClickListener { show(shown.sortedByDescending { it.total }) }
        binding.btnReset.setOnClickListener {
            binding.etFilter.text?.clear()
            binding.tvInfo.text = ""
            show(allOrders.toList())
        }
        binding.btnAdd.setOnClickListener { addOrder() }
        binding.btnSave.setOnClickListener { saveAndReadBack() }

        // Ошибка в поле исчезает, как только пользователь начинает вводить текст
        listOf(
            binding.etNumber to binding.tilNumber, binding.etTotal to binding.tilTotal,
            binding.etName to binding.tilName, binding.etCity to binding.tilCity,
            binding.etItems to binding.tilItems, binding.etFilter to binding.tilFilter
        ).forEach { (edit, layout) -> edit.doAfterTextChanged { layout.error = null } }

        loadFromRaw()
    }

    /** Чтение res/raw/data.json выполняется вне главного потока. */
    private fun loadFromRaw() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    val json = resources.openRawResource(R.raw.data).bufferedReader(Charsets.UTF_8).use { it.readText() }
                    OrderParser.parse(json)
                }
                allOrders = response.orders.toMutableList()
                show(allOrders.toList())
            } catch (e: JsonParseException) {
                binding.tvInfo.text = getString(R.string.error_parse, e.message ?: "")
            } catch (e: IOException) {
                binding.tvInfo.text = getString(R.string.error_file, e.message ?: "")
            }
        }
    }

    private fun show(list: List<Order>) {
        shown = list
        adapter.submit(list)
        binding.tvSum.text = getString(R.string.sum_format, money(OrderParser.sum(allOrders)))
        refreshJson()
    }

    /** Фильтр: в списке остаются заказы, у которых total строго больше введённого числа. */
    private fun applyFilter() {
        val text = binding.etFilter.text?.toString().orEmpty().trim().replace(',', '.')
        binding.tilFilter.error = null
        if (text.isEmpty()) {
            binding.tilFilter.error = getString(R.string.error_filter_empty)
            return
        }
        val threshold = text.toDoubleOrNull()
        if (threshold == null) {
            binding.tilFilter.error = getString(R.string.error_filter_number)
            return
        }
        val result = allOrders.filter { it.total > threshold }
        show(result)
        binding.tvInfo.text =
            if (result.isEmpty()) getString(R.string.msg_filter_none, money(threshold))
            else getString(R.string.msg_filtered, money(threshold), result.size, money(OrderParser.sum(result)))
    }

    private fun addOrder() {
        val number = binding.etNumber.text?.toString().orEmpty().trim()
        val totalText = binding.etTotal.text?.toString().orEmpty().trim().replace(',', '.')
        val name = binding.etName.text?.toString().orEmpty().trim()
        val city = binding.etCity.text?.toString().orEmpty().trim()
        val itemsText = binding.etItems.text?.toString().orEmpty().trim()

        var valid = true
        fun check(layout: com.google.android.material.textfield.TextInputLayout, ok: Boolean, message: Int = R.string.error_required) {
            layout.error = if (ok) null else getString(message)
            if (!ok) valid = false
        }
        check(binding.tilNumber, number.isNotEmpty())
        val total = totalText.toDoubleOrNull()
        if (totalText.isEmpty()) check(binding.tilTotal, false)
        else check(binding.tilTotal, total != null && total >= 0, R.string.error_number)
        check(binding.tilName, name.isNotEmpty())
        check(binding.tilCity, city.isNotEmpty())
        check(binding.tilItems, itemsText.isNotEmpty())
        if (!valid || total == null) return

        val items = itemsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val nextId = (allOrders.maxOfOrNull { it.id } ?: 0) + 1
        allOrders.add(Order(nextId, number, total, false, Customer(name, city), items))

        listOf(binding.etNumber, binding.etTotal, binding.etName, binding.etCity, binding.etItems).forEach { it.text?.clear() }
        show(allOrders.toList())
        binding.tvInfo.text = getString(R.string.msg_added)
    }

    /** Список -> JSON с отступами: на экран и в Logcat. */
    private fun refreshJson() {
        val json = OrderParser.toJson(allOrders)
        binding.tvJson.text = json
        Log.d(TAG, json)
    }

    /** Дополнительно: запись JSON в filesDir, чтение обратно и показ прочитанного. */
    private fun saveAndReadBack() {
        val json = OrderParser.toJson(allOrders)
        lifecycleScope.launch {
            try {
                val (size, back) = withContext(Dispatchers.IO) {
                    val file = File(filesDir, "orders.json")
                    file.writeText(json, Charsets.UTF_8)
                    file.length() to file.readText(Charsets.UTF_8)
                }
                // прочитанное снова разбираем Gson, чтобы убедиться, что файл корректен
                val parsed = OrderParser.parse(back)
                binding.tvFileTitle.visibility = View.VISIBLE
                binding.tvFile.visibility = View.VISIBLE
                binding.tvFile.text = back
                Log.d(TAG, "файл orders.json: $size байт, заказов: ${parsed.orders.size}")
                Snackbar.make(binding.root, getString(R.string.msg_saved, size.toInt()), Snackbar.LENGTH_SHORT).show()
            } catch (e: IOException) {
                Snackbar.make(binding.root, getString(R.string.error_file, e.message ?: ""), Snackbar.LENGTH_LONG).show()
            } catch (e: JsonParseException) {
                Snackbar.make(binding.root, getString(R.string.error_parse, e.message ?: ""), Snackbar.LENGTH_LONG).show()
            }
        }
    }

    companion object {
        private const val TAG = "JSON_LAB"
    }
}
