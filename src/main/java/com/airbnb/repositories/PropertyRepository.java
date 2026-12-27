package com.airbnb.repositories;

import com.airbnb.models.Property;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    @Query("SELECT p FROM Property p LEFT JOIN FETCH p.owner WHERE p.owner.id = :ownerId")
    List<Property> findAllPropertiesByOwnerId(Long ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("Select p FROM Property p Where p.id = :id")
    Optional<Property> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT p FROM Property p
            LEFT JOIN FETCH p.owner
            WHERE (:city IS NULL OR LOWER(p.city) = LOWER(CAST(:city AS string)))
              AND (:minPrice IS NULL OR p.pricePerNight >= :minPrice)
              AND (:maxPrice IS NULL OR p.pricePerNight <= :maxPrice)
              AND (:guests IS NULL OR p.maxGuests >= :guests)
            """)
    List<Property> searchProperties(
            @Param("city") String city,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("guests") Integer guests
    );
}
