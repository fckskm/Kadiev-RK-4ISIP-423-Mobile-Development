package com.example.pr7_kadiev

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.pr7_kadiev.data.SurveyRepository
import com.example.pr7_kadiev.model.SurveyData
import com.example.pr7_kadiev.model.Validators
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Общая ViewModel анкеты: переживает поворот экрана, делится между шагами и сохраняет черновик.
 * В ней нет ссылок на Activity: только Application (через AndroidViewModel) и каталог файлов.
 */
class SurveyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SurveyRepository(application.filesDir)

    private val _data = MutableLiveData(SurveyData())
    val data: LiveData<SurveyData> = _data

    private val _step = MutableLiveData(0)
    val step: LiveData<Int> = _step

    /** true, когда черновик прочитан из файла (или его нет) и можно показывать форму. */
    private val _loaded = MutableLiveData(false)
    val loaded: LiveData<Boolean> = _loaded

    /** Общий прогресс заполнения: пересчитывается при любом изменении данных. */
    val progress: LiveData<Int> = _data.map { Validators.progress(it) }

    private var saveJob: Job? = null

    init {
        viewModelScope.launch {
            val draft = repository.load()
            if (draft != null) {
                _data.value = draft.data
                _step.value = draft.step.coerceIn(0, Validators.STEP_COUNT - 1)
            }
            _loaded.value = true
        }
    }

    fun current(): SurveyData = _data.value ?: SurveyData()

    /** Изменение данных одним действием: ответы шага записываются в общий объект. */
    fun update(change: (SurveyData) -> SurveyData) {
        _data.value = change(current())
        scheduleSave()
    }

    fun goToStep(index: Int) {
        _step.value = index.coerceIn(0, Validators.STEP_COUNT - 1)
        scheduleSave()
    }

    fun nextStep() = goToStep((_step.value ?: 0) + 1)

    fun prevStep() = goToStep((_step.value ?: 0) - 1)

    /** Сохранение с задержкой 300 мс: при быстром вводе пишется только последнее состояние. */
    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(300)
            repository.save(current(), _step.value ?: 0)
        }
    }

    fun clearDraft() {
        saveJob?.cancel()
        _data.value = SurveyData()
        _step.value = 0
        viewModelScope.launch { repository.clear() }
    }
}
