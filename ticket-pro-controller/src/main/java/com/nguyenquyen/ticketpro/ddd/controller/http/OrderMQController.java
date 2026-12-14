package com.nguyenquyen.ticketpro.ddd.controller.http;


import com.nguyenquyen.ticketpro.ddd.application.model.response.PlaceOrderResponse;
import com.nguyenquyen.ticketpro.ddd.application.service.order.OrderMQAppService;
import com.nguyenquyen.ticketpro.ddd.controller.dto.PlaceOrderMQRequest;
import com.nguyenquyen.ticketpro.ddd.controller.model.enums.ResultUtil;
import com.nguyenquyen.ticketpro.ddd.controller.model.vo.ResultMessage;
import com.nguyenquyen.ticketpro.ddd.domain.exception.AppException;
import com.nguyenquyen.ticketpro.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.ticketpro.ddd.domain.model.entity.OrderQueue;
import com.nguyenquyen.ticketpro.ddd.infrastructure.security.CurrentUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order/async")
@Slf4j
@RequiredArgsConstructor
@PreAuthorize("hasRole('ROLE_USER')")
public class OrderMQController {

    private final OrderMQAppService orderMQAppService;
    private final CurrentUserService currentUserService;

    /**
     * Async order via Kafka. Returns PlaceOrderResponse (same format as /order/sync).
     * success=true  → queued, placeOrderTaskId=token
     * success=false → OOS or error, code=OUT_OF_STOCK / ...
     * Compare: k6 run flash-sale.js -e ENDPOINT=/api/v1/order/sync
     */
    @PostMapping
    public ResultMessage<PlaceOrderResponse> placeOrderMQ(@Valid @RequestBody PlaceOrderMQRequest request) {
        Long userId = currentUserService.requireCurrentUserId();
        log.info("OrderMQController:->placeOrderMQ | userId={} ticketId={} qty={}", userId, request.getTicketId(), request.getQuantity());
        OrderQueue queue = orderMQAppService.placeOrderMQ(userId, request.getTicketId(), request.getQuantity());
        return ResultUtil.data(PlaceOrderResponse.success(queue.getToken()));
    }

    /**
     * Poll order processing status by token.
     */
    @GetMapping("/status/{token}")
    public ResultMessage<OrderQueue> getOrderStatus(@PathVariable("token") String token) {
        Long userId = currentUserService.requireCurrentUserId();
        log.info("OrderMQController:->getOrderStatus | userId={} token={}", userId, token);
        OrderQueue queue = orderMQAppService.getOrderStatus(token);
        if (queue == null) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }
        if (queue.getUserId() != userId.intValue()) {
            log.warn("IDOR attempt! User {} tried to view order queue token {}", userId, token);
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        return ResultUtil.data(queue);
    }
}