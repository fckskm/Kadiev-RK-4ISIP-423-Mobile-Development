package com.example.pr_kadiev;

/**
 * Расчёт скидки. Один расчёт - один метод: никакого дублирования формул в Activity.
 */
public final class DiscountCalculator {

    private DiscountCalculator() {
        // утилитный класс: создавать экземпляры не нужно
    }

    /** Новая цена = цена x (1 - скидка / 100). */
    public static double newPrice(double price, double discountPercent) {
        return price * (1 - discountPercent / 100.0);
    }

    /** Экономия = цена - новая цена. */
    public static double saving(double price, double discountPercent) {
        return price - newPrice(price, discountPercent);
    }
}
