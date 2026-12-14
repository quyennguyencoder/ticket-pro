package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.Ticket;
import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketRepository;
import com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.mapper.TicketJPAMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Slf4j
@RequiredArgsConstructor
public class TicketRepositoryImpl implements TicketRepository {

    private final TicketJPAMapper ticketJPAMapper;

    @Override
    public List<Ticket> findAllActive() {
        log.info("Finding all active tickets");
        return ticketJPAMapper.findByStatus(1);
    }

    @Override
    public Ticket save(Ticket ticket) {
        log.info("Saving ticket: {}", ticket.getName());
        return ticketJPAMapper.save(ticket);
    }

    @Override
    public Ticket update(Ticket ticket) {
        log.info("Updating ticket: {}", ticket.getId());
        return ticketJPAMapper.save(ticket);
    }

    @Override
    public Optional<Ticket> findById(Long id) {
        log.info("Finding ticket: {}", id);
        return ticketJPAMapper.findById(id);
    }

    @Override
    public void deleteTicket(Long ticketId) {
        log.info("Soft deleting ticket: {}", ticketId);
        Optional<Ticket> optionalTicket = ticketJPAMapper.findById(ticketId);
    }

    @Override
    public List<Ticket> getAllActiveTickets() {
        log.info("Finding all active tickets");
        return ticketJPAMapper.findByStatus(1);
    }


}
