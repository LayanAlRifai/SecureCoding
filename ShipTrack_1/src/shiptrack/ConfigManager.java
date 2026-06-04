package shiptrack;

import java.io.*;


public class ConfigManager {
    private static final String CONFIG_FILE = "config.txt";

    // Default values
    private static int minLength = 8;
    private static int minUppercase = 1;
    private static int minLowercase = 1;
    private static int minDigits = 1;
    private static int minSpecial = 1;
    private static int maxLoginAttempts = 3;

    // Load configuration when system starts
    public static void loadConfig() {
        File file = new File(CONFIG_FILE);

        if (!file.exists()) {
            // Create default configuration
            saveConfig();
            MyLogger.writeToLog("Created default configuration file.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    String key = parts[0].trim();
                    String value = parts[1].trim();

                    switch (key) {
                        case "password.minLength":
                            minLength = Integer.parseInt(value);
                            break;
                        case "password.minUppercase":
                            minUppercase = Integer.parseInt(value);
                            break;
                        case "password.minLowercase":
                            minLowercase = Integer.parseInt(value);
                            break;
                        case "password.minDigits":
                            minDigits = Integer.parseInt(value);
                            break;
                        case "password.minSpecial":
                            minSpecial = Integer.parseInt(value);
                            break;
                        case "security.maxLoginAttempts":
                            maxLoginAttempts = Integer.parseInt(value);
                            break;
                    }
                }
            }

            // Apply loaded configuration to Security class
            Security.setPasswordPolicy(minLength, minUppercase, minLowercase, minDigits, minSpecial);
            Security.setMaxLoginAttempts(maxLoginAttempts);

            MyLogger.writeToLog("Configuration loaded from file.");

        } catch (IOException e) {
            System.out.println("Error loading configuration: " + e.getMessage());
            MyLogger.writeToLog("Error loading configuration: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error parsing configuration: " + e.getMessage());
            MyLogger.writeToLog("Error parsing configuration: " + e.getMessage());
        }
    }

    public static void saveConfig() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CONFIG_FILE))) {
            writer.println("# ShipTrack Configuration File");
            writer.println("# Generated on: " + java.time.LocalDateTime.now());
            writer.println("password.minLength=" + minLength);
            writer.println("password.minUppercase=" + minUppercase);
            writer.println("password.minLowercase=" + minLowercase);
            writer.println("password.minDigits=" + minDigits);
            writer.println("password.minSpecial=" + minSpecial);
            writer.println("security.maxLoginAttempts=" + maxLoginAttempts);

            MyLogger.writeToLog("Configuration saved to file.");
        } catch (IOException e) {
            System.out.println("Error saving configuration: " + e.getMessage());
            MyLogger.writeToLog("Error saving configuration: " + e.getMessage());
        }
    }

    public static void updatePasswordPolicy(int minLen, int minUpper, int minLower, int minDigit, int minSpec) {
        minLength = minLen;
        minUppercase = minUpper;
        minLowercase = minLower;
        minDigits = minDigit;
        minSpecial = minSpec;
        saveConfig();
    }

    public static void updateMaxLoginAttempts(int attempts) {
        maxLoginAttempts = attempts;
        saveConfig();
    }

    // Getters for display
    public static int getMinLength() { return minLength; }
    public static int getMinUppercase() { return minUppercase; }
    public static int getMinLowercase() { return minLowercase; }
    public static int getMinDigits() { return minDigits; }
    public static int getMinSpecial() { return minSpecial; }
    public static int getMaxLoginAttempts() { return maxLoginAttempts; }
}