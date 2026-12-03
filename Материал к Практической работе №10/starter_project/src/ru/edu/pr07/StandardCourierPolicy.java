package ru.edu.pr07; 
public class StandardCourierPolicy implements DeliveryPolicy {
    public boolean supports(DeliveryRequest r){ 
        return r != null
            && r.type() == DeliveryType.STANDARD
            && r.weightKg() <= 20.0;
    }
    public double calculateCost(DeliveryRequest r){ 
        return Math.max(30.0, r.distanceKm() * 50.0);
    } 
    }
