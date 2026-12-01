package ru.edu.pr05;

import java.time.LocalDate;

/**
 * Domain model for a business trip request.
 * The status can only be changed through the domain methods below.
 */
public class BusinessTrip {
    private final String id;
    private final LocalDate start;
    private final LocalDate end;
    private TripStatus status = TripStatus.DRAFT;
    private String rejectionReason;

    /** Creates a trip after validating its immutable data. */
    public BusinessTrip(String id, LocalDate start, LocalDate end) {
        // R1: an identifier must be present.
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id is null or blank");
        }

        // R2: dates must be present and start must not be after end.
        if (start == null || end == null || start.isAfter(end)) {
            throw new IllegalArgumentException("start must be <= end");
        }

        this.id = id;
        this.start = start;
        this.end = end;
    }

    /** R3, R4 and variant 10A: DRAFT -> SUBMITTED, unless start is in the past. */
    public void submit() {
        if (status != TripStatus.DRAFT) {
            throw transitionError(TripStatus.SUBMITTED);
        }

        // Variant 10, part A: a trip that has already started cannot be submitted.
        if (start.isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                    "submit недопустим: дата начала командировки уже в прошлом (" + start + ")"
            );
        }

        status = TripStatus.SUBMITTED;
    }

    /** R5: SUBMITTED -> APPROVED. */
    public void approve() {
        if (status != TripStatus.SUBMITTED) {
            throw transitionError(TripStatus.APPROVED);
        }
        status = TripStatus.APPROVED;
    }

    /** R5, R6: SUBMITTED -> REJECTED; the reason must contain at least 10 characters. */
    public void reject(String reason) {
        if (status != TripStatus.SUBMITTED) {
            throw transitionError(TripStatus.REJECTED);
        }
        if (reason == null || reason.length() < 10) {
            int length = reason == null ? 0 : reason.length();
            throw new IllegalArgumentException(
                    "rejectionReason must be at least 10 characters, got " + length
            );
        }

        rejectionReason = reason;
        status = TripStatus.REJECTED;
    }

    /** R7: DRAFT/SUBMITTED/APPROVED -> CANCELLED. */
    public void cancel() {
        if (status == TripStatus.REJECTED
                || status == TripStatus.COMPLETED
                || status == TripStatus.CANCELLED) {
            throw transitionError(TripStatus.CANCELLED);
        }
        status = TripStatus.CANCELLED;
    }

    /** R8, R9: APPROVED -> COMPLETED when today is not before the end date. */
    public void complete() {
        complete(LocalDate.now());
    }

    /**
     * Date-injectable overload retained from the supplied starter project.
     * It makes the R9 boundary deterministic in SelfCheck.
     */
    public void complete(LocalDate today) {
        if (status != TripStatus.APPROVED) {
            throw transitionError(TripStatus.COMPLETED);
        }
        if (today == null) {
            throw new IllegalArgumentException("today is null");
        }
        if (today.isBefore(end)) {
            throw new IllegalStateException(
                    "complete возможен только после " + end
            );
        }
        status = TripStatus.COMPLETED;
    }

    private IllegalStateException transitionError(TripStatus target) {
        return new IllegalStateException(
                "Ошибка перехода: " + status + " -> " + target + " недопустим"
        );
    }

    // Getters only: status and rejectionReason have no public setter (R10).
    public String getId() {
        return id;
    }

    public LocalDate getStart() {
        return start;
    }

    public LocalDate getEnd() {
        return end;
    }

    public TripStatus getStatus() {
        return status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }
}
