package com.nguyenquyen.ticketpro.ddd.application.mq;

import com.nguyenquyen.ticketpro.ddd.application.service.order.OrderAppService;
import com.nguyenquyen.ticketpro.ddd.infrastructure.mq.CancelOrderMQMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class KafkaCancelOrderConsumer {

    private final OrderAppService orderAppService;

    @KafkaListener(topics = "order-cancel-topic", groupId = "cancel-consumer-group")
    public void processCancel(CancelOrderMQMessage message) {
        log.info("Nhận lệnh hủy từ Kafka cho đơn: {}", message.getOrderNumber());
        // Gọi hàm hủy đơn hàng ở tầng Service (Xem mảnh ghép 4)
        orderAppService.systemCancelOrder(message.getOrderNumber(), message.getYearMonth());
    }
}