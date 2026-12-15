package com.example.pr7_kadiev.steps

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.pr7_kadiev.R
import com.example.pr7_kadiev.SurveyViewModel
import com.example.pr7_kadiev.Validatable
import com.example.pr7_kadiev.databinding.FragmentStep3Binding

/** Шаг 3: оценка, источник, комментарий со счётчиком, рекомендация. */
class Step3Fragment : Fragment(), Validatable {

    private var _binding: FragmentStep3Binding? = null
    private val binding get() = _binding!!
    private val viewModel: SurveyViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStep3Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val saved = viewModel.current()

        binding.ratingBar.rating = saved.rating.toFloat()
        binding.ratingBar.setOnRatingBarChangeListener { _, rating, _ ->
            binding.tvRatingError.visibility = View.GONE
            viewModel.update { it.copy(rating = rating.toInt()) }
        }

        val sources = resources.getStringArray(R.array.sources)
        binding.actSource.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, sources))
        binding.actSource.setText(saved.source, false)
        binding.actSource.setOnItemClickListener { _, _, position, _ ->
            binding.tilSource.error = null
            viewModel.update { it.copy(source = sources[position]) }
        }

        binding.etComment.setText(saved.comment)
        // TextWatcher: сохраняем комментарий; счётчик символов показывает сам TextInputLayout
        binding.etComment.doAfterTextChanged { editable ->
            viewModel.update { it.copy(comment = editable?.toString().orEmpty()) }
        }

        binding.switchRecommend.isChecked = saved.recommend
        binding.switchRecommend.setOnCheckedChangeListener { _, checked -> viewModel.update { it.copy(recommend = checked) } }
    }

    override fun validateAndShow(): Boolean {
        val d = viewModel.current()
        binding.tvRatingError.visibility = if (d.rating in 1..5) View.GONE else View.VISIBLE
        binding.tilSource.error = if (d.source.isEmpty()) getString(R.string.error_source) else null
        return d.rating in 1..5 && d.source.isNotEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
