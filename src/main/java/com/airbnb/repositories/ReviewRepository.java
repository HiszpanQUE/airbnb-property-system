package com.airbnb.repositories;

import com.airbnb.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    @Query("""
        SELECT r FROM Review r
        LEFT JOIN FETCH r.author
        WHERE r.property.id = :propertyId
        ORDER BY r.createdAt DESC
        """)
    List<Review> findByPropertyIdOrderByCreatedAtDesc(@Param("propertyId") Long propertyId);

    boolean existsByReservationId(Long reservationId);
    void deleteByPropertyId(Long propertyId);
}
