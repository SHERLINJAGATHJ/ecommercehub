package com.sherlin.ecommercehub.payment;

import com.sherlin.ecommercehub.entity.PaymentMethod;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

@Component
public class MockPaymentGateway implements PaymentGateway{

    @Override
    public PaymentResult processPayment(BigDecimal amount, PaymentMethod paymentMethod){

        if(amount==null || amount.compareTo(BigDecimal.ZERO)<=0){

            return new PaymentResult(false,null,"Invalid Payment amount");
        }

        String transactionId="MOCK-"+ UUID.randomUUID();
        return new PaymentResult(true,transactionId,"Payment Successful");
    }

}
