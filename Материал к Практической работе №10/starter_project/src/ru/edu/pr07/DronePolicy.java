package ru.edu.pr07;

public class DronePolicy implements DeliveryPolicy {

    public boolean supports(DeliveryRequest r) {
        return r != null
                && r.type() == DeliveryType.DRONE
                && r.weightKg() <= 5.0;
    }

    public double calculateCost(DeliveryRequest r) {
        return Math.max(300.0, r.distanceKm() * 20.0);
    }
}