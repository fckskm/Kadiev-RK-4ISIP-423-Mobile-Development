package com.example.pr_kadiev;

import android.content.res.Resources;

/**
 * Форматирование суммы в виде «1 249 рублей 50 копеек» с правильным склонением
 * (ресурсы plurals: rubles и kopecks).
 */
public final class MoneyFormatter {

    private MoneyFormatter() {
    }

    public static String format(Resources resources, double amount) {
        // переводим в копейки и округляем, чтобы не копить ошибки double
        long totalKopecks = Math.round(amount * 100);
        int rubles = (int) (totalKopecks / 100);
        int kopecks = (int) (totalKopecks % 100);

        String rublesText = resources.getQuantityString(R.plurals.rubles, rubles, rubles);
        if (kopecks == 0) {
            return rublesText;
        }
        String kopecksText = resources.getQuantityString(R.plurals.kopecks, kopecks, kopecks);
        return rublesText + " " + kopecksText;
    }
}
