package com.example.pr7_kadiev

/** Шаг анкеты умеет проверить себя и показать ошибки в своих полях. */
interface Validatable {
    /** true, если все обязательные поля шага заполнены верно. */
    fun validateAndShow(): Boolean
}
