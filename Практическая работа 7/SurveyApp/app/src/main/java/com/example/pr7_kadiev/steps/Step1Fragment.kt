package com.example.pr7_kadiev.steps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.pr7_kadiev.R
import com.example.pr7_kadiev.SurveyViewModel
import com.example.pr7_kadiev.Validatable
import com.example.pr7_kadiev.databinding.FragmentStep1Binding
import com.example.pr7_kadiev.model.Validators

/** Шаг 1: ФИО, дата рождения, почта, телефон. */
class Step1Fragment : Fragment(), Validatable {

    private var _binding: FragmentStep1Binding? = null
    private val binding get() = _binding!!
    private val viewModel: SurveyViewModel by activityViewModels()

    /** Защита от рекурсии: пока мы сами меняем текст в форматировщике, второй раз он не срабатывает. */
    private var formatting = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStep1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Сначала подставляем сохранённые значения, потом подключаем TextWatcher'ы
        val saved = viewModel.current()
        binding.etFullName.setText(saved.fullName)
        binding.etBirth.setText(saved.birthDate)
        binding.etEmail.setText(saved.email)
        binding.etPhone.setText(saved.phone)

        // TextWatcher 1 (форматирование): автоматические точки в дате ДД.ММ.ГГГГ
        binding.etBirth.doAfterTextChanged { editable ->
            if (formatting || editable == null) return@doAfterTextChanged
            val digits = editable.toString().filter { it.isDigit() }
            val formatted = Validators.formatBirth(digits)
            if (formatted != editable.toString()) {
                formatting = true
                editable.replace(0, editable.length, formatted)
                formatting = false
            }
            binding.tilBirth.error =
                if (formatted.length == 10 && !Validators.isBirthDate(formatted)) getString(R.string.error_birth) else null
            viewModel.update { it.copy(birthDate = formatted) }
        }

        // TextWatcher 2 (проверка в реальном времени): электронная почта
        binding.etEmail.doAfterTextChanged { editable ->
            val text = editable?.toString().orEmpty().trim()
            binding.tilEmail.error =
                if (text.isNotEmpty() && !Validators.isEmail(text)) getString(R.string.error_email) else null
            viewModel.update { it.copy(email = text) }
        }

        // TextWatcher 3 (проверка в реальном времени): телефон
        binding.etPhone.doAfterTextChanged { editable ->
            val text = editable?.toString().orEmpty().trim()
            binding.tilPhone.error =
                if (text.isNotEmpty() && !Validators.isPhone(text)) getString(R.string.error_phone) else null
            viewModel.update { it.copy(phone = text) }
        }

        binding.etFullName.doAfterTextChanged { editable ->
            val text = editable?.toString().orEmpty().trim()
            binding.tilFullName.error = null
            viewModel.update { it.copy(fullName = text) }
        }
    }

    override fun validateAndShow(): Boolean {
        val d = viewModel.current()
        var firstBad: View? = null
        fun mark(view: View) { if (firstBad == null) firstBad = view }

        binding.tilFullName.error = when {
            d.fullName.isEmpty() -> getString(R.string.error_full_name_empty)
            !Validators.isFullName(d.fullName) -> getString(R.string.error_full_name)
            else -> null
        }
        if (binding.tilFullName.error != null) mark(binding.etFullName)

        binding.tilBirth.error = when {
            d.birthDate.isEmpty() -> getString(R.string.error_birth_empty)
            !Validators.isBirthDate(d.birthDate) -> getString(R.string.error_birth)
            else -> null
        }
        if (binding.tilBirth.error != null) mark(binding.etBirth)

        binding.tilEmail.error = when {
            d.email.isEmpty() -> getString(R.string.error_email_empty)
            !Validators.isEmail(d.email) -> getString(R.string.error_email)
            else -> null
        }
        if (binding.tilEmail.error != null) mark(binding.etEmail)

        binding.tilPhone.error = when {
            d.phone.isEmpty() -> getString(R.string.error_phone_empty)
            !Validators.isPhone(d.phone) -> getString(R.string.error_phone)
            else -> null
        }
        if (binding.tilPhone.error != null) mark(binding.etPhone)

        firstBad?.requestFocus()
        return firstBad == null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null   // фрагмент живёт дольше своего представления: ссылку на View нужно обнулить
    }
}
