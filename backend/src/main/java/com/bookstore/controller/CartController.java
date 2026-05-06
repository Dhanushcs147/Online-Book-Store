package com.bookstore.controller;

import com.bookstore.config.JwtUtil;
import com.bookstore.model.CartItem;
import com.bookstore.service.CartService;
import com.bookstore.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartService cartService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public CartController(CartService cartService, JwtUtil jwtUtil, UserRepository userRepository) {
        this.cartService = cartService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    /** GET /api/cart */
    @GetMapping
    public ResponseEntity<?> getCart(HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        List<CartItem> items = cartService.getCartItems(userId);
        BigDecimal total = items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ResponseEntity.ok(Map.of(
                "items", items,
                "total", total,
                "itemCount", items.stream().mapToInt(CartItem::getQuantity).sum()
        ));
    }

    /** POST /api/cart */
    @PostMapping
    public ResponseEntity<?> addToCart(@RequestBody AddToCartRequest body,
                                        HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();
        if (body.bookId == null) return badReq("bookId is required");

        try {
            cartService.addToCart(userId, body.bookId, body.quantity <= 0 ? 1 : body.quantity);
            int count = cartService.getCartCount(userId);
            return ResponseEntity.ok(Map.of("message", "Book added to cart", "cartCount", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /** DELETE /api/cart/{cartItemId} */
    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<?> removeFromCart(@PathVariable Long cartItemId,
                                             HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        cartService.removeFromCart(cartItemId);
        int count = cartService.getCartCount(userId);
        return ResponseEntity.ok(Map.of("message", "Item removed from cart", "cartCount", count));
    }

    /** PATCH /api/cart/{cartItemId} */
    @PatchMapping("/{cartItemId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long cartItemId,
                                             @RequestBody Map<String, Integer> body,
                                             HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        int quantity = body.getOrDefault("quantity", 1);
        cartService.updateQuantity(cartItemId, quantity);
        return ResponseEntity.ok(Map.of("message", "Quantity updated"));
    }

    // ── Helpers ──────────────────────────────────────────────────
    private Long extractUserId(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) return null;
        String token = header.substring(7);
        if (!jwtUtil.isTokenValid(token)) return null;
        
        Long userId = jwtUtil.extractUserId(token);
        if (userId == null) return null;
        
        // Verify user still exists in database
        if (userRepository.findById(userId).isEmpty()) {
            return null;
        }
        
        return userId;
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
    }

    private ResponseEntity<?> badReq(String msg) {
        return ResponseEntity.badRequest().body(Map.of("error", msg));
    }

    static class AddToCartRequest {
        public Long bookId;
        public int quantity = 1;
    }
}
