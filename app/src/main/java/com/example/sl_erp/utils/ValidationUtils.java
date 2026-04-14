package com.example.sl_erp.utils;

public class ValidationUtils {

    /**
     * Check if a string is null or empty after trimming.
     */
    public static boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * Validate marks are in 0-100 range.
     */
    public static boolean isValidMarks(String marksStr) {
        if (isEmpty(marksStr)) return false;
        try {
            int marks = Integer.parseInt(marksStr.trim());
            return marks >= 0 && marks <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Validate attendance is in 0-100 range.
     */
    public static boolean isValidAttendance(String attendanceStr) {
        return isValidMarks(attendanceStr); // Same range
    }

    /**
     * Parse integer safely, returns -1 on error.
     */
    public static int parseIntSafe(String value) {
        if (isEmpty(value)) return -1;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Validate a phone/contact number (basic: at least 10 digits).
     */
    public static boolean isValidContact(String contact) {
        if (isEmpty(contact)) return false;
        String digits = contact.replaceAll("[^0-9]", "");
        return digits.length() >= 10;
    }

    /**
     * Validate age (reasonable range 5-30 for students).
     */
    public static boolean isValidAge(String ageStr) {
        int age = parseIntSafe(ageStr);
        return age >= 5 && age <= 30;
    }

    /**
     * Get grade based on average marks.
     */
    public static String getGrade(double average) {
        if (average >= 90) return "A+";
        if (average >= 80) return "A";
        if (average >= 70) return "B";
        if (average >= 60) return "C";
        if (average >= 50) return "D";
        return "F";
    }
}
