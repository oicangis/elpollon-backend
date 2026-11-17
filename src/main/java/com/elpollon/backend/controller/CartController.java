package com.elpollon.backend.controller;

import com.elpollon.backend.dto.cart.AddToCartRequest;
import com.elpollon.backend.dto.cart.CartResponse;
import com.elpollon.backend.dto.order.OrderResponse;
import com.elpollon.backend.security.UserPrincipal;
import com.elpollon.backend.service.CartService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse getCart(@AuthenticationPrincipal UserPrincipal user) {
        return cartService.getCart(user.getId());
    }

    @PostMapping("/items")
    public CartResponse addItem(@AuthenticationPrincipal UserPrincipal user,
                                @Valid @RequestBody AddToCartRequest req) {
        return cartService.addItem(user.getId(), req);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse removeItem(@AuthenticationPrincipal UserPrincipal user,
                                   @PathVariable Long itemId) {
        return cartService.removeItem(user.getId(), itemId);
    }

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(cartService.checkout(user.getId()));
    }
}