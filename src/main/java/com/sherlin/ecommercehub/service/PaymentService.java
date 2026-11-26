package com.sherlin.ecommercehub.service;

import com.sherlin.ecommercehub.dto.OrderResponse;
import com.sherlin.ecommercehub.dto.PaymentRequest;
import com.sherlin.ecommercehub.dto.PaymentResponse;
import com.sherlin.ecommercehub.entity.*;
import com.sherlin.ecommercehub.payment.PaymentGateway;
import com.sherlin.ecommercehub.payment.PaymentResult;
import com.sherlin.ecommercehub.repository.OrderItemRepository;
import com.sherlin.ecommercehub.repository.OrderRepository;
import com.sherlin.ecommercehub.repository.PaymentRepository;
import com.sherlin.ecommercehub.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final PaymentGateway paymentGateway;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public PaymentService(PaymentRepository paymentRepository,OrderRepository orderRepository,PaymentGateway paymentGateway,OrderItemRepository orderItemRepository,
                          ProductRepository productRepository){
        this.paymentRepository=paymentRepository;
        this.orderRepository=orderRepository;
        this.paymentGateway=paymentGateway;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public PaymentResponse makePayment(Long userId, PaymentRequest request){

        Order order=orderRepository.findByIdForUpdate(request.orderId())
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));

        if(!order.getUser().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found");
        }

        if(paymentRepository.existsByOrderIdAndStatus(order.getId(), PaymentStatus.SUCCESS)){

            throw new ResponseStatusException(HttpStatus.CONFLICT,"Order is already paid");
        }

        if(order.getStatus()!= OrderStatus.PENDING_PAYMENT){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Order is not awaiting payment");
        }

        List<OrderItem> orderItems=orderItemRepository.findByOrderId(order.getId())
                .stream()
                .sorted(Comparator.comparing(item->item.getProduct().getId()))
                .toList();

        if(orderItems.isEmpty()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Order has no items");
        }

        List<Product> lockedProducts=new ArrayList<>();

        for(OrderItem orderItem:orderItems){

            Product product=productRepository.findByIdForUpdate(orderItem.getProduct().getId())
                    .orElseThrow(()-> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,"Product not found"
                    ));

            if(!Boolean.TRUE.equals(product.getActive())){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"Product is not available"
                );
            }

            if(orderItem.getQuantity()<=0 || product.getStockQuantity()<orderItem.getQuantity()){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Insufficient stock for"+product.getName()
                );
            }
            lockedProducts.add(product);
        }

        Payment payment=new Payment(order,order.getTotalAmount(),request.paymentMethod());

        PaymentResult result=paymentGateway.processPayment(order.getTotalAmount(),request.paymentMethod());

        payment.setTransactionId(result.transactionId());

        if(result.success()){

            for(int i=0;i<orderItems.size();i++){

                Product product=lockedProducts.get(i);

                product.setStockQuantity(product.getStockQuantity()-orderItems.get(i).getQuantity());

            }
            payment.setStatus(PaymentStatus.SUCCESS);
            order.setStatus(OrderStatus.PLACED);
        }
        else{
            payment.setStatus(PaymentStatus.FAILED);
        }

        Payment savedPayment=paymentRepository.save(payment);

        return buildPaymentResponse(savedPayment);
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPaymentHistory(Long userId, Long orderId){

        Order order=orderRepository.findById(orderId)
                .orElseThrow(()->
                        new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found"));

        if(!order.getUser().getId().equals(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Order not found");
        }
        return paymentRepository.findByOrderIdOrderByCreatedAtDesc(orderId).stream().map(this::buildPaymentResponse).toList();

    }

    private PaymentResponse buildPaymentResponse(Payment payment){

        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getTransactionId(),
                payment.getCreatedAt()
        );
    }
}
