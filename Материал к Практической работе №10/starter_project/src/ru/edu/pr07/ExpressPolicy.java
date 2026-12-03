package ru.edu.pr07; public class ExpressPolicy implements DeliveryPolicy {
     public boolean supports(DeliveryRequest r) {
        return r != null
            && r.type() == DeliveryType.EXPRESS
            && r.weightKg() <= 10.0;
        // return false; /* TODO 3 */ 
    } 
    public double calculateCost(DeliveryRequest r) { 
        return Math.max(1000.0, r.distanceKm() * 100.0) + r.orderAmount() * 0.01;
        //return 0; /* TODO 4 */ 
    } 
}
