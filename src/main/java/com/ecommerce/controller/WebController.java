package com.ecommerce.controller;

import java.util.List;

import com.ecommerce.model.Cart;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.ecommerce.model.Product;
import com.ecommerce.service.ProductService;

@Controller
public class WebController {

    @Autowired private ProductService productService;
    @Autowired private CartService cartService;
    @Autowired private UserRepository userRepository;

    private void addCartCount(Model model, UserDetails userDetails) {
        if (userDetails != null) {
            try {
                userRepository.findByEmail(userDetails.getUsername()).ifPresent(u -> {
                    Cart cart = cartService.getCart(u.getUserId());
                    int count = cart == null ? 0 : cart.getItems().stream().mapToInt(i -> i.getQuantity()).sum();
                    model.addAttribute("cartCount", count);
                });
            } catch (Exception ignored) {}
        }
    }

    @GetMapping({"/", "/home"})
    public String home(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        model.addAttribute("products", productService.getAll());
        addCartCount(model, userDetails);
        return "index";
    }

    @GetMapping("/login")
    public String login(Authentication authentication) {
        if (authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/";
        }
        return "login";
    }

    @GetMapping("/product/{id}")
    public String productDetails(@PathVariable Long id, Model model,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        Product product = productService.getAll().stream()
                .filter(p -> p.getProductId().equals(id))
                .findFirst().orElse(null);
        model.addAttribute("product", product);
        addCartCount(model, userDetails);
        return "product";
    }

    @GetMapping("/success")
    public String success() { return "success"; }
}
