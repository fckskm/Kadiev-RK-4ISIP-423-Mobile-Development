package com.example.pr_kadiev;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Экран 1: ввод цены и скидки, расчёт и переход на второй экран.
 * Связь с XML - через findViewById.
 */
public class MainActivity extends AppCompatActivity {

    // Ключи для передачи данных на второй экран (putExtra / getXxxExtra)
    public static final String EXTRA_NEW_PRICE = "com.example.pr_kadiev.EXTRA_NEW_PRICE";
    public static final String EXTRA_SAVING = "com.example.pr_kadiev.EXTRA_SAVING";

    private static final double MAX_PRICE = 1_000_000_000d;

    private TextInputLayout tilPrice;
    private TextInputLayout tilDiscount;
    private TextInputEditText etPrice;
    private TextInputEditText etDiscount;
    private TextView tvResult;
    private Button btnCalculate;
    private Button btnNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);   // подключаем XML-макет

        // 1. Находим элементы по id
        tilPrice = findViewById(R.id.tilPrice);
        tilDiscount = findViewById(R.id.tilDiscount);
        etPrice = findViewById(R.id.etPrice);
        etDiscount = findViewById(R.id.etDiscount);
        tvResult = findViewById(R.id.tvResult);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnNext = findViewById(R.id.btnNext);

        // 2. Основное событие: клик по кнопкам
        btnCalculate.setOnClickListener(v -> calculate());
        btnNext.setOnClickListener(v -> openDetails());

        // 3. Дополнительное событие варианта 10: проверка поля при уходе фокуса
        etPrice.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                readPrice();
            }
        });
        etDiscount.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                readDiscount();
            }
        });
    }

    /** Читает и проверяет цену. Возвращает null, если ввод некорректен (ошибка показана в поле). */
    private Double readPrice() {
        String text = textOf(etPrice);
        if (TextUtils.isEmpty(text)) {
            tilPrice.setError(getString(R.string.error_price_empty));
            return null;
        }
        Double value = parseNumber(text);
        if (value == null) {
            tilPrice.setError(getString(R.string.error_price_format));
            return null;
        }
        if (value <= 0 || value > MAX_PRICE) {
            tilPrice.setError(getString(R.string.error_price_range));
            return null;
        }
        tilPrice.setError(null);
        return value;
    }

    /** Читает и проверяет скидку (0-100 %). */
    private Double readDiscount() {
        String text = textOf(etDiscount);
        if (TextUtils.isEmpty(text)) {
            tilDiscount.setError(getString(R.string.error_discount_empty));
            return null;
        }
        Double value = parseNumber(text);
        if (value == null) {
            tilDiscount.setError(getString(R.string.error_discount_format));
            return null;
        }
        if (value < 0 || value > 100) {
            tilDiscount.setError(getString(R.string.error_discount_range));
            return null;
        }
        tilDiscount.setError(null);
        return value;
    }

    /** Безопасный разбор числа: запятая допускается, мусор не приводит к вылету. */
    private Double parseNumber(String text) {
        try {
            return Double.parseDouble(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    /** Проверяет ввод и считает. Возвращает true, если расчёт выполнен. */
    private boolean calculate() {
        Double price = readPrice();
        Double discount = readDiscount();
        if (price == null || discount == null) {
            showMessage(getString(R.string.snackbar_fix_errors));
            return false;
        }
        double newPrice = DiscountCalculator.newPrice(price, discount);
        double saving = DiscountCalculator.saving(price, discount);
        tvResult.setTag(new double[]{newPrice, saving});
        tvResult.setText(getString(R.string.result_format,
                MoneyFormatter.format(getResources(), newPrice),
                MoneyFormatter.format(getResources(), saving)));
        return true;
    }

    /** Кнопка «Далее»: открывает второй экран и передаёт результаты. */
    private void openDetails() {
        if (!calculate()) {
            return;
        }
        double[] values = (double[]) tvResult.getTag();
        Intent intent = new Intent(this, SecondActivity.class);   // явный Intent
        intent.putExtra(EXTRA_NEW_PRICE, values[0]);
        intent.putExtra(EXTRA_SAVING, values[1]);
        startActivity(intent);
    }

    private void showMessage(String message) {
        View root = findViewById(android.R.id.content);
        Snackbar.make(root, message, Snackbar.LENGTH_LONG).show();
    }
}
