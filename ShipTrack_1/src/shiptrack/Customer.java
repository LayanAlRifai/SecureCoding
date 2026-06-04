package shiptrack;


import java.util.Scanner;

public class Customer extends User {

    public Customer(String id, String username, String password, String contactNumber, String idNumber) {
        super(id, username, password, "Customer", contactNumber, idNumber);
    }

    // Create shipment request
    protected static void createShipmentRequest(Scanner scanner, Customer customer) {
        System.out.println("\n=== Create Shipment Request ===");

        try {
            System.out.print("Enter Pickup Address: ");
            String rawPickup = scanner.nextLine();

            // SANITIZE ADDRESS
            String pickupAddress = InputSanitizer.sanitizeAddress(rawPickup);
            if (pickupAddress == null || pickupAddress.isEmpty()) {
                System.out.println("Error: Pickup address contains no valid characters!");
                return;
            }


            System.out.print("Enter Delivery Address: ");
            String rawDelivery = scanner.nextLine();

            // SANITIZE ADDRESS
            String deliveryAddress = InputSanitizer.sanitizeAddress(rawDelivery);
            if (deliveryAddress == null || deliveryAddress.isEmpty()) {
                System.out.println("Error: Delivery address contains no valid characters!");
                return;
            }

            System.out.print("Enter Package Weight (kg): ");
            double weight = Double.parseDouble(scanner.nextLine());

            if (weight <= 0) {
                System.out.println("Weight must be greater than 0.");
                return;
            }

            if (weight > 1000) {
                System.out.println("Warning: Package weight exceeds 1000kg. Additional fees may apply.");
            }

            String shipmentId = "SHP-" + System.currentTimeMillis();
            Shipment newShipment = new Shipment(shipmentId, customer.getUserId(), customer.getUsername(),
                    pickupAddress, deliveryAddress, weight);
            DataStore.addShipment(newShipment);

            System.out.println("\n✓ Shipment Request Created Successfully!");
            System.out.println("Shipment ID: " + shipmentId);
            System.out.println("Pickup: " + pickupAddress);
            System.out.println("Delivery: " + deliveryAddress);
            MyLogger.writeToLog("Customer " + customer.getUsername() + " created shipment: " + shipmentId);

        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid weight. Please enter a number.");
        } catch (Exception e) {
            System.out.println("Shipment creation failed: " + e.getMessage());
            MyLogger.writeToLog("Shipment creation failed: " + e.getMessage());
        }
    }
    // Track package status
    protected static void trackPackage(Scanner scanner, Customer customer) {
        System.out.println("\n=== Track Package ===");

        // Show customer's shipments
        boolean hasShipments = false;
        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getCustomerId().equals(customer.getUserId())) {
                System.out.println("Shipment ID: " + shipment.getShipmentId() + " | Status: " + shipment.getStatus());
                hasShipments = true;
            }
        }

        if (!hasShipments) {
            System.out.println("You have no shipment requests.");
            return;
        }

        System.out.print("\nEnter Shipment ID to track: ");
        String shipmentId = scanner.nextLine();

        for (Shipment shipment : DataStore.shipments) {
            if (shipment.getShipmentId().equals(shipmentId) && shipment.getCustomerId().equals(customer.getUserId())) {
                System.out.println("\n" + shipment.getTrackingInfo());
                MyLogger.writeToLog("Customer " + customer.getUsername() + " tracked shipment: " + shipmentId);
                return;
            }
        }

        System.out.println("Shipment not found or does not belong to you.");
    }

    // View and update personal information
    protected static void viewUpdateProfile(Scanner scanner, Customer customer) {
        System.out.println("\n=== My Profile ===");
        System.out.println(customer.getProfileInfo());

        System.out.print("\nType 'edit' to update information or press Enter to go back: ");
        String choice = scanner.nextLine();

        if (choice.equalsIgnoreCase("edit")) {
            boolean changesMade = false;

            // Edit Username
            System.out.print("New Username (current: " + customer.getUsername() + ", press Enter to skip): ");
            String newUsername = scanner.nextLine();
            if (!newUsername.trim().isEmpty()) {
                // Check if username is already taken
                User existingUser = DataStore.getUserByUsername(newUsername);
                if (existingUser != null && !existingUser.getUserId().equals(customer.getUserId())) {
                    System.out.println("Username '" + newUsername + "' is already taken!");
                } else {
                    customer.setUsername(newUsername);
                    changesMade = true;
                }
            }

            // Edit Contact Number
            System.out.print("New Contact Number (current: " + customer.getContactNumber() + ", press Enter to skip): ");
            String newContact = scanner.nextLine();
            if (!newContact.trim().isEmpty()) {
                customer.setContactNumber(newContact);
                changesMade = true;
            }

            // Edit ID Number
            System.out.print("New ID Number (current: " + customer.getIdNumber() + ", press Enter to skip): ");
            String newIdNumber = scanner.nextLine();
            if (!newIdNumber.trim().isEmpty()) {
                customer.setIdNumber(newIdNumber);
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
                } else if (customer.changePassword(currentPwd, newPwd)) {
                    System.out.println("Password changed successfully!");
                    changesMade = true;
                }
            }

            if (changesMade) {
                DataStore.saveUsers();
                System.out.println("\nProfile updated successfully!");
                MyLogger.writeToLog("Customer " + customer.getUsername() + " updated profile.");
            } else {
                System.out.println("\nNo changes were made.");
            }
        }
    }
}