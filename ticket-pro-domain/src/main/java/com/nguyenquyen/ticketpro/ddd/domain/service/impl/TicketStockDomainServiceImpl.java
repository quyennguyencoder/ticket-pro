package com.nguyenquyen.ticketpro.ddd.domain.service.impl;


import com.nguyenquyen.ticketpro.ddd.domain.repository.TicketStockRepository;
import com.nguyenquyen.ticketpro.ddd.domain.service.TicketStockDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TicketStockDomainServiceImpl implements TicketStockDomainService {

    private final TicketStockRepository ticketStockRepository;

    @Override
    public boolean decreaseStockByAtomicUpdate(Long ticketId, int quantity) {
        return ticketStockRepository.decreaseStockByAtomicUpdate(ticketId, quantity);
    }

    @Override
    public boolean increaseStock(Long ticketId, int quantity) {
        return ticketStockRepository.increaseStock(ticketId, quantity);
    }
}
