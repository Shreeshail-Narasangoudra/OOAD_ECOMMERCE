package com.ecommerce.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@DiscriminatorValue("DIGITAL")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class DigitalProduct extends Product {

    private String downloadUrl;
    private Double fileSizeMB;

    @Override
    public String getProductDetails() {
        return String.format("Digital Product: %s | Size: %.1f MB | URL: %s",
                getName(),
                fileSizeMB != null ? fileSizeMB : 0.0,
                downloadUrl != null ? downloadUrl : "N/A");
    }

    @Override
    public Double applyDiscount(double discountPercent) {
        double price = getPrice() != null ? getPrice() : 0.0;

        // Digital products get extra 5% discount
        double totalDiscount = discountPercent + 5;

        return price * (1 - totalDiscount / 100);
    }
}