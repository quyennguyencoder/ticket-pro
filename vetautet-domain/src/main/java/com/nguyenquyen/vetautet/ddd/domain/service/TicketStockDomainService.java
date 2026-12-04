package com.nguyenquyen.vetautet.ddd.domain.service;

public interface TicketStockDomainService {
    boolean decreaseStockByAtomicUpdate(Long ticketId, int quantity);
    boolean increaseStock(Long ticketId, int quantity);
}
