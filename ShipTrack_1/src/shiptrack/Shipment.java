package shiptrack;

public class Shipment {
    private String shipmentId;
    private String customerId;
    private String customerName;
    private String pickupAddress;
    private String deliveryAddress;
    private double weight;
    private String status;  // "pending", "assigned", "picked up", "in transit", "delivered"
    private String assignedDriverId;
    private String assignedDriverName;
    private String createdAt;

    public Shipment(String shipmentId, String customerId, String customerName,
                    String pickupAddress, String deliveryAddress, double weight) {
        this.shipmentId = shipmentId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.weight = weight;
        this.status = "pending";
        this.assignedDriverId = "unassigned";
        this.assignedDriverName = "none";
        this.createdAt = java.time.LocalDateTime.now().toString();
    }

    // CONSTRUCTOR 2: For LOADING from file (ADD THIS!)
    public Shipment(String shipmentId, String customerId, String customerName,
                    String pickupAddress, String deliveryAddress, double weight,
                    String status, String assignedDriverId, String assignedDriverName,
                    String createdAt) {
        this.shipmentId = shipmentId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.pickupAddress = pickupAddress;
        this.deliveryAddress = deliveryAddress;
        this.weight = weight;
        this.status = status;
        this.assignedDriverId = assignedDriverId;
        this.assignedDriverName = assignedDriverName;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getShipmentId() { return shipmentId; }
    public String getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getPickupAddress() { return pickupAddress; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public double getWeight() { return weight; }
    public String getStatus() { return status; }
    public String getAssignedDriverId() { return assignedDriverId; }
    public String getAssignedDriverName() { return assignedDriverName; }
    public String getCreatedAt() { return createdAt; }


    public void setStatus(String status) {
        if ("pending".equals(status) || "assigned".equals(status) ||
                "picked up".equals(status) || "in transit".equals(status) ||
                "delivered".equals(status)) {
            this.status = status;
            MyLogger.writeToLog("Shipment " + shipmentId + " status updated to: " + status);
        } else {
            System.out.println("Invalid status. Valid statuses: pending, assigned, picked up, in transit, delivered");
        }
    }

    public void assignDriver(String driverId, String driverName) {
        this.assignedDriverId = driverId;
        this.assignedDriverName = driverName;
        this.status = "assigned";
        MyLogger.writeToLog("Shipment " + shipmentId + " assigned to driver: " + driverName);
    }

    public String getDetails() {
        return String.format("Shipment ID: %s | Customer: %s | Pickup: %s | Delivery: %s | Weight: %.2f kg | Status: %s | Driver: %s",
                shipmentId, customerName, pickupAddress, deliveryAddress, weight, status, assignedDriverName);
    }

    public String getTrackingInfo() {
        return String.format("Shipment: %s\nCustomer: %s\nStatus: %s\nPickup: %s\nDelivery: %s\nAssigned Driver: %s\nCreated: %s",
                shipmentId, customerName, status, pickupAddress, deliveryAddress, assignedDriverName, createdAt);
    }
}