package com.nguyenquyen.vetautet.ddd.controller.http;

import com.nguyenquyen.vetautet.ddd.application.model.PagedOrdersDTO;
import com.nguyenquyen.vetautet.ddd.application.model.OrderDTO;
import com.nguyenquyen.vetautet.ddd.application.model.response.PlaceOrderResponse;
import com.nguyenquyen.vetautet.ddd.application.service.order.OrderAppService;
import com.nguyenquyen.vetautet.ddd.controller.dto.CreateBookingRequest;
import com.nguyenquyen.vetautet.ddd.controller.model.enums.ResultUtil;
import com.nguyenquyen.vetautet.ddd.controller.model.vo.ResultMessage;
import com.nguyenquyen.vetautet.ddd.domain.exception.AppException;
import com.nguyenquyen.vetautet.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.vetautet.ddd.infrastructure.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/order")
@Slf4j
@Validated
@RequiredArgsConstructor
@PreAuthorize("hasRole('ROLE_USER')")
public class OrderController {

    private final OrderAppService orderAppService;

    @PostMapping("/sync")
    public ResultMessage<PlaceOrderResponse> placeOrderSync(@Valid @RequestBody CreateBookingRequest request) {
        Long userId = requireCurrentUserId();
        log.info("Controller:->placeOrderSync | userId={}, ticketId={}, quantity={}", userId, request.getTicketId(), request.getQuantity());
        PlaceOrderResponse response = orderAppService.placeOrderSync(userId, request.getTicketId(), request.getQuantity());
        return ResultUtil.data(response);
    }

    // V1 — load toàn bộ đơn hàng của user (không phân trang, dùng để so sánh)
    @GetMapping("/list")
    public ResultMessage<List<OrderDTO>> getListOrderByUser(
            @RequestParam("ntable") @Pattern(regexp = "^\\d{6}$", message = "ntable phải có định dạng yyyyMM") String ntable
    ) {
        Long userId = requireCurrentUserId();
        log.info("Controller:->getListOrderByUser [V1] | userId={} ntable={}", userId, ntable);
        return ResultUtil.data(orderAppService.findAll(ntable, userId));
    }

    // V2 — cursor-based pagination (50 đơn/trang, O(1) dù có 10M rows)
    @GetMapping("/list/page")
    public ResultMessage<PagedOrdersDTO> getListOrderByUserPaged(
            @RequestParam("ntable") @Pattern(regexp = "^\\d{6}$", message = "ntable phải có định dạng yyyyMM") String ntable,
            @RequestParam(value = "cursor", defaultValue = "0") @Min(0) long cursor,
            @RequestParam(value = "limit", defaultValue = "50") @Min(1) @Max(100) int limit
    ) {
        Long userId = requireCurrentUserId();
        log.info("Controller:->getListOrderByUserPaged [V2] | userId={} ntable={} cursor={} limit={}", userId, ntable, cursor, limit);
        return ResultUtil.data(orderAppService.findPage(ntable, userId, cursor, limit));
    }

    // get orderItem
    @GetMapping("/{orderNumber}")
    public ResultMessage<OrderDTO> getOrderByUser(
            @PathVariable("orderNumber") String orderNumber
    ) {
        Long userId = requireCurrentUserId();
        OrderDTO order = orderAppService.findByOrderNumber(orderNumber);

        if (order == null) {
            throw new AppException(ErrorCode.NOT_FOUND);
        }

        // Chặn không cho user xem đơn của người khác (IDOR)
        if (!order.getUserId().equals(userId.intValue())) {
            log.warn("IDOR attempt! User {} tried to view order {} belonging to user {}", userId, orderNumber, order.getUserId());
            throw new AppException(ErrorCode.FORBIDDEN);
        }

        return ResultUtil.data(order);
    }

    @PutMapping("/{orderNumber}/cancel")
    public ResultMessage<Boolean> cancelOrder(
            @PathVariable("orderNumber") String orderNumber
    ) {
        Long userId = requireCurrentUserId();
        log.info("Controller:->cancelOrder | userId: {}, orderNumber: {}", userId, orderNumber);
        boolean result = orderAppService.cancelOrder(userId, orderNumber);
        return ResultUtil.data(result);
    }

    private Long requireCurrentUserId() {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return userId;
    }
}
