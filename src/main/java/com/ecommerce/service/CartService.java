package com.ecommerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;

@Service
public class CartService {
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private ProductRepository productRepository;
    @Autowired
    private UserRepository userRepository;

    public Cart getCart(Long userId) {
        Cart cart = cartRepository.findByUserUserId(userId).orElseGet(() -> {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) return null;
            Cart newCart = Cart.builder().user(user).build();
            return cartRepository.save(newCart);
        });

        if (cart != null && normalizeCartQuantitiesByStock(cart)) {
            cart = cartRepository.save(cart);
        }

        return cart;
    }

    public void addToCart(Long userId, Long productId, int quantity) {
        Cart cart = getCart(userId);
        Product product = productRepository.findById(productId).orElse(null);
        if (cart != null && product != null && quantity > 0) {
            int stock = product.getStock() != null ? product.getStock() : 0;
            if (stock <= 0) {
                return;
            }

            int existingQty = cart.getItems().stream()
                    .filter(i -> i != null && i.getProduct() != null
                            && i.getProduct().getProductId() != null
                            && i.getProduct().getProductId().equals(productId))
                    .map(CartItem::getQuantity)
                    .filter(q -> q != null && q > 0)
                    .findFirst()
                    .orElse(0);

            int remaining = stock - existingQty;
            if (remaining <= 0) {
                return;
            }

            int safeQuantityToAdd = Math.min(quantity, remaining);
            cart.addItem(product, safeQuantityToAdd);
            cartRepository.save(cart);
        }
    }

    public void removeFromCart(Long userId, Long productId) {
        Cart cart = getCart(userId);
        if (cart != null) {
            cart.removeItem(productId);
            cartRepository.save(cart);
        }
    }

    public void clearCart(Long userId) {
        Cart cart = getCart(userId);
        if (cart != null) {
            cart.clear();
            cartRepository.save(cart);
        }
    }

    private boolean normalizeCartQuantitiesByStock(Cart cart) {
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            return false;
        }

        boolean changed = false;
        var iterator = cart.getItems().iterator();
        while (iterator.hasNext()) {
            CartItem item = iterator.next();
            if (item == null || item.getProduct() == null) {
                iterator.remove();
                changed = true;
                continue;
            }

            int stock = item.getProduct().getStock() != null ? item.getProduct().getStock() : 0;
            int quantity = item.getQuantity() != null ? item.getQuantity() : 0;

            if (stock <= 0 || quantity <= 0) {
                iterator.remove();
                changed = true;
                continue;
            }

            if (quantity > stock) {
                item.setQuantity(stock);
                changed = true;
            }
        }

        return changed;
    }
}