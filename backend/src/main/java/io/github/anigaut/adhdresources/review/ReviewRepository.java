package io.github.anigaut.adhdresources.review;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByProfessionalId(UUID professionalId);
    List<Review> findByReviewerId(UUID reviewerId);

    // A null filter matches every review. Postgres needs the casts to know the type of a null date.
    @Query("SELECT r FROM Review r " +
            "WHERE (:id IS NULL OR r.id = :id) " +
            "AND (:reviewerId IS NULL OR r.reviewer.id = :reviewerId) " +
            "AND (:professionalId IS NULL OR r.professional.id = :professionalId) " +
            "AND (CAST(:fromDate AS Instant) IS NULL OR r.updatedAt >= :fromDate) " +
            "AND (CAST(:toDate AS Instant) IS NULL OR r.updatedAt <= :toDate)")
    Page<Review> searchForAdmin(
            @Param("id") UUID id,
            @Param("reviewerId") UUID reviewerId,
            @Param("professionalId") UUID professionalId,
            @Param("fromDate") Instant fromDate,
            @Param("toDate") Instant toDate,
            Pageable pageable);

    @Modifying
    @Query("UPDATE Review r SET r.reviewer = null WHERE r.reviewer.id = :reviewerId")
    void detachFromReviewer(@Param("reviewerId") UUID reviewerId);
}
