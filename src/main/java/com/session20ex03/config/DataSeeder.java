package com.session20ex03.config;

import com.session20ex03.entity.*;
import com.session20ex03.repository.AppUserRepository;
import com.session20ex03.repository.ProductRepository;
import com.session20ex03.repository.PurchaseOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository appUserRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository purchaseOrderRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (appUserRepository.count() > 0) {
            return;
        }

        AppUser user = AppUser.builder()
                .username("minh")
                .password(passwordEncoder.encode("123456"))
                .email("minh@gmail.com")
                .build();

        AppUser otherUser = AppUser.builder()
                .username("nam")
                .password(passwordEncoder.encode("123456"))
                .email("nam@gmail.com")
                .build();

        appUserRepository.saveAll(List.of(user, otherUser));

        Product laptop = Product.builder()
                .name("Laptop")
                .price(15000000D)
                .build();

        Product mouse = Product.builder()
                .name("Mouse")
                .price(250000D)
                .build();

        Product keyboard = Product.builder()
                .name("Keyboard")
                .price(700000D)
                .build();

        productRepository.saveAll(List.of(laptop, mouse, keyboard));

        PurchaseOrder completedOrder1 = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now().minusDays(5))
                .status(OrderStatus.COMPLETED)
                .user(user)
                .build();

        OrderItem item1 = OrderItem.builder()
                .order(completedOrder1)
                .product(laptop)
                .quantity(1)
                .unitPrice(15000000D)
                .build();

        OrderItem item2 = OrderItem.builder()
                .order(completedOrder1)
                .product(mouse)
                .quantity(2)
                .unitPrice(250000D)
                .build();

        completedOrder1.setItems(List.of(item1, item2));

        PurchaseOrder completedOrder2 = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now().minusDays(2))
                .status(OrderStatus.COMPLETED)
                .user(user)
                .build();

        OrderItem item3 = OrderItem.builder()
                .order(completedOrder2)
                .product(keyboard)
                .quantity(1)
                .unitPrice(700000D)
                .build();

        OrderItem item4 = OrderItem.builder()
                .order(completedOrder2)
                .product(mouse)
                .quantity(1)
                .unitPrice(250000D)
                .build();

        completedOrder2.setItems(List.of(item3, item4));

        PurchaseOrder pendingOrder = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PENDING)
                .user(user)
                .build();

        OrderItem item5 = OrderItem.builder()
                .order(pendingOrder)
                .product(laptop)
                .quantity(1)
                .unitPrice(15000000D)
                .build();

        pendingOrder.setItems(List.of(item5));

        PurchaseOrder otherUserOrder = PurchaseOrder.builder()
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.COMPLETED)
                .user(otherUser)
                .build();

        OrderItem item6 = OrderItem.builder()
                .order(otherUserOrder)
                .product(keyboard)
                .quantity(10)
                .unitPrice(700000D)
                .build();

        otherUserOrder.setItems(List.of(item6));

        purchaseOrderRepository.saveAll(
                List.of(
                        completedOrder1,
                        completedOrder2,
                        pendingOrder,
                        otherUserOrder
                )
        );
    }
}
