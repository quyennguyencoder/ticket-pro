package com.nguyenquyen.vetautet.ddd.controller.http;


import com.nguyenquyen.vetautet.ddd.application.service.payment.PaymentAppService;
import com.nguyenquyen.vetautet.ddd.controller.dto.CreatePaymentRequest;
import com.nguyenquyen.vetautet.ddd.controller.model.enums.ResultUtil;
import com.nguyenquyen.vetautet.ddd.controller.model.vo.ResultMessage;
import com.nguyenquyen.vetautet.ddd.domain.exception.AppException;
import com.nguyenquyen.vetautet.ddd.domain.exception.ErrorCode;
import com.nguyenquyen.vetautet.ddd.infrastructure.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.UnsupportedEncodingException;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/payment")
@Slf4j
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentAppService paymentAppService;

    // 1. Tạo thanh toán
    @PostMapping
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResultMessage<String> paymentOrder(
            @Valid @RequestBody CreatePaymentRequest body,
            HttpServletRequest request
    ) throws UnsupportedEncodingException {
        Long userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String ip = request.getHeader("X-Forwarded-For");
        String clientIp = (ip != null && !ip.isEmpty()) ? ip.split(",")[0].trim() : request.getRemoteAddr();
        if ("0:0:0:0:0:0:0:1".equals(clientIp)) {
            clientIp = "127.0.0.1";
        }
        String method = (body.getMethod() != null && !body.getMethod().isBlank()) ? body.getMethod() : "VNPAY";
        log.info("Controller:->paymentOrder | userId={}, orderNumber={}, method={}, clientIp={}", userId, body.getOrderNumber(), method, clientIp);
        String redirectUrl = paymentAppService.paymentOrder(userId, body.getOrderNumber(), method, clientIp);
        return ResultUtil.data(redirectUrl);
    }

    // 3. Webhook IPN
    @GetMapping("/vnpay/ipn")
    public Map<String, String> vnpayIpn(HttpServletRequest request) {
        Map<String, String> fields = new HashMap<>();
        for (Enumeration<String> params = request.getParameterNames(); params.hasMoreElements();) {
            String fieldName = params.nextElement();
            String fieldValue = request.getParameter(fieldName);
            if (fieldValue != null && fieldValue.length() > 0) {
                fields.put(fieldName, fieldValue);
            }
        }
        return paymentAppService.handleVnPayIpn(fields);
    }
}
