package com.sherlin.ecommercehub.controller;

import com.sherlin.ecommercehub.dto.PaymentRequest;
import com.sherlin.ecommercehub.dto.PaymentResponse;
import com.sherlin.ecommercehub.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService){
        this.paymentService=paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> makePayment(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PaymentRequest request){

        Long userId=Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(paymentService.makePayment(userId,request));
    }

    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentHistory(@AuthenticationPrincipal Jwt jwt, @PathVariable Long orderId){

        Long userId=Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(paymentService.getPaymentHistory(userId,orderId));

    }

}
