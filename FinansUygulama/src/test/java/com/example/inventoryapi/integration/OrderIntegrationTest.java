package com.example.inventoryapi.integration;

import com.example.inventoryapi.dto.*;
import com.example.inventoryapi.entity.*;
import com.example.inventoryapi.repository.*;
import com.example.inventoryapi.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Order Integration Tests")
class OrderIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
        userRepository.deleteAll();

        // Test kullanıcısı oluştur
        User user = User.builder()
                .username("testuser")
                .password(passwordEncoder.encode("password"))
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user);
    }

    @Test
    @DisplayName("Sipariş oluşturma — stok otomatik olarak düşmeli")
    void createOrder_ShouldDecreaseStock() {
        // Given
        Product product = Product.builder()
                .name("Laptop")
                .price(BigDecimal.valueOf(15000))
                .stockQuantity(100)
                .build();
        productRepository.save(product);

        OrderRequest request = OrderRequest.builder()
                .items(List.of(OrderItemRequest.builder()
                        .productId(product.getId())
                        .quantity(3)
                        .build()))
                .build();

        // When
        OrderResponse response = orderService.createOrder(request, "testuser");

        // Then
        assertNotNull(response);
        assertEquals(OrderStatus.CREATED, response.getStatus());
        assertEquals(1, response.getItems().size());

        // Stok düştü mü kontrol et
        Product updated = productRepository.findById(product.getId()).orElseThrow();
        assertEquals(97, updated.getStockQuantity()); // 100 - 3
    }

    @Test
    @DisplayName("Concurrent sipariş — Optimistic locking ile stok güvenliği")
    void concurrentOrders_OptimisticLocking_EnsuresStockSafety() throws InterruptedException {
        // Given: 10 adet stoklu ürün
        Product product = Product.builder()
                .name("Sınırlı Stok Ürün")
                .price(BigDecimal.valueOf(500))
                .stockQuantity(10)
                .build();
        productRepository.save(product);

        // 2 ikinci kullanıcı oluştur
        User user2 = User.builder()
                .username("testuser2")
                .password(passwordEncoder.encode("password"))
                .role(Role.ROLE_USER)
                .build();
        userRepository.save(user2);

        int threadCount = 5;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        // When: 5 thread aynı anda 3'er adet sipariş vermeye çalışıyor
        // Toplam istenen: 5 × 3 = 15 ama stok sadece 10
        for (int i = 0; i < threadCount; i++) {
            final String username = i % 2 == 0 ? "testuser" : "testuser2";
            executor.submit(() -> {
                try {
                    OrderRequest request = OrderRequest.builder()
                            .items(List.of(OrderItemRequest.builder()
                                    .productId(product.getId())
                                    .quantity(3)
                                    .build()))
                            .build();
                    orderService.createOrder(request, username);
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    // InsufficientStockException veya OptimisticLockingFailureException
                    failCount.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // Then: Stok asla negatif olmamalı
        Product finalProduct = productRepository.findById(product.getId()).orElseThrow();
        assertTrue(finalProduct.getStockQuantity() >= 0,
                "Stok negatif olamaz! Güncel stok: " + finalProduct.getStockQuantity());

        // En fazla 3 sipariş başarılı olabilir (10/3 = 3.33)
        assertTrue(successCount.get() <= 3,
                "En fazla 3 sipariş başarılı olmalı, oldu: " + successCount.get());

        System.out.printf("Concurrent test sonucu: %d başarılı, %d başarısız, kalan stok: %d%n",
                successCount.get(), failCount.get(), finalProduct.getStockQuantity());
    }
}
