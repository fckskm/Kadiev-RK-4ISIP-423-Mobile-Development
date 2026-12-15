package com.example.httplab10

import org.json.JSONArray
import org.json.JSONException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/** Результат HTTP-запроса: код ответа, его текст и тело (тело пустое при ошибке). */
data class HttpResult(val code: Int, val message: String, val body: String) {
    val isSuccess: Boolean get() = code in 200..299
}

/** Работа с сетью. Все методы блокирующие, поэтому вызывать их нужно только вне главного потока. */
object AlbumApi {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/albums"

    /** GET https://jsonplaceholder.typicode.com/albums?userId={userId} */
    @Throws(IOException::class)
    fun fetchAlbums(userId: Int): HttpResult {
        val url = URL("$BASE_URL?userId=$userId")   // только https: cleartext запрещён в манифесте
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val code = connection.responseCode          // здесь выполняется запрос
            val message = connection.responseMessage ?: ""
            // при 4xx/5xx тело лежит в errorStream, а inputStream бросит исключение
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            return HttpResult(code, message, if (code in 200..299) body else "")
        } finally {
            connection.disconnect()
        }
    }

    /** Достаёт названия альбомов (поле title) из JSON-массива. */
    @Throws(JSONException::class)
    fun parseTitles(json: String): List<String> {
        val array = JSONArray(json)
        return List(array.length()) { array.getJSONObject(it).getString("title") }
    }
}
