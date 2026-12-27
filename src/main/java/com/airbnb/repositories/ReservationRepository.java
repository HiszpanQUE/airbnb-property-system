package com.airbnb.repositories;

import com.airbnb.models.Reservation;
import com.airbnb.models.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByPropertyId(Long propertyId);

    @Query("""
        SELECT r FROM Reservation r
        LEFT JOIN FETCH r.property p
        LEFT JOIN FETCH p.owner
        LEFT JOIN FETCH r.guest
        WHERE r.guest.id = :guestId
        """)
    List<Reservation> findByGuestId(@Param("guestId") Long guestId);

    @Query("""
        SELECT r FROM Reservation r
        LEFT JOIN FETCH r.property p
        LEFT JOIN FETCH p.owner
        LEFT JOIN FETCH r.guest
        WHERE p.owner.id = :propertyOwnerId
        """)
    List<Reservation> findByPropertyOwnerId(@Param("propertyOwnerId") Long propertyOwnerId);

    boolean existsByPropertyIdAndStatusNotAndEndDateGreaterThanEqual(
            Long propertyId,
            ReservationStatus status,
            LocalDate date
    );

    boolean existsByPropertyIdAndStatusNotAndStartDateLessThanAndEndDateGreaterThan(
            Long propertyId,
            ReservationStatus status,
            LocalDate endDate,
            LocalDate startDate
    );
}
