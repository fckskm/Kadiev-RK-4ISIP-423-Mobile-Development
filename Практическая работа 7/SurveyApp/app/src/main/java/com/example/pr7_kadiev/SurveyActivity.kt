package com.example.pr7_kadiev

import android.content.Intent
import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.pr7_kadiev.databinding.ActivitySurveyBinding
import com.example.pr7_kadiev.model.Validators
import com.example.pr7_kadiev.steps.Step1Fragment
import com.example.pr7_kadiev.steps.Step2Fragment
import com.example.pr7_kadiev.steps.Step3Fragment
import com.google.android.material.snackbar.Snackbar

/** Экран 2: многошаговая анкета. Шаги - фрагменты с общей ViewModel. */
class SurveyActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySurveyBinding
    private val viewModel: SurveyViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySurveyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPrev.setOnClickListener { goBack() }
        binding.btnNext.setOnClickListener { goForward() }

        // Системная кнопка «Назад» возвращает на предыдущий шаг, а с первого шага закрывает экран
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = goBack()
        })

        // Форму показываем после чтения черновика, иначе поля сначала были бы пустыми
        viewModel.loaded.observe(this) { loaded ->
            if (loaded) {
                viewModel.step.observe(this) { showStep(it) }
                viewModel.progress.observe(this) { percent ->
                    binding.progressFill.setProgressCompat(percent, true)
                    binding.tvProgress.text = getString(R.string.progress_format, percent)
                }
            }
        }
    }

    private fun showStep(index: Int) {
        val titles = intArrayOf(R.string.step1_title, R.string.step2_title, R.string.step3_title)
        binding.tvStepTitle.text = getString(
            R.string.step_format, index + 1, Validators.STEP_COUNT, getString(titles[index])
        )
        binding.btnPrev.setText(R.string.btn_back)
        binding.btnNext.setText(if (index == Validators.STEP_COUNT - 1) R.string.btn_finish else R.string.btn_next)

        val tag = "step$index"
        if (supportFragmentManager.findFragmentByTag(tag)?.isVisible == true) return
        val fragment: Fragment = when (index) {
            0 -> Step1Fragment()
            1 -> Step2Fragment()
            else -> Step3Fragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, fragment, tag)
            .commit()
    }

    private fun currentStepFragment(): Validatable? =
        supportFragmentManager.findFragmentById(R.id.container) as? Validatable

    private fun goBack() {
        val step = viewModel.step.value ?: 0
        if (step == 0) finish() else viewModel.prevStep()   // введённые данные остаются в ViewModel
    }

    private fun goForward() {
        val valid = currentStepFragment()?.validateAndShow() ?: true
        if (!valid) {
            Snackbar.make(binding.root, R.string.snackbar_fix_errors, Snackbar.LENGTH_SHORT).show()
            return
        }
        val step = viewModel.step.value ?: 0
        if (step < Validators.STEP_COUNT - 1) {
            viewModel.nextStep()
            return
        }
        // Последний шаг: ещё раз проверяем всю анкету и открываем сводку
        val data = viewModel.current()
        val bad = Validators.firstInvalidStep(data)
        if (bad >= 0) {
            viewModel.goToStep(bad)
            Snackbar.make(binding.root, getString(R.string.snackbar_step_invalid, bad + 1), Snackbar.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, SummaryActivity::class.java)
        intent.putExtra(SummaryActivity.EXTRA_DATA, data)   // Parcelable через Intent
        startActivity(intent)
    }
}
