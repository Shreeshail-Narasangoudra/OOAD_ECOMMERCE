package com.ecommerce.controller;

import com.ecommerce.model.Cart;
import com.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.ecommerce.repository.UserRepository;

/**
 * Cart is CUSTOMER-only. Security is enforced at both the URL level (SecurityConfig)
 * and method level (@PreAuthorize).
 */
@Controller
@RequestMapping("/cart")
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    private Long resolveUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(u -> u.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
    }

    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = resolveUserId(userDetails);
        cartService.addToCart(userId, productId, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = resolveUserId(userDetails);
        cartService.removeFromCart(userId, productId);
        return "redirect:/cart";
    }

    @GetMapping
    public String viewCart(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = resolveUserId(userDetails);
        Cart cart = cartService.getCart(userId);
        model.addAttribute("cartItems", cart != null ? cart.getItems() : null);
        model.addAttribute("unitCount", cart != null
                ? cart.getItems().stream().mapToInt(i -> i.getQuantity()).sum()
                : 0);
        model.addAttribute("total", cart != null ? cart.getTotal() : 0);
        return "cart";
    }
}
