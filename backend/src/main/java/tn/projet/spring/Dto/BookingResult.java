package tn.projet.spring.Dto;

/** Response of a booking request, in the shape the Angular client expects. */
public record BookingResult(boolean success, String message, ReservationResponse reservation) {
}
