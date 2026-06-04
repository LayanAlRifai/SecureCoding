package shiptrack;



import java.util.Scanner;

public class Interface {

    public static void startprogram() {
        DataStore.loadTheData();

        System.out.println("=================================");
        System.out.println("   Welcome to ShipTrack System");
        System.out.println("=================================");
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- Homepage ---");
            System.out.println("1. Login");
            System.out.println("2. Register (New Customer)");
            System.out.println("3. Exit");
            System.out.print("Choice: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    loginByRole(scanner);
                    break;
                case "2":
                    registerCustomer(scanner);
                    break;
                case "3":
                    System.out.println("Thank you for using ShipTrack!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Please enter 1-3.");
            }
        }
    }

    private static void loginByRole(Scanner scanner) {
        try {
            System.out.print("Username: ");
            String username = scanner.nextLine();

            System.out.print("Password: ");
            String password = scanner.nextLine();

            User user = DataStore.getUserByUsername(username);

            if (user != null && user.login(username, password)) {
                System.out.println("Login Successful! Role: " + user.getRole());
                MyLogger.writeToLog("Login successful: " + username);

                if (user instanceof Admin) {
                    printAdminMenu(scanner);
                } else if (user instanceof Dispatcher) {
                    printDispatcherMenu(scanner, (Dispatcher) user);
                } else if (user instanceof DeliveryPersonnel) {
                    printDeliveryPersonnelMenu(scanner, (DeliveryPersonnel) user);
                } else if (user instanceof Customer) {
                    printCustomerMenu(scanner, (Customer) user);
                }
            } else if (user == null) {
                System.out.println("Login Failed.");
                MyLogger.writeToLog("Login failed - User not found: " + username);
            } else {
                System.out.println("Login Failed.");
                MyLogger.writeToLog("Login failed for user: " + username);
            }
        } catch (Exception e) {
            System.out.println("Login error: " + e.getMessage());
            MyLogger.writeToLog("Login exception: " + e.getMessage());
        }
    }

    public static void registerCustomer(Scanner scanner) {
        System.out.println("\n=== Customer Registration ===");

        try {
            System.out.print("Enter Username: ");
            String rawUsername = scanner.nextLine();

            // SANITIZE USERNAME
            String username = InputSanitizer.sanitizeUsername(rawUsername);
            if (username == null || username.isEmpty()) {
                System.out.println("Error: Username contains no valid characters!");
                return;
            }

            if (username.length() < 3) {
                System.out.println("Error: Username must be at least 3 characters!");
                return;
            }

            System.out.println("Sanitized username: " + username);  // Show user what was changed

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
            String rawIdNumber = scanner.nextLine();

            // SANITIZE ID NUMBER
            String idNumber = InputSanitizer.sanitizeIdNumber(rawIdNumber);
            if (idNumber == null || idNumber.isEmpty()) {
                System.out.println("Error: ID Number contains no valid characters!");
                return;
            }
            System.out.println("Sanitized id Number: " + idNumber);

            System.out.print("Enter Contact Number (10 digits): ");
            String rawContact = scanner.nextLine();

            // SANITIZE CONTACT NUMBER
            String contactNum = InputSanitizer.sanitizeContactNumber(rawContact);
            if (contactNum.length() != 10) {
                System.out.println("Error: Contact number must be exactly 10 digits!");
                return;
            }

            System.out.println("Sanitized contact Number: " + contactNum);

            String customerId = "CUST-" + System.currentTimeMillis();
            Customer newCustomer = new Customer(customerId, username, password, contactNum, idNumber);
            DataStore.addUser(newCustomer);

            System.out.println("\n✓ Registration Successful!");
            System.out.println("Your Customer ID: " + customerId);
            MyLogger.writeToLog("New customer registered: " + username);

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            MyLogger.writeToLog("Registration failed: " + e.getMessage());
        }
    }

    // Admin Menu
    private static void printAdminMenu(Scanner scanner) {
        while (true) {
            System.out.println("\n=== Admin Menu ===");
            System.out.println("1. Register New Dispatcher");
            System.out.println("2. Register New Delivery Personnel");
            System.out.println("3. Remove Dispatcher/Delivery Personnel");
            System.out.println("4. Lock User Account");
            System.out.println("5. Unlock User Account");
            System.out.println("6. Configure Password Policy");
            System.out.println("7. Configure Max Login Attempts");
            System.out.println("8. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    Admin.handleRegisterDispatcher(scanner);
                    break;
                case "2":
                    DeliveryPersonnel.handleRegisterDeliveryPersonnel(scanner);
                    break;
                case "3":
                    Admin.handleRemoveUser(scanner);
                    break;
                case "4":
                    Admin.lockUserAccount(scanner);
                    break;
                case "5":
                    Admin.unlockUserAccount(scanner);
                    break;
                case "6":
                    Admin.configurePasswordPolicy(scanner);
                    break;
                case "7":
                    Admin.configureMaxLoginAttempts(scanner);
                    break;
                case "8":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1-8.");
            }
        }
    }

    // Dispatcher Menu
    private static void printDispatcherMenu(Scanner scanner, Dispatcher dispatcher) {
        while (true) {
            System.out.println("\n=== Dispatcher Menu ===");
            System.out.println("1. Assign Delivery to Driver");
            System.out.println("2. Update Delivery Status");
            System.out.println("3. View/Update My Profile");
            System.out.println("4. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {

                case "1":
                    Dispatcher.assignDelivery(scanner);
                    break;
                case "2":
                    Dispatcher.updateDeliveryStatus(scanner);
                    break;
                case "3":
                    Dispatcher.viewUpdateProfile(scanner, dispatcher);
                    break;
                case "4":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1-42.");
            }
        }
    }

    // Delivery Personnel Menu
    private static void printDeliveryPersonnelMenu(Scanner scanner, DeliveryPersonnel driver) {
        while (true) {
            System.out.println("\n=== Delivery Personnel Menu ===");
            System.out.println("1. View My Assigned Deliveries");
            System.out.println("2. Update Delivery Status");
            System.out.println("3. View/Update My Profile");
            System.out.println("4. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    DeliveryPersonnel.viewAssignedDeliveries(driver);
                    break;
                case "2":
                    DeliveryPersonnel.updateDeliveryStatus(scanner, driver);
                    break;
                case "3":
                    DeliveryPersonnel.viewUpdateProfile(scanner, driver);
                    break;
                case "4":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1-4.");
            }
        }
    }

    // Customer Menu
    private static void printCustomerMenu(Scanner scanner, Customer customer) {
        while (true) {
            System.out.println("\n=== Customer Menu ===");
            System.out.println("1. Create Shipment Request");
            System.out.println("2. Track My Package");
            System.out.println("3. View/Update My Profile");
            System.out.println("4. Logout");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    Customer.createShipmentRequest(scanner, customer);
                    break;
                case "2":
                    Customer.trackPackage(scanner, customer);
                    break;
                case "3":
                    Customer.viewUpdateProfile(scanner, customer);
                    break;
                case "4":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice. Please enter 1-4.");
            }
        }
    }
}