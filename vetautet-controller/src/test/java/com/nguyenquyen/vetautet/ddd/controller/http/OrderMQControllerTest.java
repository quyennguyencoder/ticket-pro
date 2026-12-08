package com.nguyenquyen.vetautet.ddd.controller.http;

import com.nguyenquyen.vetautet.ddd.application.service.order.OrderMQAppService;
import com.nguyenquyen.vetautet.ddd.controller.model.vo.ResultMessage;
import com.nguyenquyen.vetautet.ddd.domain.exception.AppException;
import com.nguyenquyen.vetautet.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.vetautet.ddd.domain.model.entity.OrderQueue;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderMQControllerTest {

    @Mock
    private OrderMQAppService orderMQAppService;

    @InjectMocks
    private OrderMQController controller;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void mockAuthenticatedUser(long userId) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "HS256")
                .claim("userId", userId)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    @Test
    void getOrderStatus_throwsUnauthorizedWhenNoUser() {
        AppException ex = assertThrows(AppException.class, () -> controller.getOrderStatus("tok-1"));
        assertEquals(ErrorCode.UNAUTHORIZED.getCode(), ex.getCode());
    }

    @Test
    void getOrderStatus_throwsForbiddenWhenOwnedByAnotherUser() {
        mockAuthenticatedUser(10L);
        OrderQueue queue = new OrderQueue().setToken("tok-1").setUserId(99);
        when(orderMQAppService.getOrderStatus("tok-1")).thenReturn(queue);

        AppException ex = assertThrows(AppException.class, () -> controller.getOrderStatus("tok-1"));
        assertEquals(ErrorCode.FORBIDDEN.getCode(), ex.getCode());
    }

    @Test
    void getOrderStatus_returnsQueueWhenOwnedByCurrentUser() {
        mockAuthenticatedUser(10L);
        OrderQueue queue = new OrderQueue().setToken("tok-1").setUserId(10).setStatus(1);
        when(orderMQAppService.getOrderStatus("tok-1")).thenReturn(queue);

        ResultMessage<OrderQueue> response = controller.getOrderStatus("tok-1");
        assertEquals("tok-1", response.getResult().getToken());
    }
}
