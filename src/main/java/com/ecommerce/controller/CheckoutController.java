package com.ecommerce.controller;

import com.ecommerce.model.Cart;
import com.ecommerce.model.CartItem;
import com.ecommerce.model.Product;
import com.ecommerce.model.Order;
import com.ecommerce.model.OrderItem;
import com.ecommerce.model.User;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.CartService;
import com.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@PreAuthorize("hasRole('CUSTOMER')")
public class CheckoutController {
    @Autowired
    private CartService cartService;

    @Autowired
    private ProductService productService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    private Long resolveUserId(UserDetails userDetails) {
        return userRepository.findByEmail(userDetails.getUsername())
                .map(u -> u.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
    }

    @GetMapping("/checkout")
    public String checkout(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Cart cart = cartService.getCart(resolveUserId(userDetails));
        model.addAttribute("cartItems", cart != null ? cart.getItems() : null);
        model.addAttribute("total", cart != null ? cart.getTotal() : 0);
        return "checkout";
    }

    @PostMapping("/checkout")
    public String processCheckout(@RequestParam String name,
                                  @RequestParam String address,
                                  @RequestParam String paymentMethod,
                                  @AuthenticationPrincipal UserDetails userDetails,
                                  Model model) {
        Long userId = resolveUserId(userDetails);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userDetails.getUsername()));
        Cart cart = cartService.getCart(userId);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        Order order = Order.builder()
                .user(user)
                .shippingAddress(address)
                .status(Order.OrderStatus.ORDER_CONFIRMED)
                .build();

        if (cart != null && cart.getItems() != null) {
            for (CartItem item : cart.getItems()) {
                Product product = item.getProduct();
                if (product != null && product.getProductId() != null && item.getQuantity() != null) {
                    productService.reduceStock(product.getProductId(), item.getQuantity());

                    OrderItem orderItem = OrderItem.builder()
                            .order(order)
                            .product(product)
                            .quantity(item.getQuantity())
                            .unitPrice(product.getPrice())
                            .build();
                    order.getItems().add(orderItem);
                }
            }
        }
        order.setTotalAmount(order.calculateTotal());
        orderRepository.save(order);
        cartService.clearCart(resolveUserId(userDetails));
        return "redirect:/success";
    }
}