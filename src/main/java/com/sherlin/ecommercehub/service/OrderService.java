package com.sherlin.ecommercehub.service;

import com.sherlin.ecommercehub.dto.OrderItemResponse;
import com.sherlin.ecommercehub.dto.OrderResponse;
import com.sherlin.ecommercehub.entity.*;
import com.sherlin.ecommercehub.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository){

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponse placeOrder(Long userId){

        User user=userRepository.findById(userId)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,"User not found"
                ));

        Cart cart=cartRepository.findByUserId(userId)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"Cart not found"
                ));

        List<CartItem> cartItems=cartItemRepository.findByCartId(cart.getId());

        if(cartItems.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"Cart is empty"
            );
        }

        BigDecimal totalAmount=BigDecimal.ZERO;

        for(CartItem cartItem:cartItems){

            Product product=cartItem.getProduct();

            if(!Boolean.TRUE.equals(product.getActive())){
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,"Product is not available"
                );
            }

            if(cartItem.getQuantity()<=0 || product.getStockQuantity()<cartItem.getQuantity()){


                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Insufficient stock for"+product.getName());
            }



            BigDecimal subtotal=product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            totalAmount=totalAmount.add(subtotal);
        }

        Order order=new Order(user,totalAmount);

        order.setStatus(OrderStatus.PENDING_PAYMENT);

        Order savedOrder=orderRepository.save(order);

        List<OrderItem> orderItems=cartItems.stream()
                        .map(cartItem-> new OrderItem(savedOrder,
                                cartItem.getProduct(),
                                cartItem.getQuantity(),
                                cartItem.getProduct().getPrice()
                        )).toList();

        orderItemRepository.saveAll(orderItems);

        cartItemRepository.deleteByCartId(cart.getId());

        return buildOrderResponse(savedOrder);
    }

    @Transactional(readOnly=true)
    public List<OrderResponse> getMyOrders(Long userId){

        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::buildOrderResponse).toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long userId,Long orderId){

        Order order=orderRepository.findById(orderId)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,"Order not found"
                ));

        if(!order.getUser().getId().equals(userId)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,"Order not found"
            );
        }
        return buildOrderResponse(order);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId,OrderStatus newStatus){

        Order order=orderRepository.findById(orderId)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"
                ));

        OrderStatus currentStatus=order.getStatus();

        boolean validTransition=switch (currentStatus){
            case PENDING_PAYMENT -> false;
            case PLACED -> newStatus==OrderStatus.CONFIRMED;
            case CONFIRMED -> newStatus==OrderStatus.SHIPPED;
            case SHIPPED -> newStatus==OrderStatus.DELIVERED;
            case DELIVERED,CANCELLED -> false;
        };

        if(!validTransition){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,"Invalid order status transition"
            );
        }
        order.setStatus(newStatus);

        return buildOrderResponse(order);
    }

    private OrderResponse buildOrderResponse(Order order){

        List<OrderItemResponse> items=orderItemRepository
                .findByOrderId(order.getId())
                .stream()
                .map(item->new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getSubtotal()
                ))
                .toList();
        return new OrderResponse(order.getId(),order.getStatus(),order.getTotalAmount(),order.getCreatedAt(),items);
    }
}
