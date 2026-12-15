package com.example.pr7_kadiev.model

import android.util.Patterns
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Правила проверки полей анкеты (чистые функции без Android-контекста). */
object Validators {

    const val STEP_COUNT = 3
    private const val TOTAL_FIELDS = 9

    fun isFullName(text: String): Boolean {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        return words.size >= 2 && words.all { word -> word.length >= 2 && word.any { it.isLetter() } }
    }

    /** Дата вида ДД.ММ.ГГГГ: существующая, не в будущем, не раньше 1900 года. */
    fun isBirthDate(text: String): Boolean {
        if (text.length != 10) return false
        val format = SimpleDateFormat("dd.MM.yyyy", Locale.ROOT)
        format.isLenient = false
        return try {
            val date = format.parse(text) ?: return false
            val year = text.substring(6).toInt()
            year >= 1900 && !date.after(Date())
        } catch (e: ParseException) {
            false
        }
    }

    fun isEmail(text: String): Boolean = Patterns.EMAIL_ADDRESS.matcher(text.trim()).matches()

    /** Телефон: 10 цифр или 11 цифр, начинающихся с 7 или 8. */
    fun isPhone(text: String): Boolean {
        val digits = text.filter { it.isDigit() }
        return digits.length == 10 || (digits.length == 11 && (digits.startsWith("7") || digits.startsWith("8")))
    }

    /** Превращает набор цифр в строку ДД.ММ.ГГГГ (точки ставятся автоматически). */
    fun formatBirth(digits: String): String {
        val d = digits.take(8)
        val sb = StringBuilder()
        for (i in d.indices) {
            if (i == 2 || i == 4) sb.append('.')
            sb.append(d[i])
        }
        return sb.toString()
    }

    fun isStep1Valid(d: SurveyData) =
        isFullName(d.fullName) && isBirthDate(d.birthDate) && isEmail(d.email) && isPhone(d.phone)

    fun isStep2Valid(d: SurveyData) = d.city.isNotEmpty() && d.contactMethod.isNotEmpty() && d.consent

    fun isStep3Valid(d: SurveyData) = d.rating in 1..5 && d.source.isNotEmpty()

    /** Номер первого шага (с нуля), который заполнен неверно, либо -1. */
    fun firstInvalidStep(d: SurveyData): Int = when {
        !isStep1Valid(d) -> 0
        !isStep2Valid(d) -> 1
        !isStep3Valid(d) -> 2
        else -> -1
    }

    /** Общий прогресс заполнения в процентах: считаются заполненные корректно поля. */
    fun progress(d: SurveyData): Int {
        var done = 0
        if (isFullName(d.fullName)) done++
        if (isBirthDate(d.birthDate)) done++
        if (isEmail(d.email)) done++
        if (isPhone(d.phone)) done++
        if (d.city.isNotEmpty()) done++
        if (d.contactMethod.isNotEmpty()) done++
        if (d.consent) done++
        if (d.rating in 1..5) done++
        if (d.source.isNotEmpty()) done++
        return done * 100 / TOTAL_FIELDS
    }
}
