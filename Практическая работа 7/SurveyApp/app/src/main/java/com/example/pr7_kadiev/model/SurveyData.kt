package com.example.pr7_kadiev.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Все ответы анкеты. Parcelable: объект передаётся между экранами через Intent
 * и без потерь хранится в ViewModel.
 */
@Parcelize
data class SurveyData(
    val fullName: String = "",
    val birthDate: String = "",
    val email: String = "",
    val phone: String = "",
    val city: String = "",
    val contactMethod: String = "",   // EMAIL, PHONE, MESSENGER или пусто
    val newsletter: Boolean = false,
    val promo: Boolean = false,
    val consent: Boolean = false,
    val rating: Int = 0,
    val source: String = "",
    val comment: String = "",
    val recommend: Boolean = false
) : Parcelable
