package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "products")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "product_type")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public abstract class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;

    private String name;
    private Double price;
    private String description;
    private Integer stock;
    private String imageUrl;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    // Abstract methods (must be implemented in child classes)
    public abstract String getProductDetails();
    public abstract Double applyDiscount(double discountPercent);

    public String getTypeLabel() {
        String simpleName = getClass().getSimpleName();
        return simpleName.endsWith("Product")
                ? simpleName.substring(0, simpleName.length() - "Product".length())
                : simpleName;
    }

    public String getTypeIcon() {
        return switch (getTypeLabel().toUpperCase()) {
            case "DIGITAL" -> "💾";
            case "SUBSCRIPTION" -> "🔄";
            default -> "📦";
        };
    }
}