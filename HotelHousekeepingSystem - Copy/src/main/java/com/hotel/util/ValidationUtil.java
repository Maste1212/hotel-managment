package com.hotel.util;

import java.util.regex.Pattern;

public class ValidationUtil {

    // Regex constants
    private static final Pattern NAME_PATTERN = Pattern.compile("^[a-zA-Z\\s]{2,50}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{7,15}$"); // Basic digits only, 7-15 length
    private static final Pattern ETHIOPIA_PHONE = Pattern.compile("^9\\d{8}$"); // Starts with 9, 9 digits
    private static final Pattern ALPHANUMERIC_MIN4 = Pattern.compile("^[a-zA-Z0-9]{4,20}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{6,20}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    /**
     * Validates a full name (letters and spaces only, 2-50 chars).
     */
    public static boolean isValidName(String name) {
        return name != null && NAME_PATTERN.matcher(name.trim()).matches();
    }

    /**
     * Validates an ID number (alphanumeric, 4-20 chars).
     */
    public static boolean isValidId(String id) {
        return id != null && ALPHANUMERIC_MIN4.matcher(id.trim()).matches();
    }

    /**
     * Validates a phone number based on country code.
     */
    public static boolean isValidPhone(String countryCode, String phone) {
        if (phone == null) return false;
        String trimmed = phone.trim();
        
        if ("+251".equals(countryCode)) {
            return ETHIOPIA_PHONE.matcher(trimmed).matches();
        }
        
        return PHONE_PATTERN.matcher(trimmed).matches();
    }

    /**
     * Validates a password (6-20 chars, upper, lower, digit, symbol).
     */
    public static boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    /**
     * Validates an Email address.
     */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates a salary (must be a positive number).
     */
    public static boolean isValidSalary(String salary) {
        try {
            double s = Double.parseDouble(salary);
            return s >= 0;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Checks if a string is null or effectively empty.
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
