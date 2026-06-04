package shiptrack;

import java.util.Scanner;

public class InputSanitizer {

    // Maximum lengths
    private static final int MAX_USERNAME = 20;
    private static final int MAX_ADDRESS = 200;
    private static final int MAX_CONTACT = 10;
    private static final int MAX_ID_NUMBER = 50;

    // Sanitize username (alphanumeric + underscore only)
    public static String sanitizeUsername(String input) {
        if (input == null) return null;

        // Remove any characters that aren't letters, numbers, or underscore
        String sanitized = input.replaceAll("[^a-zA-Z0-9_]", "");

        // Trim to max length
        if (sanitized.length() > MAX_USERNAME) {
            sanitized = sanitized.substring(0, MAX_USERNAME);
        }

        return sanitized;
    }

    // Sanitize address (allow letters, numbers, spaces, commas, periods, hyphens)
    public static String sanitizeAddress(String input) {
        if (input == null) return null;

        // Remove pipe characters (breaks file format) and other dangerous chars
        String sanitized = input.replaceAll("[|;<>$&%#]", "");

        // Remove extra whitespace
        sanitized = sanitized.trim().replaceAll("\\s+", " ");

        // Trim to max length
        if (sanitized.length() > MAX_ADDRESS) {
            sanitized = sanitized.substring(0, MAX_ADDRESS);
        }

        return sanitized;
    }

    // Sanitize contact number (digits only)
    public static String sanitizeContactNumber(String input) {
        if (input == null) return null;

        // Keep only digits
        String sanitized = input.replaceAll("[^0-9]", "");

        // Trim to max length
        if (sanitized.length() > MAX_CONTACT) {
            sanitized = sanitized.substring(0, MAX_CONTACT);
        }

        return sanitized;
    }

    // Sanitize ID number (alphanumeric only)
    public static String sanitizeIdNumber(String input) {
        if (input == null) return null;

        // Keep only letters and numbers
        String sanitized = input.replaceAll("[^a-zA-Z0-9]", "");

        // Convert to uppercase for consistency
        sanitized = sanitized.toUpperCase();

        // Trim to max length
        if (sanitized.length() > MAX_ID_NUMBER) {
            sanitized = sanitized.substring(0, MAX_ID_NUMBER);
        }

        return sanitized;
    }

    // Check if string contains dangerous characters
    public static boolean containsDangerousChars(String input) {
        if (input == null) return false;
        return input.contains("|") || input.contains("\n") || input.contains("\r");
    }

    // Validate and sanitize input with warning
    public static String validateAndSanitize(Scanner scanner, String fieldName,
                                             String input, String type) {
        String sanitized = null;

        switch (type) {
            case "username":
                if (containsDangerousChars(input)) {
                    System.out.println("Warning: Username contains invalid characters. Removing them.");
                }
                sanitized = sanitizeUsername(input);
                if (sanitized.isEmpty()) {
                    System.out.println("Error: Username contains no valid characters!");
                    return null;
                }
                break;

            case "address":
                if (containsDangerousChars(input)) {
                    System.out.println("Warning: Address contains invalid characters (|). Removing them.");
                }
                sanitized = sanitizeAddress(input);
                if (sanitized.isEmpty()) {
                    System.out.println("Error: Address contains no valid characters!");
                    return null;
                }
                break;

            case "contact":
                sanitized = sanitizeContactNumber(input);
                if (sanitized.length() != 8) {
                    System.out.println("Error: Contact number must be exactly 8 digits!");
                    return null;
                }
                break;
        }

        return sanitized;
    }
}