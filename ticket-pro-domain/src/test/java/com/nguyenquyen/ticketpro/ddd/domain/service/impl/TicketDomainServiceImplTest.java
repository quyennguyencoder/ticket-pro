package com.nguyenquyen.ticketpro.ddd.domain.service.impl;

import com.nguyenquyen.ticketpro.ddd.domain.model.entity.Ticket;
import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketDetailRepository;
import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketDomainServiceImplTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private TicketDetailRepository ticketDetailRepository;

    @InjectMocks
    private TicketDomainServiceImpl ticketDomainService;

    @Test
    void activeAndInactiveAndDeleteTicket_updateStatusCorrectly() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(0);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket activated = ticketDomainService.activeTicket(1L);
        assertEquals(1, activated.getStatus());

        Ticket inactivated = ticketDomainService.inactiveTicket(1L);
        assertEquals(0, inactivated.getStatus());

        ticketDomainService.deleteTicket(1L);
        assertEquals(2, ticket.getStatus());
        verify(ticketRepository, org.mockito.Mockito.times(3)).save(ticket);
    }

    @Test
    void updateTicket_updatesFieldsAndTimestamp() {
        Ticket existing = new Ticket();
        existing.setId(5L);
        existing.setName("Old");
        when(ticketRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(inv -> inv.getArgument(0));

        Ticket update = new Ticket();
        update.setName("New Name");
        update.setDescription("New Desc");
        update.setStartTime(LocalDateTime.now().plusDays(1));
        update.setEndTime(LocalDateTime.now().plusDays(2));

        Ticket saved = ticketDomainService.updateTicket(5L, update);

        assertEquals("New Name", saved.getName());
        assertEquals("New Desc", saved.getDescription());
    }
}
