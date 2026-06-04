package shiptrack;

import java.util.Scanner;

public class Dispatcher extends User {

    public Dispatcher(String id, String username, String password, String contactNumber, String idNumber) {
        super(id, username, password, "Dispatcher", contactNumber, idNumber);
    }

    // Assign delivery to driver
    protected static void assignDelivery(Scanner scanner) {
        System.out.println("\n=== Assign Delivery to Driver ===");

        // Show pending shipments
        System.out.println("\n--- Pending Shipments ---");
        boolean hasPending = false;
        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getStatus().equals("pending")) {
                System.out.println(shipment.getDetails());
                hasPending = true;
            }
        }

        if (!hasPending) {
            System.out.println("No pending shipments available.");
            return;
        }

        // Show available drivers
        System.out.println("\n--- Available Delivery Personnel ---");
        boolean hasDrivers = false;
        for (User user : DataStore.users) {
            if (user instanceof DeliveryPersonnel) {
                System.out.println("Username: " + user.getUsername() + " | ID: " + user.getIdNumber() + " | Contact: " + user.getContactNumber());
                hasDrivers = true;
            }
        }

        if (!hasDrivers) {
            System.out.println("No delivery personnel available.");
            return;
        }

        System.out.print("\nEnter Shipment ID to assign: ");
        String shipmentId = scanner.nextLine();

        Shipment selectedShipment = null;
        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getShipmentId().equals(shipmentId) && shipment.getStatus().equals("pending")) {
                selectedShipment = shipment;
                break;
            }
        }

        if (selectedShipment == null) {
            System.out.println("Shipment not found or already assigned.");
            return;
        }

        System.out.print("Enter Driver Username to assign: ");
        String driverUsername = scanner.nextLine();

        User driver = DataStore.getUserByUsername(driverUsername);

        if (driver instanceof DeliveryPersonnel) {
            selectedShipment.assignDriver(driver.getUserId(), driver.getUsername());
            DataStore.saveShipments();
            System.out.println("Shipment assigned successfully to " + driver.getUsername());
        } else {
            System.out.println("Invalid driver username.");
        }
    }

    // Update delivery status
    protected static void updateDeliveryStatus(Scanner scanner) {
        System.out.println("\n=== Update Delivery Status ===");

        // Show assigned shipments
        System.out.println("\n--- Assigned Shipments ---");
        boolean hasAssigned = false;
        for (Shipment shipment : DataStore.shipments) {
            if (!shipment.getStatus().equals("delivered") && !shipment.getStatus().equals("pending")) {
                System.out.println(shipment.getDetails());
                hasAssigned = true;
            }
        }

        if (!hasAssigned) {
            System.out.println("No assigned shipments found.");
            return;
        }

        System.out.print("\nEnter Shipment ID: ");
        String shipmentId = scanner.nextLine();

        Shipment shipment = null;
        for (Shipment s : DataStore.shipments) {
            if (s.getShipmentId().equals(shipmentId)) {
                shipment = s;
                break;
            }
        }

        if (shipment == null) {
            System.out.println("Shipment not found.");
            return;
        }

        System.out.println("Current Status: " + shipment.getStatus());
        System.out.println("Select new status:");
        System.out.println("1. pending");
        System.out.println("2. in transit");
        System.out.println("3. delivered");
        System.out.print("Choice: ");

        String choice = scanner.nextLine();
        String newStatus = "";

        switch (choice) {
            case "1": newStatus = "pending"; break;
            case "2": newStatus = "in transit"; break;
            case "3": newStatus = "delivered"; break;
            default: System.out.println("Invalid choice."); return;
        }

        shipment.setStatus(newStatus);
        DataStore.saveShipments();
        System.out.println("Status updated to: " + newStatus);
        MyLogger.writeToLog("Dispatcher updated shipment " + shipmentId + " status to: " + newStatus);
    }

    // View and update personal information
    protected static void viewUpdateProfile(Scanner scanner, Dispatcher dispatcher) {
        System.out.println("\n=== My Profile ===");
        System.out.println(dispatcher.getProfileInfo());

        System.out.print("\nType 'edit' to update information or press Enter to go back: ");
        String choice = scanner.nextLine();

        if (choice.equalsIgnoreCase("edit")) {
            boolean changesMade = false;

            // Edit Username
            System.out.print("New Username (current: " + dispatcher.getUsername() + ", press Enter to skip): ");
            String newUsername = scanner.nextLine();
            if (!newUsername.trim().isEmpty()) {
                User existingUser = DataStore.getUserByUsername(newUsername);
                if (existingUser != null && !existingUser.getUserId().equals(dispatcher.getUserId())) {
                    System.out.println("Username '" + newUsername + "' is already taken!");
                } else {
                    dispatcher.setUsername(newUsername);
                    changesMade = true;
                }
            }

            // Edit Contact Number
            System.out.print("New Contact Number (current: " + dispatcher.getContactNumber() + ", press Enter to skip): ");
            String newContact = scanner.nextLine();
            if (!newContact.trim().isEmpty()) {
                dispatcher.setContactNumber(newContact);
                changesMade = true;
            }

            // Edit ID Number
            System.out.print("New ID Number (current: " + dispatcher.getIdNumber() + ", press Enter to skip): ");
            String newIdNumber = scanner.nextLine();
            if (!newIdNumber.trim().isEmpty()) {
                dispatcher.setIdNumber(newIdNumber);
                changesMade = true;
            }

            // Change Password
            System.out.print("\nDo you want to change your password? (yes/no): ");
            String changePwd = scanner.nextLine();
            if (changePwd.equalsIgnoreCase("yes")) {
                System.out.print("Current Password: ");
                String currentPwd = scanner.nextLine();
                System.out.print("New Password: ");
                String newPwd = scanner.nextLine();
                System.out.print("Confirm New Password: ");
                String confirmPwd = scanner.nextLine();

                if (!newPwd.equals(confirmPwd)) {
                    System.out.println("Passwords do not match!");
                } else if (dispatcher.changePassword(currentPwd, newPwd)) {
                    System.out.println("Password changed successfully!");
                    changesMade = true;
                }
            }

            if (changesMade) {
                DataStore.saveUsers();
                System.out.println("\nProfile updated successfully!");
                MyLogger.writeToLog("Dispatcher " + dispatcher.getUsername() + " updated profile.");
            } else {
                System.out.println("\nNo changes were made.");
            }
        }
    }
}