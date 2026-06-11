package com.ipmf.barc_demo.utils;

import androidx.annotation.NonNull;

import java.security.SecureRandom;

public class RandomStringGenerator {

    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String NUMBERS = "0123456789";
    private static final String SPECIAL_CHARACTERS = "!@#%^&*+-_?";

    @NonNull
    public static String generateRandomString(int length) {
        String combinedChars = CHARACTERS + NUMBERS + SPECIAL_CHARACTERS;
        SecureRandom random = new SecureRandom();

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(combinedChars.length());
            sb.append(combinedChars.charAt(randomIndex));
        }
        return sb.toString();
    }

}
