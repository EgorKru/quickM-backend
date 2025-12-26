package com.messenger.util;

import java.util.regex.Pattern;

public class EmailValidator {
    private static final String EMAIL_PATTERN = 
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
    
    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

    public static boolean isValid(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String normalizedEmail = email.toLowerCase().trim();
        return pattern.matcher(normalizedEmail).matches();
    }

    public static String normalize(String email) {
        if (email == null) {
            return null;
        }
        return email.toLowerCase().trim();
    }
}

