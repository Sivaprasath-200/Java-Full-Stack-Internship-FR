package com.supplychain.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class DataUtils {

    private DataUtils() {
    }

    public static String formatCurrency(BigDecimal amount, String symbol) {
        if (amount == null) {
            return symbol + "0.00";
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.US);
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(2);
        return symbol + nf.format(amount);
    }

    public static BigDecimal calculatePercentage(double part, double total) {
        if (total <= 0.0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf((part / total) * 100.0)
                .setScale(1, RoundingMode.HALF_UP);
    }

    public static BigDecimal safeBigDecimal(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
