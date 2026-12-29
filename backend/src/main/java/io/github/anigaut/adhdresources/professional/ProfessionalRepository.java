package io.github.anigaut.adhdresources.professional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ProfessionalRepository extends JpaRepository<Professional, UUID> {
    // A null or false filter matches every professional; online needs at least one review confirming it.
    @Query("SELECT p FROM Professional p " +
            "JOIN FETCH p.professionalType type " +
            "JOIN FETCH p.city city " +
            "WHERE (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND (:type IS NULL OR type.title = :type) " +
            "AND (:state IS NULL OR city.state.name = :state) " +
            "AND (:city IS NULL OR city.name = :city) " +
            "AND (:online = FALSE OR EXISTS (" +
            "SELECT review.id FROM Review review " +
            "WHERE review.professional = p AND review.doesOnlineConsultations = TRUE))")
    Page<Professional> search(
            @Param("name") String name,
            @Param("type") String type,
            @Param("state") String state,
            @Param("city") String city,
            @Param("online") boolean online,
            Pageable pageable);

    boolean existsBySlug(String slug);
}
