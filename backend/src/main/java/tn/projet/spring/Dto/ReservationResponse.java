package tn.projet.spring.Dto;

import tn.projet.spring.entity.Reservation;

import java.time.LocalDateTime;

public record ReservationResponse(
        Long id,
        LocalDateTime startDate,
        LocalDateTime endDate,
        String reservedBy,
        SpaceSummary terrain,
        SpaceSummary gymnasium) {

    public record SpaceSummary(Long id, String name) {
    }

    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getStartDate(),
                r.getEndDate(),
                r.getReservedBy(),
                r.getTerrain() == null ? null : new SpaceSummary(r.getTerrain().getId(), r.getTerrain().getName()),
                r.getGymnasium() == null ? null : new SpaceSummary(r.getGymnasium().getId(), r.getGymnasium().getName()));
    }
}
