package com.nguyenquyen.ticketpro.ddd.domain.repository;

public interface TicketStockRepository {
    boolean decreaseStockByAtomicUpdate(Long ticketId, int quantity);
    boolean increaseStock(Long ticketId, int quantity);
}
