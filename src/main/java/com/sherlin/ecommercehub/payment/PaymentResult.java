package com.sherlin.ecommercehub.payment;

public record PaymentResult(
        boolean success,
        String transactionId,
        String message){

}
