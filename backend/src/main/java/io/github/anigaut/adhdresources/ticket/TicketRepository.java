package io.github.anigaut.adhdresources.ticket;

import io.github.anigaut.adhdresources.core.utils.Constants;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, UUID> {
    Page<Ticket> findByStatus(Constants.TicketStatus status, Pageable pageable);
    Page<Ticket> findByReviewerId(UUID reviewerId, Pageable pageable);
    Page<Ticket> findByStatusAndReviewerId(Constants.TicketStatus status, UUID reviewerId, Pageable pageable);
}
