package com.example.pr7_kadiev

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.pr7_kadiev.databinding.ActivityWelcomeBinding
import com.google.android.material.snackbar.Snackbar

/** Экран 1: приветствие, переключатель темы, продолжение черновика. */
class WelcomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWelcomeBinding
    private val viewModel: SurveyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Переключатель темы: положение берётся из фактической конфигурации
        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        binding.switchDark.isChecked = isNight
        binding.switchDark.setOnCheckedChangeListener { button, checked ->
            if (button.isPressed) {
                val mode = if (checked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                getSharedPreferences(SurveyApp.PREFS, MODE_PRIVATE).edit().putInt(SurveyApp.KEY_NIGHT, mode).apply()
                AppCompatDelegate.setDefaultNightMode(mode)
            }
        }

        binding.btnStart.setOnClickListener {
            startActivity(Intent(this, SurveyActivity::class.java))   // явный Intent
        }
        binding.btnClear.setOnClickListener {
            viewModel.clearDraft()
            Snackbar.make(binding.root, R.string.draft_cleared, Snackbar.LENGTH_SHORT).show()
        }

        // Состояние черновика обновляется, когда файл прочитан и при любом изменении данных
        viewModel.progress.observe(this) { renderDraft() }
        viewModel.loaded.observe(this) { renderDraft() }
    }

    private fun renderDraft() {
        val percent = viewModel.progress.value ?: 0
        val hasDraft = percent > 0 || viewModel.current().fullName.isNotEmpty() || viewModel.current().comment.isNotEmpty()
        if (hasDraft) {
            binding.tvDraftInfo.text = getString(R.string.welcome_draft_info, percent)
            binding.btnStart.setText(R.string.welcome_continue)
            binding.btnClear.visibility = View.VISIBLE
        } else {
            binding.tvDraftInfo.setText(R.string.welcome_no_draft)
            binding.btnStart.setText(R.string.welcome_start)
            binding.btnClear.visibility = View.GONE
        }
    }
}
