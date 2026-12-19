package tn.projet.spring.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.projet.spring.Dto.BookingResult;
import tn.projet.spring.Dto.ReservationRequest;
import tn.projet.spring.Dto.ReservationResponse;
import tn.projet.spring.service.ReservationService;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/reserve/terrain")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResult reserveTerrain(@Valid @RequestBody ReservationRequest request, Authentication auth) {
        ReservationResponse reservation = reservationService.reserveTerrain(request, auth.getName());
        return new BookingResult(true, "Réservation confirmée pour le terrain.", reservation);
    }

    @PostMapping("/reserve/gymnasium")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResult reserveGymnasium(@Valid @RequestBody ReservationRequest request, Authentication auth) {
        ReservationResponse reservation = reservationService.reserveGymnasium(request, auth.getName());
        return new BookingResult(true, "Réservation de gymnase confirmée.", reservation);
    }

    /** Reservations of the logged-in user. */
    @GetMapping("/me")
    public List<ReservationResponse> myReservations(Authentication auth) {
        return reservationService.getReservationsOf(auth.getName());
    }

    @GetMapping("/terrains")
    public List<ReservationResponse> getAllTerrainReservations() {
        return reservationService.getAllTerrainReservations();
    }

    @GetMapping("/gymnasiums")
    public List<ReservationResponse> getAllGymnasiumReservations() {
        return reservationService.getAllGymnasiumReservations();
    }

    /** Existing bookings of a field, so the client can show which slots are taken. */
    @GetMapping("/available")
    public List<ReservationResponse> getReservationsForSpace(@RequestParam String space) {
        return reservationService.getReservationsForTerrain(space);
    }

    @DeleteMapping({"/terrains/{id}", "/gymnasiums/{id}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id, Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        reservationService.cancel(id, auth.getName(), isAdmin);
    }
}
