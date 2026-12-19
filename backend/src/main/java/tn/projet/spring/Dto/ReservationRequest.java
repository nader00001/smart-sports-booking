package tn.projet.spring.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/** Booking request: the client sends either {@code terrain: {id}} or {@code gymnasium: {id}}. */
public record ReservationRequest(
        SpaceRef terrain,
        SpaceRef gymnasium,
        @NotNull @Future(message = "La réservation doit être dans le futur") LocalDateTime startDate,
        @NotNull LocalDateTime endDate) {

    public record SpaceRef(Long id) {
    }

    @JsonIgnore
    @AssertTrue(message = "La date de début doit être avant la date de fin")
    public boolean isValidPeriod() {
        return startDate == null || endDate == null || startDate.isBefore(endDate);
    }
}
