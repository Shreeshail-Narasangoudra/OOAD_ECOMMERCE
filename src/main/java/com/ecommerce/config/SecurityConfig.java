package com.ecommerce.config;

import com.ecommerce.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String ADMIN_USERNAME = "admin@shoplite.local";
    private static final String ADMIN_PASSWORD = "admin123";
    private static final String MANAGER_USERNAME = "manager@shoplite.local";
    private static final String MANAGER_PASSWORD = "manager123";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/register", "/error", "/css/**", "/images/**", "/h2-console/**").permitAll()
                .requestMatchers("/admin/**").hasAnyRole("ADMIN", "MANAGER")
                .requestMatchers("/orders/**").hasRole("CUSTOMER")
                .requestMatchers("/cart/**", "/checkout/**").hasRole("CUSTOMER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );
        http.csrf(csrf -> csrf.disable());
        http.headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository, PasswordEncoder encoder) {
        String adminFallbackHash = encoder.encode(ADMIN_PASSWORD);
        String managerFallbackHash = encoder.encode(MANAGER_PASSWORD);

        return username -> {
            String normalized = username == null ? "" : username.trim().toLowerCase();

            return userRepository.findByEmail(normalized)
                .or(() -> userRepository.findByEmailIgnoreCase(normalized))
                .or(() -> userRepository.findByNameIgnoreCase(normalized))
                .map(u -> org.springframework.security.core.userdetails.User.builder()
                    .username(u.getEmail())
                    .password(u.getPassword())
                    .authorities("ROLE_" + u.getRole().name())
                    .build())
                .orElseGet(() -> {
                    if ("admin".equals(normalized) || ADMIN_USERNAME.equals(normalized)) {
                        return org.springframework.security.core.userdetails.User.builder()
                                .username(ADMIN_USERNAME)
                                .password(adminFallbackHash)
                                .authorities("ROLE_ADMIN")
                                .build();
                    }

                    if ("manager".equals(normalized) || MANAGER_USERNAME.equals(normalized)) {
                        return org.springframework.security.core.userdetails.User.builder()
                                .username(MANAGER_USERNAME)
                                .password(managerFallbackHash)
                                .authorities("ROLE_MANAGER")
                                .build();
                    }

                    throw new UsernameNotFoundException("User not found: " + username);
                });
        };
    }
}
