package shiptrack;

import java.util.Scanner;

public class DeliveryPersonnel extends User {

    public DeliveryPersonnel(String id, String username, String password, String contactNumber, String idNumber) {
        super(id, username, password, "DeliveryPersonnel", contactNumber, idNumber);
    }

    // Register new delivery personnel (by Dispatcher)
    protected static void handleRegisterDeliveryPersonnel(Scanner scanner) {
        System.out.println("\n=== Delivery Personnel Registration ===");

        try {
            System.out.print("Enter Personnel Name: ");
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

            String personnelId = "DP-" + System.currentTimeMillis();
            DeliveryPersonnel newPersonnel = new DeliveryPersonnel(personnelId, username, password, contactNum, idNumber);
            DataStore.addUser(newPersonnel);

            System.out.println("Delivery Personnel Registered Successfully!");
            System.out.println("Personnel ID: " + personnelId);
            MyLogger.writeToLog("Dispatcher registered new delivery personnel: " + username);

        } catch (Exception e) {
            System.out.println("Registration failed: " + e.getMessage());
            MyLogger.writeToLog("Delivery personnel registration failed: " + e.getMessage());
        }
    }

    // View assigned deliveries
    protected static void viewAssignedDeliveries(DeliveryPersonnel driver) {
        System.out.println("\n=== My Assigned Deliveries ===");
        boolean hasAssignments = false;

        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getAssignedDriverId().equals(driver.getUserId()) && !shipment.getStatus().equals("delivered")) {
                System.out.println(shipment.getDetails());
                hasAssignments = true;
            }
        }

        if (!hasAssignments) {
            System.out.println("No assigned deliveries found.");
        }
    }

    // Update delivery status (picked up, in transit, delivered)
    protected static void updateDeliveryStatus(Scanner scanner, DeliveryPersonnel driver) {
        System.out.println("\n=== Update Delivery Status ===");

        // Show only driver's assigned shipments
        boolean hasAssignments = false;
        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getAssignedDriverId().equals(driver.getUserId()) && !shipment.getStatus().equals("delivered")) {
                System.out.println(shipment.getDetails());
                hasAssignments = true;
            }
        }

        if (!hasAssignments) {
            System.out.println("No active deliveries to update.");
            return;
        }

        System.out.print("\nEnter Shipment ID: ");
        String shipmentId = scanner.nextLine();

        Shipment targetShipment = null;
        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getShipmentId().equals(shipmentId) && shipment.getAssignedDriverId().equals(driver.getUserId())) {
                targetShipment = shipment;
                break;
            }
        }

        if (targetShipment == null) {
            System.out.println("Shipment not found or not assigned to you.");
            return;
        }

        System.out.println("Current Status: " + targetShipment.getStatus());
        System.out.println("Select new status:");
        System.out.println("1. picked up");
        System.out.println("2. in transit");
        System.out.println("3. delivered");
        System.out.print("Choice: ");

        String choice = scanner.nextLine();
        String newStatus = "";

        switch (choice) {
            case "1": newStatus = "picked up"; break;
            case "2": newStatus = "in transit"; break;
            case "3": newStatus = "delivered"; break;
            default: System.out.println("Invalid choice."); return;
        }

        targetShipment.setStatus(newStatus);
        DataStore.saveShipments();
        System.out.println("Status updated to: " + newStatus);
        MyLogger.writeToLog("Driver " + driver.getUsername() + " updated shipment " + shipmentId + " to: " + newStatus);
    }

    // View and update personal information
    protected static void viewUpdateProfile(Scanner scanner, DeliveryPersonnel driver) {
        System.out.println("\n=== My Profile ===");
        System.out.println(driver.getProfileInfo());

        System.out.print("\nType 'edit' to update contact number or press Enter to go back: ");
        String choice = scanner.nextLine();

        if (choice.equalsIgnoreCase("edit")) {
            System.out.print("New Contact Number: ");
            String newContact = scanner.nextLine();
            driver.setContactNumber(newContact);
            DataStore.saveUsers();
            System.out.println("Contact number updated successfully!");
            MyLogger.writeToLog("Driver " + driver.getUsername() + " updated profile.");
        }
    }
}