package shiptrack;


import java.util.Scanner;

public class Admin extends User {

    public Admin(String id, String username, String password, String contactNumber, String idNumber) {
        super(id, username, password, "Admin", contactNumber, idNumber);
    }

    // Register new Dispatcher
    protected static void handleRegisterDispatcher(Scanner scanner) {
        System.out.println("\n=== Dispatcher Registration ===");

        try {
            System.out.print("Enter Dispatcher Name: ");
            String username = scanner.nextLine();

            if (username == null || username.trim().isEmpty()) {
                System.out.println("Name cannot be empty!");
                return;
            }

            if (DataStore.getUserByUsername(username) != null) {
                System.out.println("Username '" + username + "' is already taken!");
                return;
            }

            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            if (password == null || password.trim().isEmpty()) {
                System.out.println("Password cannot be empty!");
                return;
            }

            if (!Security.isPasswordStrong(password)) {
                System.out.println("Weak Password! " + Security.getPolicyDescription());
                return;
            }

            System.out.print("Enter ID Number: ");
            String idNumber = scanner.nextLine();

            if (idNumber == null || idNumber.trim().isEmpty()) {
                System.out.println("ID Number cannot be empty!");
                return;
            }

            System.out.print("Enter Contact Number: ");
            String contactNum = scanner.nextLine();

            if (contactNum == null || contactNum.trim().isEmpty()) {
                System.out.println("Contact number cannot be empty!");
                return;
            }

            String dispatcherId = "DISP-" + System.currentTimeMillis();
            Dispatcher newDispatcher = new Dispatcher(dispatcherId, username, password, contactNum, idNumber);
            DataStore.addUser(newDispatcher);

            System.out.println("Dispatcher Registered Successfully!");
            System.out.println("Dispatcher ID: " + dispatcherId);
            MyLogger.writeToLog("Admin registered new dispatcher: " + username);

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            MyLogger.writeToLog("Dispatcher registration failed: " + e.getMessage());
        }
    }

    // Remove Dispatcher or Delivery Personnel
    protected static void handleRemoveUser(Scanner scanner) {
        System.out.print("Enter username to remove: ");
        String username = scanner.nextLine();
        User target = DataStore.getUserByUsername(username);

        if (target instanceof Dispatcher || target instanceof DeliveryPersonnel) {
            DataStore.removeUser(username);
            MyLogger.writeToLog("Admin removed user: " + username);
            System.out.println("User '" + username + "' has been removed.");
        } else if (target == null) {
            System.out.println("User not found.");
        } else {
            System.out.println("Cannot remove Admin or Customer accounts through this option.");
        }
    }

    // Lock user account
    protected static void lockUserAccount(Scanner scanner) {
        System.out.print("Enter username to lock: ");
        String username = scanner.nextLine();
        User target = DataStore.getUserByUsername(username);

        if (target != null) {
            if (!target.isLocked()) {
                target.setLocked(true);
                target.setLoginAttempts(Security.getMaxLoginAttempts());
                DataStore.saveUsers();
                System.out.println("Account for user '" + username + "' has been locked.");
                MyLogger.writeToLog("Admin locked account for user: " + username);
            } else {
                System.out.println("Account is already locked.");
            }
        } else {
            System.out.println("User not found.");
        }
    }

    // Unlock user account
    protected static void unlockUserAccount(Scanner scanner) {
        System.out.print("Enter username to unlock: ");
        String username = scanner.nextLine();
        User target = DataStore.getUserByUsername(username);

        if (target != null) {
            if (target.isLocked()) {
                target.unlock();
                DataStore.saveUsers();
                System.out.println("Account for user '" + username + "' has been unlocked.");
                MyLogger.writeToLog("Admin unlocked account for user: " + username);
            } else {
                System.out.println("User '" + username + "' is already unlocked.");
            }
        } else {
            System.out.println("User not found.");
        }
    }

    // Configure password policy
    protected static void configurePasswordPolicy(Scanner scanner) {
        System.out.println("\n=== Password Policy Configuration ===");
        System.out.println("Current policy: " + Security.getPolicyDescription());
        System.out.println("\nEnter new requirements:");

        try {
            System.out.print("Minimum length (current: 8): ");
            int minLen = Integer.parseInt(scanner.nextLine());

            System.out.print("Minimum uppercase letters (current: 1): ");
            int minUpper = Integer.parseInt(scanner.nextLine());

            System.out.print("Minimum lowercase letters (current: 1): ");
            int minLower = Integer.parseInt(scanner.nextLine());

            System.out.print("Minimum digits (current: 1): ");
            int minDigit = Integer.parseInt(scanner.nextLine());

            System.out.print("Minimum special characters (current: 1): ");
            int minSpec = Integer.parseInt(scanner.nextLine());

            Security.setPasswordPolicy(minLen, minUpper, minLower, minDigit, minSpec);
            System.out.println("Password policy updated successfully!");

        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter numbers only.");
        }
    }

    // Configure max login attempts
    protected static void configureMaxLoginAttempts(Scanner scanner) {
        System.out.println("\n=== Max Login Attempts Configuration ===");
        System.out.println("Current max attempts: " + Security.getMaxLoginAttempts());

        try {
            System.out.print("Enter new max login attempts: ");
            int attempts = Integer.parseInt(scanner.nextLine());

            if (attempts > 0) {
                Security.setMaxLoginAttempts(attempts);
                System.out.println("Max login attempts updated to: " + attempts);
            } else {
                System.out.println("Max attempts must be greater than 0.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a number.");
        }
    }
}