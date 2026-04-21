package com.ecommerce.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.ecommerce.model.Product;
import com.ecommerce.model.PhysicalProduct;
import com.ecommerce.model.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.service.ProductService;

import java.util.Optional;

@Configuration
public class DataLoader {

    private Optional<User> findExistingUser(UserRepository userRepository, String email, String name) {
        return userRepository.findByEmailIgnoreCase(email)
                .or(() -> userRepository.findByNameIgnoreCase(name));
    }

    private void seedPhysicalProductIfMissing(ProductService productService,
                                              String name,
                                              double price,
                                              int stock,
                                              String description,
                                              double weightKg,
                                              String dimensions,
                                              String imageUrl) {
        Optional<Product> existing = productService.getAll().stream()
            .filter(p -> name.equalsIgnoreCase(p.getName()))
            .findFirst();

        if (existing.isPresent()) {
            Product product = existing.get();
            product.setPrice(price);
            product.setStock(stock);
            product.setDescription(description);
            product.setImageUrl(imageUrl);

            if (product instanceof PhysicalProduct physical) {
            physical.setWeightKg(weightKg);
            physical.setDimensions(dimensions);
            }

            productService.save(product);
            return;
        }

        PhysicalProduct product = new PhysicalProduct();
        product.setName(name);
        product.setPrice(price);
        product.setStock(stock);
        product.setDescription(description);
        product.setWeightKg(weightKg);
        product.setDimensions(dimensions);
        product.setImageUrl(imageUrl);
        productService.save(product);
    }

    @Bean
    CommandLineRunner loadData(ProductService productService,
                               UserRepository userRepository,
                               PasswordEncoder encoder) {
        return args -> {
            userRepository.findByEmail("alice").ifPresent(userRepository::delete);
            userRepository.findByEmail("bob").ifPresent(userRepository::delete);
            userRepository.findByEmail("carol").ifPresent(userRepository::delete);
            userRepository.findByEmail("dave").ifPresent(userRepository::delete);

                    seedPhysicalProductIfMissing(
                    productService,
                    "Laptop",
                    50000.0,
                    5,
                    "High-performance gaming laptop with 16GB RAM, 1TB SSD, NVIDIA RTX graphics.",
                    2.5,
                    "35cm x 24cm x 2cm",
                    "/images/laptop.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "Phone",
                    20000.0,
                    10,
                    "Latest 5G smartphone with AMOLED display, 128GB storage, 48MP camera.",
                    0.18,
                    "15cm x 7cm x 0.8cm",
                    "/images/phone.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "Wireless Headphones",
                    3999.0,
                    25,
                    "Bluetooth over-ear headphones with active noise cancellation and 30-hour battery life.",
                    0.26,
                    "19cm x 17cm x 8cm",
                    "/images/headphones.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "Mechanical Keyboard",
                    5499.0,
                    18,
                    "RGB mechanical keyboard with hot-swappable switches and compact 75% layout.",
                    0.9,
                    "32cm x 14cm x 4cm",
                    "/images/keyboard.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "Gaming Mouse",
                    2499.0,
                    30,
                    "Ergonomic gaming mouse with adjustable DPI and customizable side buttons.",
                    0.11,
                    "12cm x 7cm x 4cm",
                    "/images/mouse.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "Smart Watch",
                    8999.0,
                    20,
                    "Water-resistant smartwatch with heart rate tracking, GPS, and 7-day battery.",
                    0.05,
                    "4.5cm x 4cm x 1cm",
                    "/images/smartwatch.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "Portable SSD 1TB",
                    7499.0,
                    16,
                    "High-speed USB-C external SSD with durable metal casing and shock resistance.",
                    0.07,
                    "10cm x 5cm x 1cm",
                    "/images/ssd.svg");

                    seedPhysicalProductIfMissing(
                    productService,
                    "27-inch Monitor",
                    15999.0,
                    12,
                    "27-inch IPS monitor with QHD resolution, 144Hz refresh rate, and slim bezels.",
                    4.8,
                    "61cm x 36cm x 5cm",
                    "/images/monitor.svg");

            Optional<User> existingAdmin = findExistingUser(userRepository, "admin@shoplite.local", "admin");
            if (existingAdmin.isPresent()) {
                User admin = existingAdmin.get();
                admin.setName("admin");
                admin.setRole(User.Role.ADMIN);
                admin.setPassword(encoder.encode("admin123"));
                userRepository.save(admin);
            } else {
                userRepository.save(User.builder()
                        .name("admin")
                        .email("admin@shoplite.local")
                        .password(encoder.encode("admin123"))
                        .role(User.Role.ADMIN)
                        .build());
            }

            Optional<User> existingManager = findExistingUser(userRepository, "manager@shoplite.local", "manager");
            if (existingManager.isPresent()) {
                User manager = existingManager.get();
                manager.setName("manager");
                manager.setRole(User.Role.MANAGER);
                manager.setPassword(encoder.encode("manager123"));
                userRepository.save(manager);
            } else {
                userRepository.save(User.builder()
                        .name("manager")
                        .email("manager@shoplite.local")
                        .password(encoder.encode("manager123"))
                        .role(User.Role.MANAGER)
                        .build());
            }
        };
    }
}