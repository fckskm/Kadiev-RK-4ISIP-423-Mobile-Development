package com.example.pr_kadiev;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Экран 2: показывает данные, принятые из MainActivity.
 */
public class SecondActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        TextView tvNewPrice = findViewById(R.id.tvNewPrice);
        TextView tvSaving = findViewById(R.id.tvSaving);
        Button btnBack = findViewById(R.id.btnBack);

        // Второй параметр - значение по умолчанию, если ключа в Intent нет
        double newPrice = getIntent().getDoubleExtra(MainActivity.EXTRA_NEW_PRICE, -1);
        double saving = getIntent().getDoubleExtra(MainActivity.EXTRA_SAVING, -1);

        if (newPrice < 0 || saving < 0) {
            tvNewPrice.setText(R.string.second_no_data);
        } else {
            tvNewPrice.setText(getString(R.string.second_new_price,
                    MoneyFormatter.format(getResources(), newPrice)));
            tvSaving.setText(getString(R.string.second_saving,
                    MoneyFormatter.format(getResources(), saving)));
        }

        // «Назад»: закрываем текущий экран, предыдущий (с введёнными данными) остаётся в стеке
        btnBack.setOnClickListener(v -> finish());
    }
}
