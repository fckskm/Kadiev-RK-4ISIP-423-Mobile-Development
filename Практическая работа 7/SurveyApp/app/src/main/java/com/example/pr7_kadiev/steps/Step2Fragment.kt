package com.example.pr7_kadiev.steps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.pr7_kadiev.R
import com.example.pr7_kadiev.SurveyViewModel
import com.example.pr7_kadiev.Validatable
import com.example.pr7_kadiev.databinding.FragmentStep2Binding

/** Шаг 2: город (выбор из списка), способ связи (радиокнопки), переключатели. */
class Step2Fragment : Fragment(), Validatable {

    private var _binding: FragmentStep2Binding? = null
    private val binding get() = _binding!!
    private val viewModel: SurveyViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStep2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val saved = viewModel.current()

        // Выбор из списка городов
        val cities = resources.getStringArray(R.array.cities)
        binding.actCity.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, cities))
        binding.actCity.setText(saved.city, false)
        binding.actCity.setOnItemClickListener { _, _, position, _ ->
            binding.tilCity.error = null
            viewModel.update { it.copy(city = cities[position]) }
        }

        // Способ связи: хранится как код, а не как текст на экране
        when (saved.contactMethod) {
            "EMAIL" -> binding.rbEmail.isChecked = true
            "PHONE" -> binding.rbPhone.isChecked = true
            "MESSENGER" -> binding.rbMessenger.isChecked = true
        }
        binding.rgContact.setOnCheckedChangeListener { _, checkedId ->
            val code = when (checkedId) {
                R.id.rbEmail -> "EMAIL"
                R.id.rbPhone -> "PHONE"
                R.id.rbMessenger -> "MESSENGER"
                else -> ""
            }
            binding.tvContactError.visibility = View.GONE
            viewModel.update { it.copy(contactMethod = code) }
        }

        binding.switchNewsletter.isChecked = saved.newsletter
        binding.switchPromo.isChecked = saved.promo
        binding.switchConsent.isChecked = saved.consent
        binding.switchNewsletter.setOnCheckedChangeListener { _, checked -> viewModel.update { it.copy(newsletter = checked) } }
        binding.switchPromo.setOnCheckedChangeListener { _, checked -> viewModel.update { it.copy(promo = checked) } }
        binding.switchConsent.setOnCheckedChangeListener { _, checked ->
            binding.tvConsentError.visibility = View.GONE
            viewModel.update { it.copy(consent = checked) }
        }
    }

    override fun validateAndShow(): Boolean {
        val d = viewModel.current()
        binding.tilCity.error = if (d.city.isEmpty()) getString(R.string.error_city) else null
        binding.tvContactError.visibility = if (d.contactMethod.isEmpty()) View.VISIBLE else View.GONE
        binding.tvConsentError.visibility = if (d.consent) View.GONE else View.VISIBLE
        return d.city.isNotEmpty() && d.contactMethod.isNotEmpty() && d.consent
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
