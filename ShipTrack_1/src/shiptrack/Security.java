package shiptrack;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class Security {

    // Configurable password requirements (can be set by Admin)
    private static int minLength = 8;
    private static int minUppercase = 1;
    private static int minLowercase = 1;
    private static int minDigits = 1;
    private static int minSpecial = 1;
    private static int maxLength = 20;
    // Configurable max login attempts
    private static int maxLoginAttempts = 3;

    public static String hashPassword(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(salt));
            byte[] hashedPassword = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(hashedPassword);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error initializing SHA-256", e);
        }
    }

    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static boolean isPasswordStrong(String password) {
        int uppercaseCount = 0, lowercaseCount = 0, digitCount = 0, specialCount = 0;

        if (password.length() > maxLength) {
            System.out.println("Password is too long! Maximum length is " + maxLength + " characters.");
            return false;
        }
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                uppercaseCount++;
            } else if (Character.isLowerCase(c)) {
                lowercaseCount++;
            } else if (Character.isDigit(c)) {
                digitCount++;
            } else if (!Character.isLetterOrDigit(c)) {
                specialCount++;
            }
        }
        return password.length() >= minLength &&
                uppercaseCount >= minUppercase &&
                lowercaseCount >= minLowercase &&
                digitCount >= minDigits &&
                specialCount >= minSpecial;
    }




    public static void setPasswordPolicy(int minLen, int minUpper, int minLower, int minDigit, int minSpec) {
        minLength = minLen;
        minUppercase = minUpper;
        minLowercase = minLower;
        minDigits = minDigit;
        minSpecial = minSpec;

        // Save to configuration file
        ConfigManager.updatePasswordPolicy(minLen, minUpper, minLower, minDigit, minSpec);

        MyLogger.writeToLog("Password policy updated: Length=" + minLen + ", Upper=" + minUpper +
                ", Lower=" + minLower + ", Digit=" + minDigit + ", Special=" + minSpec);
    }


    public static void setMaxLoginAttempts(int attempts) {
        maxLoginAttempts = attempts;

        // Save to configuration file
        ConfigManager.updateMaxLoginAttempts(attempts);

        MyLogger.writeToLog("Max login attempts updated to: " + attempts);
    }


    public static int getMaxLoginAttempts() {
        return maxLoginAttempts;
    }



    public static String getPolicyDescription() {
        return String.format("Password must be at least %d characters long, contain at least %d uppercase letter(s), " +
                        "%d lowercase letter(s), %d digit(s), and %d special character(s).",
                minLength, minUppercase, minLowercase, minDigits, minSpecial);
    }
}