package com.nguyenquyen.ticketpro.ddd.domain.service;

public interface TicketStockDomainService {
    boolean decreaseStockByAtomicUpdate(Long ticketId, int quantity);
    boolean increaseStock(Long ticketId, int quantity);
}
