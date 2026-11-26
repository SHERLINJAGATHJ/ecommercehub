package com.sherlin.ecommercehub.payment;

import com.sherlin.ecommercehub.entity.PaymentMethod;

import java.math.BigDecimal;

public interface PaymentGateway {

    PaymentResult processPayment(BigDecimal amount, PaymentMethod paymentMethod);
}
