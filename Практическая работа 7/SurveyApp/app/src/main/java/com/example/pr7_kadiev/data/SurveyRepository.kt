package com.example.pr7_kadiev.data

import com.example.pr7_kadiev.model.SurveyData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.IOException

/**
 * Хранилище черновика анкеты в файле во внутренней памяти приложения (filesDir).
 * Все операции ввода-вывода выполняются на Dispatchers.IO, а не в главном потоке.
 * В конструктор передаётся каталог, а не Context, чтобы не держать ссылку на Activity.
 */
class SurveyRepository(private val directory: File) {

    private val draftFile: File get() = File(directory, "survey_draft.json")

    /** Результат чтения: данные анкеты и номер текущего шага. */
    data class Draft(val data: SurveyData, val step: Int)

    suspend fun load(): Draft? = withContext(Dispatchers.IO) {
        if (!draftFile.exists()) return@withContext null
        try {
            val json = JSONObject(draftFile.readText())
            Draft(
                SurveyData(
                    fullName = json.optString("fullName"),
                    birthDate = json.optString("birthDate"),
                    email = json.optString("email"),
                    phone = json.optString("phone"),
                    city = json.optString("city"),
                    contactMethod = json.optString("contactMethod"),
                    newsletter = json.optBoolean("newsletter"),
                    promo = json.optBoolean("promo"),
                    consent = json.optBoolean("consent"),
                    rating = json.optInt("rating"),
                    source = json.optString("source"),
                    comment = json.optString("comment"),
                    recommend = json.optBoolean("recommend")
                ),
                json.optInt("step")
            )
        } catch (e: JSONException) {
            null // повреждённый файл: начинаем с чистой анкеты, а не падаем
        } catch (e: IOException) {
            null
        }
    }

    suspend fun save(data: SurveyData, step: Int) = withContext(Dispatchers.IO) {
        val json = JSONObject()
            .put("fullName", data.fullName)
            .put("birthDate", data.birthDate)
            .put("email", data.email)
            .put("phone", data.phone)
            .put("city", data.city)
            .put("contactMethod", data.contactMethod)
            .put("newsletter", data.newsletter)
            .put("promo", data.promo)
            .put("consent", data.consent)
            .put("rating", data.rating)
            .put("source", data.source)
            .put("comment", data.comment)
            .put("recommend", data.recommend)
            .put("step", step)
        try {
            draftFile.writeText(json.toString())
        } catch (e: IOException) {
            // нет места или нет доступа: черновик не сохранится, но приложение продолжит работу
        }
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        draftFile.delete()
        Unit
    }
}
