package com.bookstore.service;

import com.bookstore.model.CartItem;
import com.bookstore.model.Order;
import com.bookstore.model.OrderItem;
import com.bookstore.repository.CartRepository;
import com.bookstore.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
    }

    public Order checkout(Long userId, Map<String, String> shippingDetails) {
        List<CartItem> cartItems = cartRepository.findItemsByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        BigDecimal total = cartItems.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("CONFIRMED");
        order.setShippingName(shippingDetails.getOrDefault("name", ""));
        order.setShippingEmail(shippingDetails.getOrDefault("email", ""));
        order.setShippingPhone(shippingDetails.getOrDefault("phone", ""));
        order.setShippingAddress(shippingDetails.getOrDefault("address", ""));
        order.setPaymentMethod(shippingDetails.getOrDefault("paymentMethod", "CASH_ON_DELIVERY"));

        orderRepository.save(order);

        // Persist each cart item as order item
        for (CartItem ci : cartItems) {
            orderRepository.saveOrderItem(order.getId(), ci.getBookId(),
                    ci.getQuantity(), ci.getBookPrice());
        }

        // Clear the cart
        cartRepository.clearCart(userId);

        // Attach items to response
        order.setItems(orderRepository.findItemsByOrderId(order.getId()));
        return order;
    }

    public List<Order> getOrdersByUser(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);
        for (Order o : orders) {
            o.setItems(orderRepository.findItemsByOrderId(o.getId()));
        }
        return orders;
    }

    public List<Order> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        for (Order o : orders) {
            o.setItems(orderRepository.findItemsByOrderId(o.getId()));
        }
        return orders;
    }

    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId).map(o -> {
            o.setItems(orderRepository.findItemsByOrderId(o.getId()));
            return o;
        });
    }
}
