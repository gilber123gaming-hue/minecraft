package com.economy.plugin;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberFormatUtil {
    private static final double THOUSAND = 1000.0;
    private static final double MILLION = 1000000.0;
    private static final double BILLION = 1.0E9;
    private static final double TRILLION = 1.0E12;

    public static String format(double amount) {
        boolean negative = amount < 0.0;
        double abs = Math.abs((double)amount);
        Object result = abs >= 1.0E12 ? NumberFormatUtil.trim(abs / 1.0E12) + "T" : (abs >= 1.0E9 ? NumberFormatUtil.trim(abs / 1.0E9) + "B" : (abs >= 1000000.0 ? NumberFormatUtil.trim(abs / 1000000.0) + "M" : (abs >= 1000.0 ? NumberFormatUtil.trim(abs / 1000.0) + "K" : NumberFormatUtil.trim(abs))));
        return negative ? "-" + result : result;
    }

    public static String format(long amount) {
        return NumberFormatUtil.format((double)amount);
    }

    private static String trim(double value) {
        BigDecimal bd = BigDecimal.valueOf((double)value).setScale(2, RoundingMode.DOWN);
        return bd.stripTrailingZeros().toPlainString();
    }
}
