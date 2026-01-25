package com.glowlab.backend.controller;

import com.glowlab.backend.dto.request.AddToCartRequest;
import com.glowlab.backend.dto.request.CheckoutRequest;
import com.glowlab.backend.dto.request.UpdateCartRequest;
import com.glowlab.backend.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // Xem giỏ hàng
    @GetMapping
    public ResponseEntity<?> getMyCart() {
        return ResponseEntity.ok(cartService.getMyCart());
    }

    // Thêm vào giỏ
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody AddToCartRequest request) {
        return ResponseEntity.ok(cartService.addToCart(request));
    }

    // Thanh toán
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody CheckoutRequest request) {
        return ResponseEntity.ok(cartService.checkout(request));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable UUID productId) {
        return ResponseEntity.ok(cartService.removeFromCart(productId));
    }

    // Cập nhật số lượng
    @PutMapping("/update")
    public ResponseEntity<?> updateCartItemQuantity(@RequestBody UpdateCartRequest request) {
        return ResponseEntity.ok(cartService.updateCartItemQuantity(request));
    }
}