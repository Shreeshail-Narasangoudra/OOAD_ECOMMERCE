package com.ecommerce.controller;

import com.ecommerce.model.PhysicalProduct;
import com.ecommerce.model.User;
import com.ecommerce.repository.CartRepository;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.PaymentRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
public class AdminController {

    @Autowired private ProductService productService;
    @Autowired private UserRepository userRepository;
    @Autowired private CartRepository cartRepository;
    @Autowired private OrderRepository orderRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @GetMapping
    public String adminPage(Model model, Authentication authentication) {
        model.addAttribute("products", productService.getAll());
        model.addAttribute("users", userRepository.findAll().stream()
                .filter(user -> user != null && user.getRole() != null)
                .filter(user -> user.getEmail() != null && !user.getEmail().isBlank())
                .map(user -> {
                    if (user.getName() == null || user.getName().isBlank()) {
                        user.setName(user.getEmail());
                    }
                    return user;
                })
                .toList());
        model.addAttribute("roles", User.Role.values());
        model.addAttribute("adminCount", userRepository.countByRole(User.Role.ADMIN));
        model.addAttribute("managerCount", userRepository.countByRole(User.Role.MANAGER));
        model.addAttribute("currentUserEmail", authentication != null && authentication.getName() != null
                ? authentication.getName().trim().toLowerCase()
                : "");
        return "admin";
    }

    @PostMapping("/add")
    public String addProduct(@RequestParam String name,
                             @RequestParam String description,
                             @RequestParam Double price,
                             @RequestParam Integer stock,
                             @RequestParam(required = false, defaultValue = "0") Double weightKg,
                             @RequestParam(required = false, defaultValue = "") String dimensions,
                             @RequestParam(required = false, defaultValue = "") String imageUrl,
                             RedirectAttributes ra) {
        if (name == null || name.trim().isEmpty() || price == null || stock == null || price < 0 || stock < 0) {
            ra.addFlashAttribute("errorMsg", "Please provide valid product details.");
            return "redirect:/admin";
        }
        try {
            PhysicalProduct p = new PhysicalProduct();
            p.setName(name.trim());
            p.setDescription(description != null ? description.trim() : "");
            p.setPrice(price);
            p.setStock(stock);
            p.setWeightKg(weightKg);
            p.setDimensions(dimensions != null ? dimensions.trim() : "");
            p.setImageUrl(imageUrl != null ? imageUrl.trim() : "");
            productService.save(p);
            ra.addFlashAttribute("successMsg", "Product \"" + name.trim() + "\" added successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMsg", "Unable to add product right now. Check the form values and try again.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes ra) {
        productService.getById(id).ifPresent(p -> {
            ra.addFlashAttribute("successMsg", "Product \"" + p.getName() + "\" deleted.");
        });
        if (!productService.exists(id)) {
            ra.addFlashAttribute("errorMsg", "Product not found.");
            return "redirect:/admin";
        }
        productService.delete(id);
        return "redirect:/admin";
    }

    @PostMapping("/edit/{id}")
    public String editProduct(@PathVariable Long id,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam Double price,
                              @RequestParam Integer stock,
                              @RequestParam(required = false, defaultValue = "0") Double weightKg,
                              @RequestParam(required = false, defaultValue = "") String dimensions,
                              @RequestParam(required = false, defaultValue = "") String imageUrl,
                              RedirectAttributes ra) {
        if (name == null || name.trim().isEmpty() || price == null || stock == null || price < 0 || stock < 0) {
            ra.addFlashAttribute("errorMsg", "Please provide valid product details.");
            return "redirect:/admin";
        }
        if (!productService.exists(id)) {
            ra.addFlashAttribute("errorMsg", "Product not found.");
            return "redirect:/admin";
        }
        try {
            productService.getById(id).ifPresent(p -> {
                p.setName(name.trim());
                p.setDescription(description != null ? description.trim() : "");
                p.setPrice(price);
                p.setStock(stock);
                p.setImageUrl(imageUrl != null ? imageUrl.trim() : "");
                if (p instanceof PhysicalProduct pp) {
                    pp.setWeightKg(weightKg);
                    pp.setDimensions(dimensions != null ? dimensions.trim() : "");
                }
                productService.save(p);
            });
            ra.addFlashAttribute("successMsg", "Product updated successfully.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMsg", "Unable to update product. Please try again.");
        }
        return "redirect:/admin";
    }

    @PostMapping("/users/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String addUser(@RequestParam String name,
                          @RequestParam String email,
                          @RequestParam String password,
                          @RequestParam(defaultValue = "CUSTOMER") String role,
                          RedirectAttributes ra) {
        String normalizedName = name == null ? "" : name.trim();
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();

        if (normalizedName.isEmpty() || normalizedEmail.isEmpty() || password == null || password.length() < 6) {
            ra.addFlashAttribute("errorMsg", "Please provide valid user details. Password must be at least 6 characters.");
            return "redirect:/admin";
        }

        if (userRepository.findByEmailIgnoreCase(normalizedEmail).isPresent()) {
            ra.addFlashAttribute("errorMsg", "A user with this email already exists.");
            return "redirect:/admin";
        }

        User.Role resolvedRole;
        try {
            resolvedRole = User.Role.valueOf(role.trim().toUpperCase());
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMsg", "Invalid role selected.");
            return "redirect:/admin";
        }

        User user = User.builder()
                .name(normalizedName)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(password))
                .role(resolvedRole)
                .build();

        userRepository.save(user);
        ra.addFlashAttribute("successMsg", "User \"" + normalizedName + "\" added successfully.");
        return "redirect:/admin";
    }

    @PostMapping("/users/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public String deleteUser(@PathVariable Long id,
                             Authentication authentication,
                             RedirectAttributes ra) {
        var maybeUser = userRepository.findById(id);
        if (maybeUser.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "User not found.");
            return "redirect:/admin";
        }

        User user = maybeUser.get();
        String currentEmail = authentication != null ? authentication.getName() : "";

        if (user.getEmail() != null && user.getEmail().equalsIgnoreCase(currentEmail)) {
            ra.addFlashAttribute("errorMsg", "You cannot delete your own account.");
            return "redirect:/admin";
        }

        if (user.getRole() == User.Role.ADMIN) {
            long adminCount = userRepository.countByRole(User.Role.ADMIN);
            if (adminCount <= 1) {
                ra.addFlashAttribute("errorMsg", "Cannot delete the last admin account.");
                return "redirect:/admin";
            }
        }

        if (user.getRole() == User.Role.MANAGER) {
            long managerCount = userRepository.countByRole(User.Role.MANAGER);
            if (managerCount <= 1) {
                ra.addFlashAttribute("errorMsg", "Cannot delete the last manager account.");
                return "redirect:/admin";
            }
        }

        try {
            cartRepository.findByUserUserId(user.getUserId()).ifPresent(cartRepository::delete);

            orderRepository.findByUserUserId(user.getUserId()).forEach(order -> {
                paymentRepository.findByOrderOrderId(order.getOrderId()).ifPresent(paymentRepository::delete);
                orderRepository.delete(order);
            });

            userRepository.delete(user);
            ra.addFlashAttribute("successMsg", "User \"" + user.getNameSafe() + "\" deleted.");
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMsg", "Unable to delete user because related data exists.");
        }
        return "redirect:/admin";
    }
}