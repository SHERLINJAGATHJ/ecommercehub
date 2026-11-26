package com.sherlin.ecommercehub.dto;

import com.sherlin.ecommercehub.entity.PaymentMethod;
import com.sherlin.ecommercehub.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(

        Long paymentId,
        Long orderId,
        BigDecimal amount,
        PaymentMethod paymentMethod,
        PaymentStatus status,
        String transactionId,
        LocalDateTime createdAt

){
}
