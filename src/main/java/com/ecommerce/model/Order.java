package com.ecommerce.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.ecommerce.observer.OrderObserver;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL,
               fetch = FetchType.EAGER, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private OrderStatus status = OrderStatus.ORDER_CREATED;

    private Double totalAmount;

    private String shippingAddress;

    @Builder.Default
    private LocalDate createdAt = LocalDate.now();

    @Transient
    @Builder.Default
    private List<OrderObserver> observers = new ArrayList<>();

    // ---------------- Observer ----------------

    public void addObserver(OrderObserver observer) {
        observers.add(observer);
    }

    public void notifyObservers(String message) {
        observers.forEach(o -> o.onOrderUpdate(this, message));
    }

    // ---------------- State Flow ----------------

    public void placeOrder() {
        this.status = OrderStatus.PAYMENT_PROCESSING;
        this.totalAmount = calculateTotal();
        notifyObservers("Order placed. Processing payment...");
    }

    public void confirmPayment() {
        this.status = OrderStatus.ORDER_CONFIRMED;
        notifyObservers("Payment successful! Order confirmed.");
    }

    public void failPayment() {
        this.status = OrderStatus.PAYMENT_FAILED;
        notifyObservers("Payment failed. Please retry.");
    }

    public void shipOrder() {
        this.status = OrderStatus.ORDER_SHIPPED;
        notifyObservers("Your order has been shipped!");
    }

    public void deliverOrder() {
        this.status = OrderStatus.ORDER_DELIVERED;
        notifyObservers("Your order has been delivered.");
    }

    public void completeOrder() {
        this.status = OrderStatus.ORDER_COMPLETED;
        notifyObservers("Order completed. Thank you!");
    }

    public void cancelOrder() {
        this.status = OrderStatus.CANCELLED;
        notifyObservers("Order has been cancelled.");
    }

    // ---------------- Utility ----------------

    public Double calculateTotal() {
        return items.stream()
                .mapToDouble(i -> i.getSubtotal() != null ? i.getSubtotal() : 0)
                .sum();
    }

    // ---------------- ENUM ----------------

    public enum OrderStatus {
        ORDER_CREATED,
        PAYMENT_PROCESSING,
        ORDER_CONFIRMED,
        PAYMENT_FAILED,
        ORDER_SHIPPED,
        ORDER_DELIVERED,
        ORDER_COMPLETED,
        CANCELLED
    }
}