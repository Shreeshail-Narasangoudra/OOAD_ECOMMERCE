package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("PHYSICAL")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class PhysicalProduct extends Product {

    private Double weightKg;
    private String dimensions;

    @Override
    public String getProductDetails() {
        return String.format("Physical Product: %s | Weight: %.2f kg | Dimensions: %s",
                getName(),
                weightKg != null ? weightKg : 0.0,
                dimensions != null ? dimensions : "N/A");
    }

    @Override
    public Double applyDiscount(double discountPercent) {
        double price = getPrice() != null ? getPrice() : 0.0;
        return price * (1 - discountPercent / 100);
    }
}