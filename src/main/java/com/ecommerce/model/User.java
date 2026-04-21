package com.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;
    private String address;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Role role = Role.CUSTOMER;

    public String getNameSafe() {
        return name != null ? name : "Unknown";
    }

    public String getInitial() {
        String safeName = getNameSafe().trim();
        return safeName.isEmpty() ? "U" : safeName.substring(0, 1).toUpperCase();
    }

    public boolean canManageProducts() {
        return role == Role.ADMIN || role == Role.MANAGER;
    }

    public enum Role { CUSTOMER, MANAGER, ADMIN }
}