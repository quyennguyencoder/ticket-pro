package com.nguyenquyen.ticketpro.ddd.domain.service.impl;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.Order;
import com.nguyenquyen.ticketpro.ddd.domain.repository.OrderRepository;
import com.nguyenquyen.ticketpro.ddd.domain.service.OrderDomainService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
@RequiredArgsConstructor
public class OrderDomainServiceImpl implements OrderDomainService {
    private final OrderRepository orderRepository;

    @Override
    public void insertOrder(String yearMonth, Order order) {
        orderRepository.insertOrder(yearMonth, order);
    }

    @Override
    public List<Object[]> findAll(String yearMonth, Long userId) {
        return orderRepository.findAll(yearMonth, userId);
    }

    @Override
    public Object[] findByOrderNumber(String yearMonth, String orderNumber) {
        return orderRepository.findByOrderNumber(yearMonth, orderNumber);//new Object[0];
    }

    @Override
    public List<Object[]> findByDateRange(String yearMonth, LocalDateTime startDate, LocalDateTime endDate) {
        return orderRepository.findByDateRange(yearMonth, startDate, endDate);
    }

    @Override
    public boolean updateOrderStatus(String yearMonth, String orderNumber, Integer status) {
        return orderRepository.updateOrderStatus(yearMonth, orderNumber, status);
    }

    @Override
    public List<Object[]> findPage(String yearMonth, Long userId, long lastId, int limit) {
        return orderRepository.findPage(yearMonth, userId, lastId, limit);
    }
}
