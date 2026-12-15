package com.example.httplab10

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.httplab10.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLoad.setOnClickListener { load() }
        binding.etUserId.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) load()
            true
        }
    }

    private fun load() {
        val text = binding.etUserId.text?.toString().orEmpty().trim()
        binding.tilUserId.error = null

        // Проверка ввода: пустой запрос в сеть не отправляется
        if (text.isEmpty()) {
            binding.tilUserId.error = getString(R.string.error_empty)
            return
        }
        val userId = text.toIntOrNull()
        if (userId == null) {
            binding.tilUserId.error = getString(R.string.error_not_number)
            return
        }

        setLoading(true)
        binding.tvStatus.setText(R.string.status_loading)
        binding.tvCount.text = ""
        binding.tvAlbums.text = ""

        // Корутина привязана к жизненному циклу Activity; сеть выполняется на Dispatchers.IO
        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) { AlbumApi.fetchAlbums(userId) }
                binding.tvStatus.text = getString(R.string.status_code, result.code, result.message.ifEmpty { "OK" })
                if (!result.isSuccess) {
                    binding.tvCount.text = getString(R.string.error_http, result.code, result.message)
                } else {
                    val titles = withContext(Dispatchers.Default) { AlbumApi.parseTitles(result.body) }
                    binding.tvCount.text = getString(R.string.count_format, titles.size)
                    binding.tvAlbums.text =
                        if (titles.isEmpty()) getString(R.string.empty_result)
                        else titles.mapIndexed { i, t -> "${i + 1}. $t" }.joinToString("\n")
                }
            } catch (e: IOException) {
                // нет сети, таймаут, неизвестный хост: приложение не падает, а сообщает об ошибке
                binding.tvStatus.text = getString(R.string.error_network, e.message ?: e.javaClass.simpleName)
            } catch (e: JSONException) {
                binding.tvStatus.text = getString(R.string.error_parse)
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        binding.progress.visibility = if (loading) View.VISIBLE else View.INVISIBLE
        binding.btnLoad.isEnabled = !loading
    }
}
