package com.sherlin.ecommercehub.dto;

import com.sherlin.ecommercehub.entity.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(

        @NotNull
        Long orderId,

        @NotNull
        PaymentMethod paymentMethod
) {
}
