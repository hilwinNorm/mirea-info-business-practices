package ru.edu.pr07; 
public class StandardCourierPolicy implements DeliveryPolicy {
    public boolean supports(DeliveryRequest r){ 
        return r != null
            && r.type() == DeliveryType.STANDART
            && r.weightKg() <= 20.0;

        //return false; /* TODO 1 */ 
    }
    public double calculateCost(DeliveryRequest r){ 
        return Math.max(30.0, r.distanceKm() * 50.0);
        //return 0; 
        /* TODO 2 */ 
    } 
    }
