package com.hotel.util;

public class ValidationUtil {

    public static boolean emailValid(
            String email
    ) {

        return email.contains("@")
                &&
                email.contains(".");
    }

    public static boolean campGol(
            String text
    ) {

        return text == null
                ||
                text.trim().isEmpty();
    }

    public static boolean pretValid(
            double pret
    ) {

        return pret >= 0;
    }
}