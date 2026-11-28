package com.transactionfx;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionValidator {
    public static String checkString(String fieldName, String value, int maxLength) {
        if (value == null || value.isEmpty()) {
            return fieldName + " cannot be empty.";
        }
        if (value.contains("\t")) {
            return fieldName + " cannot contain tabs.";
        }
        if (value.length() > maxLength) {
            return fieldName + " must be " + maxLength + " characters or less.";
        }
        return null;
    }

    public static String checkDigits(String fieldName, String value) {
        if (!value.matches("\\d+")) {
            return fieldName + " must contain digits only.";
        }
        return null;
    }

    public static String checkWholeNumber(String fieldName, String text) {
        try {
            Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return fieldName + " must be a whole number.";
        }
        return null;
    }

    public static String checkNumber(String fieldName, String text, BigDecimal max) {
        BigDecimal value;
        try {
            value = new BigDecimal(text);
        } catch (NumberFormatException e) {
            return fieldName + " must be a number.";
        }
        if (value.compareTo(max) > 0) {   
            return fieldName + " cannot be more than " + max + ".";
        }
        return null;
    }

    public static String checkDate(String fieldName, LocalDate date) {
        if (date == null) {
            return fieldName + " cannot be empty.";
        }
        return null;
    }
}