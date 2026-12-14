package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;


import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketStockRepository;
import com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.mapper.TicketStockJPAMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

@Repository
@Slf4j
@RequiredArgsConstructor
public class TicketStockRepositoryImpl implements TicketStockRepository {

    private final TicketStockJPAMapper ticketStockJPAMapper;

    @Override
    public boolean decreaseStockByAtomicUpdate(Long ticketId, int quantity) {
        return ticketStockJPAMapper.decreaseStockByAtomicUpdate(ticketId, quantity) > 0;
    }

    @Override
    public boolean increaseStock(Long ticketId, int quantity) {
        log.info("Rollback stock: increaseStock for ticketId: {} | quantity: {}", ticketId, quantity);
        return ticketStockJPAMapper.increaseStock(ticketId, quantity) > 0;
    }
}
