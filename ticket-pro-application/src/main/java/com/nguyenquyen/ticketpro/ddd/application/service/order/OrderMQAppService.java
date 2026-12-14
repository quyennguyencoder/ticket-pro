package com.nguyenquyen.ticketpro.ddd.application.service.order;


import com.nguyenquyen.ticketpro.ddd.domain.model.entity.OrderQueue;

public interface OrderMQAppService {

    /**
     * Tiếp nhận đơn hàng qua Kafka (async), trả về token ngay lập tức.
     * @return OrderQueue với status=PENDING
     */
    OrderQueue placeOrderMQ(Long userId, Long ticketId, int quantity);

    /**
     * Kiểm tra trạng thái xử lý đơn hàng theo token.
     */
    OrderQueue getOrderStatus(String token);
}