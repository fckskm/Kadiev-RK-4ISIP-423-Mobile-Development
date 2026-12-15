package com.example.roomlab

import android.os.Bundle
import android.util.Log
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.roomlab.data.AppDatabase
import com.example.roomlab.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Экран-консоль: команды вводятся вручную или выполняются из скрипта res/raw/script.txt. */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var console: Console
    private var firstOutput = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        console = Console(AppDatabase.get(this), lifecycleScope) { appendLine(it) }

        binding.btnRun.setOnClickListener { runCommand() }
        binding.etCommand.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) runCommand()
            true
        }
        binding.btnScript.setOnClickListener { runScript() }
        binding.btnReset.setOnClickListener { runLine("reset") }

        if (intent.getBooleanExtra(EXTRA_AUTORUN, false)) runScript()
    }

    private fun runCommand() {
        val line = binding.etCommand.text.toString().trim()
        if (line.isEmpty()) return
        binding.etCommand.text.clear()
        runLine(line)
    }

    private fun runLine(line: String) {
        lifecycleScope.launch {
            appendLine("> $line")
            appendLine(console.execute(line))
        }
    }

    /** Скрипт читается с диска не в главном потоке, затем команды выполняются по очереди. */
    private fun runScript() {
        lifecycleScope.launch {
            val lines = withContext(Dispatchers.IO) {
                resources.openRawResource(R.raw.script).bufferedReader().use { it.readLines() }
            }
            var number = 0
            for (line in lines) {
                if (line.isBlank()) continue
                if (line.startsWith("#")) {
                    appendLine(line)
                    continue
                }
                number++
                appendLine("[$number] > $line")
                appendLine(console.execute(line))
                delay(120)   // даём Flow время выдать новое значение до следующей команды
            }
            appendLine("=== скрипт выполнен: команд $number ===")
        }
    }

    /** Вывод одновременно на экран и в Logcat (тег ROOM_LAB). */
    private fun appendLine(text: String) {
        if (firstOutput) {
            binding.tvLog.text = ""
            firstOutput = false
        }
        binding.tvLog.append(text + "\n")
        text.split("\n").forEach { Log.d(TAG, it) }
        binding.scrollLog.post { binding.scrollLog.fullScroll(android.view.View.FOCUS_DOWN) }
    }

    companion object {
        const val TAG = "ROOM_LAB"
        const val EXTRA_AUTORUN = "autorun"
    }
}
