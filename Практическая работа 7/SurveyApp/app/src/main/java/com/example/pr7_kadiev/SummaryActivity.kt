package com.example.pr7_kadiev

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import com.example.pr7_kadiev.databinding.ActivitySummaryBinding
import com.example.pr7_kadiev.model.SurveyData
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

/** Экран 3: итоговая сводка, экспорт (ACTION_SEND и CreateDocument). */
class SummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySummaryBinding
    private val viewModel: SurveyViewModel by viewModels()
    private var report: String = ""

    // Activity Result API нужно регистрировать при создании Activity, а не внутри обработчика клика
    private val createDocument = registerForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) {
            showMessage(getString(R.string.error_save_cancelled))   // пользователь закрыл выбор файла
        } else {
            writeReport(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val data = IntentCompat.getParcelableExtra(intent, EXTRA_DATA, SurveyData::class.java)
        if (data == null) {
            binding.tvSummary.setText(R.string.summary_no_data)
            binding.btnShare.isEnabled = false
            binding.btnSave.isEnabled = false
        } else {
            report = buildReport(this, data)
            binding.tvSummary.text = report
        }

        binding.btnShare.setOnClickListener { share() }
        binding.btnSave.setOnClickListener { createDocument.launch(getString(R.string.file_name)) }
        binding.btnEdit.setOnClickListener { finish() }   // вернёмся на последний шаг, данные не потеряны
        binding.btnNew.setOnClickListener {
            viewModel.clearDraft()
            val intent = Intent(this, WelcomeActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }
    }

    /** Неявный Intent ACTION_SEND: если подходящего приложения нет, показываем сообщение, а не падаем. */
    private fun share() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_subject))
            putExtra(Intent.EXTRA_TEXT, report)
        }
        try {
            startActivity(Intent.createChooser(send, getString(R.string.share_chooser)))
        } catch (e: ActivityNotFoundException) {
            showMessage(getString(R.string.error_no_app))
        }
    }

    /** Запись файла выполняется вне главного потока. */
    private fun writeReport(uri: Uri) {
        lifecycleScope.launch {
            val error = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openOutputStream(uri)?.use { it.write(report.toByteArray(Charsets.UTF_8)) }
                    null
                } catch (e: IOException) {
                    e.message ?: "ошибка ввода-вывода"
                } catch (e: SecurityException) {
                    e.message ?: "нет доступа к файлу"
                }
            }
            showMessage(if (error == null) getString(R.string.save_done) else getString(R.string.error_save_failed, error))
        }
    }

    private fun showMessage(text: String) {
        Snackbar.make(binding.root, text, Snackbar.LENGTH_LONG).show()
    }

    companion object {
        const val EXTRA_DATA = "com.example.pr7_kadiev.EXTRA_DATA"

        /** Текст сводки: используется и на экране, и при экспорте. */
        fun buildReport(context: Context, d: SurveyData): String {
            val empty = context.getString(R.string.empty_value)
            fun yesNo(value: Boolean) = context.getString(if (value) R.string.yes else R.string.no)
            fun line(labelRes: Int, value: String) = context.getString(labelRes) + ": " + value.ifEmpty { empty }
            val contact = when (d.contactMethod) {
                "EMAIL" -> context.getString(R.string.contact_email)
                "PHONE" -> context.getString(R.string.contact_phone)
                "MESSENGER" -> context.getString(R.string.contact_messenger)
                else -> ""
            }
            return listOf(
                line(R.string.label_full_name, d.fullName),
                line(R.string.label_birth_date, d.birthDate),
                line(R.string.label_email, d.email),
                line(R.string.label_phone, d.phone),
                line(R.string.label_city, d.city),
                line(R.string.label_contact, contact),
                line(R.string.label_newsletter, yesNo(d.newsletter)),
                line(R.string.label_promo, yesNo(d.promo)),
                line(R.string.label_consent, yesNo(d.consent)),
                line(R.string.label_rating, context.getString(R.string.rating_value, d.rating)),
                line(R.string.label_source, d.source),
                line(R.string.label_comment, d.comment),
                line(R.string.label_recommend, yesNo(d.recommend))
            ).joinToString("\n")
        }
    }
}
