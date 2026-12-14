package com.nguyenquyen.ticketpro.ddd.domain.repository;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.OrderQueue;

import java.util.Optional;

public interface OrderQueueRepository {
    OrderQueue save(OrderQueue orderQueue);
    Optional<OrderQueue> findByToken(String token);
    boolean updateStatus(String token, int status, String orderNumber, String message);
}