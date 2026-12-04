package com.nguyenquyen.vetautet.ddd.infrastructure.persistence.repository;


import com.nguyenquyen.vetautet.ddd.domain.repository.TicketStockRepository;
import com.nguyenquyen.vetautet.ddd.infrastructure.persistence.mapper.TicketStockJPAMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TicketStockRepositoryImpl implements TicketStockRepository {

    @Autowired
    private TicketStockJPAMapper ticketStockJPAMapper;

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
