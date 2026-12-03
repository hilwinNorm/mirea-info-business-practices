package ru.edu.pr07; public interface DeliveryPolicy {
    boolean supports(DeliveryRequest request); 
    double calculateCost(DeliveryRequest request);

    public DeliveryPolicy get(DeliveryType type) {
        return switch(type) {
            case STANDARD -> new StandardCourierPolicy();
            case EXPRESS -> new ExpressPolicy();
            case PICKUP -> new PickupPolicy();
            case DRONE -> new DronePolicy();
        }
    } 
}
