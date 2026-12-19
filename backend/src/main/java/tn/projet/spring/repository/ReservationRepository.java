package tn.projet.spring.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.projet.spring.entity.Reservation;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    /** True when an existing booking of the field overlaps [start, end). */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.terrain.id = :terrainId and r.startDate < :end and r.endDate > :start
            """)
    boolean existsOverlappingTerrainReservation(@Param("terrainId") Long terrainId,
                                                @Param("start") LocalDateTime start,
                                                @Param("end") LocalDateTime end);

    /** True when an existing booking of the gym overlaps [start, end). */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.gymnasium.id = :gymnasiumId and r.startDate < :end and r.endDate > :start
            """)
    boolean existsOverlappingGymnasiumReservation(@Param("gymnasiumId") Long gymnasiumId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end);

    List<Reservation> findByTerrainIsNotNullOrderByStartDateAsc();

    List<Reservation> findByGymnasiumIsNotNullOrderByStartDateAsc();

    List<Reservation> findByTerrain_NameOrderByStartDateAsc(String terrainName);

    List<Reservation> findByReservedByOrderByStartDateAsc(String email);
}
