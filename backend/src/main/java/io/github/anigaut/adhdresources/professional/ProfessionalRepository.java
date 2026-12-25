package io.github.anigaut.adhdresources.professional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface ProfessionalRepository extends JpaRepository<Professional, UUID> {
    // A null filter matches every professional.
    @Query("SELECT p FROM Professional p " +
            "JOIN FETCH p.professionalType type " +
            "JOIN FETCH p.city city " +
            "WHERE (:type IS NULL OR type.title = :type) " +
            "AND (:state IS NULL OR city.state.name = :state) " +
            "AND (:city IS NULL OR city.name = :city) " +
            "ORDER BY p.name ASC")
    List<Professional> search(@Param("type") String type, @Param("state") String state, @Param("city") String city);

    boolean existsBySlug(String slug);

    List<Professional> findByNameContainingIgnoreCase(String name);
}
