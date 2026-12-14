package com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.repository;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.OrderQueue;
import com.nguyenquyen.ticketpro.ddd.domain.repository.OrderQueueRepository;
import com.nguyenquyen.ticketpro.ddd.infrastructure.persistence.mapper.OrderQueueJPAMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Slf4j
@RequiredArgsConstructor
public class OrderQueueRepositoryImpl implements OrderQueueRepository {

    private final OrderQueueJPAMapper orderQueueJPAMapper;

    @Override
    public OrderQueue save(OrderQueue orderQueue) {
        return orderQueueJPAMapper.save(orderQueue);
    }

    @Override
    public Optional<OrderQueue> findByToken(String token) {
        return orderQueueJPAMapper.findByToken(token);
    }

    @Override
    @Transactional
    public boolean updateStatus(String token, int status, String orderNumber, String message) {
        int rows = orderQueueJPAMapper.updateStatusByToken(token, status, orderNumber, message);
        return rows > 0;
    }
}
