package com.airbnb.repositories;

import com.airbnb.models.Reservation;
import com.airbnb.models.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByPropertyId(Long propertyId);

    List<Reservation> findByGuestId(Long guestId);

    List<Reservation> findByPropertyOwnerId(Long propertyOwnerId);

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
