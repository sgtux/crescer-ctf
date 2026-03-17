package br.com.ctfpost.utils;

import java.security.SecureRandom;

public class AppStringUtil {
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom random = new SecureRandom();
    
    public static String generateRandomChars(int length) {
        if (length <= 0) return "";
        
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            int indice = random.nextInt(CHARS.length());
            sb.append(CHARS.charAt(indice));
        }
        return sb.toString();
    }
}