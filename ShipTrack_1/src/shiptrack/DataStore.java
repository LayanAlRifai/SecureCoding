package shiptrack;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class DataStore {

    public static List<Shipment> shipments = new ArrayList<>();
    public static List<User> users = new ArrayList<>();

    private static final String USER_DATA_FILE = "users.txt";
    private static final String SHIPMENT_DATA_FILE = "shipments.txt";

    // Load all data when system starts
    public static void loadTheData() {
        // Load configuration first
        ConfigManager.loadConfig();

        // Then load user and shipment data
        loadUserData();
        loadShipmentData();
    }

    private static void loadUserData() {
        users.clear();

        File file = new File(USER_DATA_FILE);

        // Check if users file exists
        if (!file.exists()) {
            // First time running the program - create admin account
            createFirstTimeAdmin();
            return;
        }

        // Load existing users from file
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            int lineCount = 0;

            while ((line = br.readLine()) != null) {
                lineCount++;
                String[] parts = line.split("\\|");

                // Check if we have at least the minimum required fields
                if (parts.length < 7) {
                    System.out.println("Skipping malformed user line: " + line);
                    continue;
                }

                String role = parts[0];
                String id = parts[1];
                String username = parts[2];
                String hash = parts[3];
                String salt = parts[4];
                String contact = parts[5];
                String idNumber = parts[6];

                // Default to unlocked for old format
                boolean isLocked = false;

                // If we have the new format (8 fields), read lock status
                if (parts.length >= 8) {
                    isLocked = Boolean.parseBoolean(parts[7]);
                }

                User user = null;

                switch (role) {
                    case "Admin":
                        user = new Admin(id, username, "temp", contact, idNumber);
                        break;
                    case "Dispatcher":
                        user = new Dispatcher(id, username, "temp", contact, idNumber);
                        break;
                    case "DeliveryPersonnel":
                        user = new DeliveryPersonnel(id, username, "temp", contact, idNumber);
                        break;
                    case "Customer":
                        user = new Customer(id, username, "temp", contact, idNumber);
                        break;
                }

                if (user != null) {
                    user.setSecurityData(hash, salt);
                    user.setLocked(isLocked);
                    users.add(user);
                }
            }

            MyLogger.writeToLog("Users loaded from file. Count: " + users.size());

            // If no users were loaded (empty file), create admin
            if (users.isEmpty()) {
                System.out.println("User file is empty. Creating default admin.");
                createFirstTimeAdmin();
            }

        } catch (FileNotFoundException e) {
            System.out.println("User file not found. Starting with default admin.");
            createFirstTimeAdmin();
        } catch (IOException e) {
            System.out.println("Error loading users: " + e.getMessage());
            MyLogger.writeToLog("Error loading users: " + e.getMessage());
            createFirstTimeAdmin();
        }
    }

    private static void createFirstTimeAdmin() {
        System.out.println("\n=========================================");
        System.out.println("       FIRST TIME SETUP");
        System.out.println("=========================================");
        System.out.println("No user database found.");
        System.out.println("Please create the administrator account.\n");

        Scanner scanner = new Scanner(System.in);

        // Get admin username
        System.out.print("Enter Admin Username: ");
        String username = scanner.nextLine().trim();

        // Validate username
        while (username == null || username.isEmpty()) {
            System.out.print("Username cannot be empty. Enter Admin Username: ");
            username = scanner.nextLine().trim();
        }

        // Check if username already exists (shouldn't happen in first-time setup, but just in case)
        if (getUserByUsername(username) != null) {
            System.out.println("Username already exists! Please choose another.");
            createFirstTimeAdmin(); // Restart the process
            return;
        }

        // Get admin password with strength validation
        System.out.print("Enter Admin Password: ");
        String password = scanner.nextLine();

        while (!Security.isPasswordStrong(password)) {
            System.out.println("\nPassword is not strong enough!");
            System.out.println("Password requirements: " + Security.getPolicyDescription());
            System.out.print("Enter Admin Password: ");
            password = scanner.nextLine();
        }

        // Confirm password
        System.out.print("Confirm Admin Password: ");
        String confirmPassword = scanner.nextLine();

        while (!password.equals(confirmPassword)) {
            System.out.println("Passwords do not match!");
            System.out.print("Confirm Admin Password: ");
            confirmPassword = scanner.nextLine();
        }

        // Get contact number
        System.out.print("Enter Contact Number: ");
        String contact = scanner.nextLine().trim();
        while (contact == null || contact.isEmpty()) {
            System.out.print("Contact number cannot be empty. Enter Contact Number: ");
            contact = scanner.nextLine().trim();
        }

        // Get ID number
        System.out.print("Enter ID Number: ");
        String idNumber = scanner.nextLine().trim();
        while (idNumber == null || idNumber.isEmpty()) {
            System.out.print("ID Number cannot be empty. Enter ID Number: ");
            idNumber = scanner.nextLine().trim();
        }

        // Create admin user
        Admin defaultAdmin = new Admin("ADMIN-001", username, password, contact, idNumber);
        defaultAdmin.setLocked(false);
        users.add(defaultAdmin);

        System.out.println("\n=========================================");
        System.out.println("✓ Admin account created successfully!");
        System.out.println("=========================================");
        System.out.println("Username: " + username);
        System.out.println("Role: Administrator");
        System.out.println("=========================================\n");

        MyLogger.writeToLog("First-time setup: Admin account created with username: " + username);

        // Save the new admin to file
        saveUsers();

    }

    public static void saveUsers() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USER_DATA_FILE))) {
            for (User user : users) {
                // Save role, id, username, passwordHash, salt, contact, idNumber, locked status
                writer.println(user.getRole() + "|" +
                        user.getUserId() + "|" +
                        user.getUsername() + "|" +
                        user.getPasswordHash() + "|" +
                        user.getSalt() + "|" +
                        user.getContactNumber() + "|" +
                        user.getIdNumber() + "|" +
                        user.isLocked());
            }
            MyLogger.writeToLog("Saved " + users.size() + " users to file.");
        } catch (IOException e) {
            System.out.println("Error saving users: " + e.getMessage());
            MyLogger.writeToLog("Error saving users: " + e.getMessage());
        }
    }

    private static void loadShipmentData() {
        shipments.clear();

        File file = new File(SHIPMENT_DATA_FILE);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");

                // Need all 10 fields for a complete shipment
                if (parts.length < 10) {
                    System.out.println("Skipping malformed shipment line: " + line);
                    continue;
                }

                try {
                    Shipment shipment = new Shipment(
                            parts[0],  // shipmentId
                            parts[1],  // customerId
                            parts[2],  // customerName
                            parts[3],  // pickupAddress
                            parts[4],  // deliveryAddress
                            Double.parseDouble(parts[5]),  // weight
                            parts[6],  // status
                            parts[7],  // assignedDriverId
                            parts[8],  // assignedDriverName
                            parts[9]   // createdAt
                    );

                    shipments.add(shipment);

                } catch (NumberFormatException e) {
                    System.out.println("Error parsing weight for shipment: " + parts[0]);
                    MyLogger.writeToLog("Error loading shipment: " + e.getMessage());
                }
            }
            MyLogger.writeToLog("Shipments loaded from file. Count: " + shipments.size());

        } catch (IOException e) {
            System.out.println("Error loading shipments: " + e.getMessage());
            MyLogger.writeToLog("Error loading shipments: " + e.getMessage());
        }
    }

    public static void saveShipments() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SHIPMENT_DATA_FILE))) {
            for (Shipment shipment : shipments) {
                writer.println(shipment.getShipmentId() + "|" +
                        shipment.getCustomerId() + "|" +
                        shipment.getCustomerName() + "|" +
                        shipment.getPickupAddress() + "|" +
                        shipment.getDeliveryAddress() + "|" +
                        shipment.getWeight() + "|" +
                        shipment.getStatus() + "|" +
                        shipment.getAssignedDriverId() + "|" +
                        shipment.getAssignedDriverName() + "|" +
                        shipment.getCreatedAt());
            }
            MyLogger.writeToLog("Saved " + shipments.size() + " shipments to file.");
        } catch (IOException e) {
            System.out.println("Error saving shipments: " + e.getMessage());
            MyLogger.writeToLog("Error saving shipments: " + e.getMessage());
        }
    }

    public static void addUser(User user) {
        // New users start unlocked
        user.setLocked(false);
        users.add(user);
        saveUsers();
    }

    public static boolean removeUser(String username) {
        User user = getUserByUsername(username);
        if (user != null && !(user instanceof Admin)) {
            users.remove(user);
            saveUsers();
            return true;
        }
        return false;
    }

    public static User getUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public static void addShipment(Shipment shipment) {
        shipments.add(shipment);
        saveShipments();
    }
}