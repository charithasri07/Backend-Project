package com.tribalart.controller;

import com.tribalart.model.Cart;
import com.tribalart.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "http://localhost:5173")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/{customerId}")
    public ResponseEntity<Cart> getCart(@PathVariable Long customerId) {
        return ResponseEntity.ok(cartService.getCartByCustomerId(customerId));
    }

    @PostMapping("/{customerId}/add")
    public ResponseEntity<?> addToCart(@PathVariable Long customerId, @RequestBody Map<String, Object> body) {
        try {
            Long productId = Long.parseLong(body.get("productId").toString());
            int quantity = body.containsKey("quantity") ? Integer.parseInt(body.get("quantity").toString()) : 1;
            return ResponseEntity.ok(cartService.addToCart(customerId, productId, quantity));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{customerId}/remove/{productId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long customerId, @PathVariable Long productId) {
        try {
            return ResponseEntity.ok(cartService.removeFromCart(customerId, productId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{customerId}/update")
    public ResponseEntity<?> updateQuantity(@PathVariable Long customerId, @RequestBody Map<String, Object> body) {
        try {
            Long productId = Long.parseLong(body.get("productId").toString());
            int quantity = Integer.parseInt(body.get("quantity").toString());
            return ResponseEntity.ok(cartService.updateCartItemQuantity(customerId, productId, quantity));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{customerId}/clear")
    public ResponseEntity<?> clearCart(@PathVariable Long customerId) {
        cartService.clearCart(customerId);
        return ResponseEntity.ok(Map.of("message", "Cart cleared"));
    }
}
