package com.pms.util;

public class Validator {
    private Validator() { }
    public static boolean isEmail(String value) {
        return value != null && value.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }
    public static double positivePrice(String value) {
        double result;
        try {
            result = Double.parseDouble(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("أدخل سعرًا رقميًا صالحًا.");
        }
        if (!Double.isFinite(result) || result <= 0) {
            throw new IllegalArgumentException("يجب أن يكون السعر رقمًا أكبر من صفر.");
        }
        return result;
    }
    public static int positiveQuantity(String value) {
        int result;
        try {
            result = Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("أدخل كمية صحيحة كرقم موجب.");
        }
        if (result <= 0) {
            throw new IllegalArgumentException("يجب أن تكون الكمية رقمًا أكبر من صفر.");
        }
        return result;
    }
}
