package io.github.anigaut.adhdresources.ticket;

import io.github.anigaut.adhdresources.core.exception.HttpException;
import io.github.anigaut.adhdresources.core.utils.Constants;
import io.github.anigaut.adhdresources.reviewer.Reviewer;
import io.github.anigaut.adhdresources.reviewer.ReviewerRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class TicketServiceTest {
    private static final String ADMIN_EMAIL = "admin@example.com";

    private final TicketRepository ticketRepository = mock(TicketRepository.class);
    private final ReviewerRepository reviewerRepository = mock(ReviewerRepository.class);
    private final TicketService ticketService = new TicketService(
            ticketRepository, null, reviewerRepository, mock(TicketMapper.class), null);

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    private static void loginAs(String email, String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                email, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    private static Reviewer reviewer(String email) {
        Reviewer reviewer = new Reviewer();
        reviewer.setId(UUID.randomUUID());
        reviewer.setEmail(email);
        return reviewer;
    }

    @Test
    void reviewerListingTicketsOnlyGetsTheirOwn() {
        Reviewer caller = reviewer("me@example.com");
        when(reviewerRepository.findByEmail(caller.getEmail())).thenReturn(caller);
        when(ticketRepository.findByReviewerId(eq(caller.getId()), any())).thenReturn(Page.empty());
        loginAs(caller.getEmail(), "REVIEWER");

        ticketService.getTickets(null, null, 0, caller.getEmail());
        ticketService.getTickets(null, UUID.randomUUID(), 0, caller.getEmail());

        verify(ticketRepository, times(2)).findByReviewerId(eq(caller.getId()), any());
        verify(ticketRepository, never()).findAll(any(Pageable.class));
    }

    @Test
    void adminListingTicketsGetsAll() {
        when(ticketRepository.findAll(any(Pageable.class))).thenReturn(Page.empty());
        loginAs(ADMIN_EMAIL, "ADMIN");

        ticketService.getTickets(null, null, 0, ADMIN_EMAIL);

        verify(ticketRepository).findAll(any(Pageable.class));
    }

    @Test
    void reviewerWithAdminEmailCannotDeleteSomeoneElsesTicket() {
        Ticket ticket = new Ticket();
        ticket.setReviewer(reviewer("victim@example.com"));
        ticket.setStatus(Constants.TicketStatus.OPEN);
        when(ticketRepository.findById(any())).thenReturn(Optional.of(ticket));
        loginAs(ADMIN_EMAIL, "REVIEWER");

        assertThrows(HttpException.class, () -> ticketService.deleteTicket(UUID.randomUUID(), ADMIN_EMAIL));
        verify(ticketRepository, never()).delete(any());
    }
}
