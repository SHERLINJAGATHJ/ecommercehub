package com.sherlin.ecommercehub.service;

import com.sherlin.ecommercehub.dto.AddCartItemRequest;
import com.sherlin.ecommercehub.dto.CartItemResponse;
import com.sherlin.ecommercehub.dto.CartResponse;
import com.sherlin.ecommercehub.dto.UpdateCartItemRequest;
import com.sherlin.ecommercehub.entity.Cart;
import com.sherlin.ecommercehub.entity.CartItem;
import com.sherlin.ecommercehub.entity.Product;
import com.sherlin.ecommercehub.entity.User;
import com.sherlin.ecommercehub.repository.CartItemRepository;
import com.sherlin.ecommercehub.repository.CartRepository;
import com.sherlin.ecommercehub.repository.ProductRepository;
import com.sherlin.ecommercehub.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, ProductRepository productRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public CartResponse addItem(Long userId, AddCartItemRequest request) {

        Cart cart = getOrCreateCart(userId);

        Product product = getAvailableProduct(request.productId());

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId()).orElse(null);

        int existingQuantity = item == null ? 0 : item.getQuantity();

        long newQuantity = (long) existingQuantity + request.quantity();

        if (newQuantity > product.getStockQuantity()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Requested quantity exceeds available stock");
        }

        if (item == null) {
            item = new CartItem(cart, product, (int) newQuantity);
        } else {
            item.setQuantity((int) newQuantity);
        }

        cartItemRepository.save(item);

        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse getCart(Long userId){
        Cart cart=getOrCreateCart(userId);
        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse updateItem(Long userId, Long productId, UpdateCartItemRequest request){
        Cart cart=getOrCreateCart(userId);

        CartItem item=cartItemRepository.findByCartIdAndProductId(cart.getId(),productId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found in cart"));

        Product product=getAvailableProduct(productId);

        if(request.quantity() > product.getStockQuantity()){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Requested quantity exceeds available stock");
        }

        item.setQuantity(request.quantity());
        cartItemRepository.save(item);

        return buildCartResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(Long userId,Long productId){

        Cart cart=getOrCreateCart(userId);

        CartItem item=cartItemRepository.findByCartIdAndProductId(cart.getId(),productId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found in cart"));

        cartItemRepository.delete(item);

        return buildCartResponse(cart);
    }

    @Transactional
    public void clearCart(Long userId){
        Cart cart=getOrCreateCart(userId);

        cartItemRepository.deleteByCartId(cart.getId());
    }

    private Cart getOrCreateCart(Long userId){
        return cartRepository.findByUserId(userId)
                .orElseGet(()->{
                    User user=userRepository.findById(userId)
                            .orElseThrow(()->new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found"
                            ));
                    return cartRepository.save(new Cart(user));
                });
    }

    private Product getAvailableProduct(Long productId){

        Product product=productRepository.findById(productId)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product not found"
                ));

        if(!Boolean.TRUE.equals(product.getActive())){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Product is inactive"
            );
        }
        return product;
    }

    private CartResponse buildCartResponse(Cart cart){

        List<CartItemResponse> items=cartItemRepository.findByCartId(cart.getId()).stream().map(item->{
            BigDecimal subtotal=item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));

            return new CartItemResponse(
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    item.getProduct().getPrice(),
                    item.getQuantity(),
                    subtotal
            );
        })
                .toList();

        int totalQuantity=items.stream()
                .mapToInt(CartItemResponse::quantity)
                .sum();

        BigDecimal totalAmount=items.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO,BigDecimal::add);

        return new CartResponse(cart.getId(),items,totalQuantity,totalAmount);
    }





}