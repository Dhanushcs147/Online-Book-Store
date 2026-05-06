package com.bookstore.service;

import com.bookstore.model.CartItem;
import com.bookstore.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public List<CartItem> getCartItems(Long userId) {
        return cartRepository.findItemsByUserId(userId);
    }

    public void addToCart(Long userId, Long bookId, int quantity) {
        Long cartId = cartRepository.getOrCreateCart(userId);
        cartRepository.addItem(cartId, bookId, quantity <= 0 ? 1 : quantity);
    }

    public void removeFromCart(Long cartItemId) {
        cartRepository.removeItem(cartItemId);
    }

    public void updateQuantity(Long cartItemId, int quantity) {
        if (quantity <= 0) {
            cartRepository.removeItem(cartItemId);
        } else {
            cartRepository.updateQuantity(cartItemId, quantity);
        }
    }

    public void clearCart(Long userId) {
        cartRepository.clearCart(userId);
    }

    public int getCartCount(Long userId) {
        return cartRepository.getCartItemCount(userId);
    }

    public BigDecimal getCartTotal(Long userId) {
        return cartRepository.findItemsByUserId(userId).stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
