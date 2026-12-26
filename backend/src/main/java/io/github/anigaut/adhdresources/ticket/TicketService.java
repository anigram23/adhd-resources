package io.github.anigaut.adhdresources.ticket;

import io.github.anigaut.adhdresources.core.security.AuthUtil;
import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.core.utils.Constants;
import io.github.anigaut.adhdresources.review.Review;
import io.github.anigaut.adhdresources.review.ReviewRepository;
import io.github.anigaut.adhdresources.reviewer.Reviewer;
import io.github.anigaut.adhdresources.reviewer.ReviewerRepository;
import io.github.anigaut.adhdresources.ticket.dto.TicketRequestDTO;
import io.github.anigaut.adhdresources.ticket.dto.TicketResponseDTO;
import io.github.anigaut.adhdresources.ticket.dto.TicketUpdateDTO;
import io.github.anigaut.adhdresources.ticketType.TicketType;
import io.github.anigaut.adhdresources.ticketType.TicketTypeRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final TicketTypeRepository ticketTypeRepository;
    private final ReviewerRepository reviewerRepository;
    private final TicketMapper ticketMapper;
    private final ReviewRepository reviewRepository;

    @Transactional
    public TicketResponseDTO createTicket(TicketRequestDTO requestDTO, String reviewerEmail) {
        TicketType ticketType = ticketTypeRepository.findById(requestDTO.getTicketTypeId())
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A ticket type with this ID doesn't exist."));
        Reviewer reviewer = findReviewer(reviewerEmail);

        Review review = null;
        if (requestDTO.getReviewId() != null) {
            review = reviewRepository.findById(requestDTO.getReviewId())
                    .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A review with this ID doesn't exist."));
        }

        if (ticketType.getId() == 2 && review == null) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "ticketTypeId", "Please report reviews from the reviews page.");
        }

        Ticket ticket = new Ticket();
        ticket.setTicketType(ticketType);
        ticket.setReviewer(reviewer);
        ticket.setReview(review);
        ticket.setContent(requestDTO.getContent());
        ticket.setStatus(Constants.TicketStatus.OPEN);

        return ticketMapper.toResponseDTO(ticketRepository.save(ticket));
    }

    public PagedModel<TicketResponseDTO> getTickets(Constants.TicketStatus status, UUID reviewerId, int page, String callerEmail) {
        // reviewers only ever see their own tickets, whatever reviewerId they send
        if (!AuthUtil.isAdmin()) {
            reviewerId = findReviewer(callerEmail).getId();
        }

        Sort newestFirst = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Constants.PAGE_SIZE, newestFirst);

        Page<Ticket> tickets;
        if (status != null && reviewerId != null) {
            tickets = ticketRepository.findByStatusAndReviewerId(status, reviewerId, pageRequest);
        } else if (status != null) {
            tickets = ticketRepository.findByStatus(status, pageRequest);
        } else if (reviewerId != null) {
            tickets = ticketRepository.findByReviewerId(reviewerId, pageRequest);
        } else {
            tickets = ticketRepository.findAll(pageRequest);
        }
        return new PagedModel<>(tickets.map(ticketMapper::toResponseDTO));
    }

    public TicketResponseDTO getTicketById(UUID id, String callerEmail) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A ticket with this ID doesn't exist."));

        boolean isOwner = ticket.getReviewer().getEmail().equals(callerEmail);
        if (!AuthUtil.isAdmin() && !isOwner) {
            throw new HttpException(HttpStatus.FORBIDDEN, "You do not have permission to view this ticket.");
        }

        return ticketMapper.toResponseDTO(ticket);
    }

    @Transactional
    public TicketResponseDTO updateTicket(UUID id, TicketUpdateDTO updateDTO) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A ticket with this ID doesn't exist."));
        ticketMapper.updateTicketFromDTO(updateDTO, ticket);
        return ticketMapper.toResponseDTO(ticket);
    }

    @Transactional
    public void deleteTicket(UUID id, String callerEmail) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new HttpException(HttpStatus.NOT_FOUND, "A ticket with this ID doesn't exist."));

        if (ticket.getStatus() != Constants.TicketStatus.OPEN) {
            throw new HttpException(HttpStatus.BAD_REQUEST, "Only tickets with an OPEN status can be deleted.");
        }

        boolean isAdmin = AuthUtil.isAdmin();
        boolean isOwner = ticket.getReviewer().getEmail().equals(callerEmail);

        if (!isAdmin && !isOwner) {
            throw new HttpException(HttpStatus.FORBIDDEN, "You do not have permission to delete this ticket.");
        }

        ticketRepository.delete(ticket);
    }

    private Reviewer findReviewer(String email) {
        Reviewer reviewer = reviewerRepository.findByEmail(email);
        if (reviewer == null) {
            throw new HttpException(HttpStatus.NOT_FOUND, "A reviewer with this email doesn't exist.");
        }
        return reviewer;
    }
}
