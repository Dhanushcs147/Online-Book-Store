package com.bookstore.controller;

import com.bookstore.config.JwtUtil;
import com.bookstore.model.Order;
import com.bookstore.service.OrderService;
import com.bookstore.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService, JwtUtil jwtUtil, UserRepository userRepository) {
        this.orderService = orderService;
        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    /** POST /api/checkout */
    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody Map<String, String> shippingDetails,
                                       HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        try {
            Order order = orderService.checkout(userId, shippingDetails);
            return ResponseEntity.ok(Map.of(
                    "message", "Order placed successfully!",
                    "orderId", order.getId(),
                    "order", order
            ));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Checkout failed: " + e.getMessage()));
        }
    }

    /** GET /api/orders */
    @GetMapping
    public ResponseEntity<?> getMyOrders(HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        List<Order> orders = orderService.getOrdersByUser(userId);
        return ResponseEntity.ok(orders);
    }

    /** GET /api/orders/admin/all */
    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllOrdersForAdmin(HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        var user = userRepository.findById(userId).get();
        if (!"ADMIN".equals(user.getRole())) {
            return ResponseEntity.status(403).body(Map.of("error", "Admin access required"));
        }

        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    /** GET /api/orders/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<?> getOrder(@PathVariable Long id, HttpServletRequest req) {
        Long userId = extractUserId(req);
        if (userId == null) return unauthorized();

        return orderService.getOrderById(id)
                .<ResponseEntity<?>>map(o -> {
                    if (!o.getUserId().equals(userId))
                        return ResponseEntity.status(403).body(Map.of("error", "Access denied"));
                    return ResponseEntity.ok(o);
                })
                .orElse(ResponseEntity.status(404).body(Map.of("error", "Order not found")));
    }

    // ── Helpers ──────────────────────────────────────────────────
    private Long extractUserId(HttpServletRequest req) {
        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) return null;
        String token = header.substring(7);
        if (!jwtUtil.isTokenValid(token)) return null;
        
        Long userId = jwtUtil.extractUserId(token);
        if (userId == null) return null;
        
        if (userRepository.findById(userId).isEmpty()) {
            return null;
        }
        
        return userId;
    }

    private ResponseEntity<?> unauthorized() {
        return ResponseEntity.status(401).body(Map.of("error", "Authentication required"));
    }
}
