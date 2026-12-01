package ru.edu.pr05;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Service layer: creates and finds business trips; it does not own transition rules. */
public class BusinessTripService {
    private final List<BusinessTrip> trips = new ArrayList<>();

    public BusinessTrip create(String id, LocalDate start, LocalDate end) {
        BusinessTrip trip = new BusinessTrip(id, start, end);
        trips.add(trip);
        return trip;
    }

    public List<BusinessTrip> findByStatus(TripStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("status is null");
        }

        List<BusinessTrip> result = new ArrayList<>();
        for (BusinessTrip trip : trips) {
            if (trip.getStatus() == status) {
                result.add(trip);
            }
        }
        return List.copyOf(result);
    }

    /** Variant 10, part B: true exactly when the trip starts after today's date. */
    public boolean addIsFutureTrip(BusinessTrip trip) {
        if (trip == null) {
            throw new IllegalArgumentException("trip is null");
        }
        return trip.getStart().isAfter(LocalDate.now());
    }
}
