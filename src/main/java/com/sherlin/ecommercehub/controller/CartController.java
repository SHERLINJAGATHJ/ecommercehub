package com.sherlin.ecommercehub.controller;

import com.sherlin.ecommercehub.dto.AddCartItemRequest;
import com.sherlin.ecommercehub.dto.CartResponse;
import com.sherlin.ecommercehub.dto.UpdateCartItemRequest;
import com.sherlin.ecommercehub.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService){
        this.cartService=cartService;
    }

    @PostMapping("/items")
    public ResponseEntity<CartResponse> addItem(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody AddCartItemRequest request){

        Long userId=Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(cartService.addItem(userId,request));
    }


    @GetMapping
    public ResponseEntity<CartResponse> getCart(@AuthenticationPrincipal Jwt jwt){

        Long userId=Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(cartService.getCart(userId));

    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateItem(@AuthenticationPrincipal Jwt jwt, @PathVariable Long productId, @Valid @RequestBody UpdateCartItemRequest request){

        Long userId=Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(cartService.updateItem(userId,productId,request));

    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeItem(@AuthenticationPrincipal Jwt jwt,@PathVariable Long productId){

        Long userId=Long.valueOf(jwt.getSubject());

        return ResponseEntity.ok(cartService.removeItem(userId,productId));
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal Jwt jwt){

        Long userId=Long.valueOf(jwt.getSubject());

        cartService.clearCart(userId);

        return ResponseEntity.noContent().build();
    }
}
