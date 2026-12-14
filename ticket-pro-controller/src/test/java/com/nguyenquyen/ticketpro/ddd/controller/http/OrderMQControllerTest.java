package com.nguyenquyen.ticketpro.ddd.controller.http;

import com.nguyenquyen.ticketpro.ddd.application.service.order.OrderMQAppService;
import com.nguyenquyen.ticketpro.ddd.controller.model.vo.ResultMessage;
import com.nguyenquyen.ticketpro.ddd.domain.exception.AppException;
import com.nguyenquyen.ticketpro.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.ticketpro.ddd.domain.model.entity.OrderQueue;
import com.nguyenquyen.ticketpro.ddd.infrastructure.security.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderMQControllerTest {

    @Mock
    private OrderMQAppService orderMQAppService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private OrderMQController controller;

    @Test
    void getOrderStatus_throwsUnauthorizedWhenNoUser() {
        when(currentUserService.requireCurrentUserId()).thenThrow(new AppException(ErrorCode.UNAUTHORIZED));

        AppException ex = assertThrows(AppException.class, () -> controller.getOrderStatus("tok-1"));
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), ex.getCode());
    }

    @Test
    void getOrderStatus_throwsForbiddenWhenOwnedByAnotherUser() {
        when(currentUserService.requireCurrentUserId()).thenReturn(10L);
        OrderQueue queue = new OrderQueue().setToken("tok-1").setUserId(99);
        when(orderMQAppService.getOrderStatus("tok-1")).thenReturn(queue);

        AppException ex = assertThrows(AppException.class, () -> controller.getOrderStatus("tok-1"));
        assertEquals(ErrorCode.FORBIDDEN.getCode(), ex.getCode());
    }

    @Test
    void getOrderStatus_returnsQueueWhenOwnedByCurrentUser() {
        when(currentUserService.requireCurrentUserId()).thenReturn(10L);
        OrderQueue queue = new OrderQueue().setToken("tok-1").setUserId(10).setStatus(1);
        when(orderMQAppService.getOrderStatus("tok-1")).thenReturn(queue);

        ResultMessage<OrderQueue> response = controller.getOrderStatus("tok-1");
        assertEquals("tok-1", response.getResult().getToken());
    }
}
