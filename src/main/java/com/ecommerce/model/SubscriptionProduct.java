package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("SUBSCRIPTION")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class SubscriptionProduct extends Product {

    private Integer durationMonths;
    private Double renewalPrice;

    @Override
    public String getProductDetails() {
        return String.format(
                "Subscription: %s | Duration: %d months | Renewal: ₹%.2f",
                getName(),
                durationMonths != null ? durationMonths : 0,
                renewalPrice != null ? renewalPrice : 0.0
        );
    }

    @Override
    public Double applyDiscount(double discountPercent) {
        double price = getPrice() != null ? getPrice() : 0.0;

        // Cap discount at 20%
        double effectiveDiscount = Math.min(discountPercent, 20.0);

        return price * (1 - effectiveDiscount / 100);
    }
}