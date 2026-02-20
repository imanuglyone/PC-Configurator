package com.example.pcconfigurator.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

@Component("money")
public class MoneyFormatter {

    private static final Locale RU_LOCALE = new Locale("ru", "RU");

    public String rub(BigDecimal value) {
        return value == null ? "—" : format(value, 2) + " ₽";
    }

    public String rubNoSuffix(BigDecimal value) {
        return value == null ? "—" : format(value, 2);
    }

    public String perRub(BigDecimal value) {
        return value == null ? "0,000 балл/₽" : format(value, 3) + " балл/₽";
    }

    public String number(BigDecimal value, int scale) {
        return value == null ? "0" : format(value, scale);
    }

    public String integer(Number value) {
        if (value == null) {
            return "0";
        }
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(RU_LOCALE);
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        df.setGroupingUsed(true);
        return df.format(value.longValue());
    }

    private String format(BigDecimal value, int fractionDigits) {
        BigDecimal scaled = value.setScale(fractionDigits, RoundingMode.HALF_UP);
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(RU_LOCALE);
        DecimalFormat df = new DecimalFormat("#,##0." + "0".repeat(fractionDigits), symbols);
        df.setGroupingUsed(true);
        return df.format(scaled);
    }
}
