package com.nguyenquyen.ticketpro.ddd.controller.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreatePaymentRequest {
    @NotBlank(message = "Order number is required")
    private String orderNumber;

    private String method = "VNPAY";
}
