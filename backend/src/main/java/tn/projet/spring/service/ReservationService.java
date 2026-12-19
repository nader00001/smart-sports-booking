package tn.projet.spring.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.projet.spring.Dto.ReservationRequest;
import tn.projet.spring.Dto.ReservationResponse;
import tn.projet.spring.entity.Gymnasium;
import tn.projet.spring.entity.Reservation;
import tn.projet.spring.entity.Terrain;
import tn.projet.spring.exception.ConflictException;
import tn.projet.spring.exception.ResourceNotFoundException;
import tn.projet.spring.repository.GymnasiumRepository;
import tn.projet.spring.repository.ReservationRepository;
import tn.projet.spring.repository.TerrainRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TerrainRepository terrainRepository;
    private final GymnasiumRepository gymnasiumRepository;

    public boolean isTerrainAvailable(Long terrainId, LocalDateTime start, LocalDateTime end) {
        return !reservationRepository.existsOverlappingTerrainReservation(terrainId, start, end);
    }

    public boolean isGymnasiumAvailable(Long gymnasiumId, LocalDateTime start, LocalDateTime end) {
        return !reservationRepository.existsOverlappingGymnasiumReservation(gymnasiumId, start, end);
    }

    @Transactional
    public ReservationResponse reserveTerrain(ReservationRequest request, String userEmail) {
        Long terrainId = requireId(request.terrain(), "terrain");
        Terrain terrain = terrainRepository.findById(terrainId)
                .orElseThrow(() -> new ResourceNotFoundException("Terrain", terrainId));

        if (!isTerrainAvailable(terrainId, request.startDate(), request.endDate())) {
            throw new ConflictException("Le terrain n'est pas disponible pour cette période. Veuillez choisir une autre plage horaire.");
        }

        Reservation reservation = newReservation(request, userEmail);
        reservation.setTerrain(terrain);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse reserveGymnasium(ReservationRequest request, String userEmail) {
        Long gymnasiumId = requireId(request.gymnasium(), "gymnase");
        Gymnasium gymnasium = gymnasiumRepository.findById(gymnasiumId)
                .orElseThrow(() -> new ResourceNotFoundException("Gymnase", gymnasiumId));

        if (!isGymnasiumAvailable(gymnasiumId, request.startDate(), request.endDate())) {
            throw new ConflictException("Le gymnase n'est pas disponible pour les dates spécifiées.");
        }

        Reservation reservation = newReservation(request, userEmail);
        reservation.setGymnasium(gymnasium);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    /** A booking can be cancelled by the user who made it or by an administrator. */
    @Transactional
    public void cancel(Long reservationId, String userEmail, boolean isAdmin) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", reservationId));
        if (!isAdmin && !userEmail.equals(reservation.getReservedBy())) {
            throw new AccessDeniedException("Vous ne pouvez annuler que vos propres réservations.");
        }
        reservationRepository.delete(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllTerrainReservations() {
        return reservationRepository.findByTerrainIsNotNullOrderByStartDateAsc().stream().map(ReservationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllGymnasiumReservations() {
        return reservationRepository.findByGymnasiumIsNotNullOrderByStartDateAsc().stream().map(ReservationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsForTerrain(String terrainName) {
        return reservationRepository.findByTerrain_NameOrderByStartDateAsc(terrainName).stream().map(ReservationResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsOf(String userEmail) {
        return reservationRepository.findByReservedByOrderByStartDateAsc(userEmail).stream().map(ReservationResponse::from).toList();
    }

    private static Long requireId(ReservationRequest.SpaceRef ref, String label) {
        if (ref == null || ref.id() == null) {
            throw new IllegalArgumentException("L'identifiant du " + label + " est obligatoire.");
        }
        return ref.id();
    }

    private static Reservation newReservation(ReservationRequest request, String userEmail) {
        Reservation reservation = new Reservation();
        reservation.setStartDate(request.startDate());
        reservation.setEndDate(request.endDate());
        reservation.setReservedBy(userEmail);
        return reservation;
    }
}
