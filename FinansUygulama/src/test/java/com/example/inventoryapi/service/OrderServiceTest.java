package com.example.inventoryapi.service;

import com.example.inventoryapi.dto.OrderItemRequest;
import com.example.inventoryapi.dto.OrderRequest;
import com.example.inventoryapi.dto.OrderResponse;
import com.example.inventoryapi.dto.OrderStatusUpdateRequest;
import com.example.inventoryapi.entity.*;
import com.example.inventoryapi.exception.InsufficientStockException;
import com.example.inventoryapi.exception.InvalidOrderStateException;
import com.example.inventoryapi.repository.OrderRepository;
import com.example.inventoryapi.repository.ProductRepository;
import com.example.inventoryapi.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderService Unit Tests")
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .password("encoded_password")
                .role(Role.ROLE_USER)
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Ürün")
                .price(BigDecimal.valueOf(100))
                .stockQuantity(50)
                .version(0L)
                .build();
    }

    @Test
    @DisplayName("Başarılı sipariş oluşturma — stok düşmeli")
    void createOrder_Success_StockDecreased() {
        // Given
        OrderItemRequest itemRequest = OrderItemRequest.builder()
                .productId(1L)
                .quantity(5)
                .build();

        OrderRequest orderRequest = OrderRequest.builder()
                .items(List.of(itemRequest))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findAllById(anyCollection())).thenReturn(List.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        Order savedOrder = Order.builder()
                .id(1L)
                .user(testUser)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .orderItems(new ArrayList<>())
                .build();

        OrderItem savedItem = OrderItem.builder()
                .id(1L)
                .order(savedOrder)
                .product(testProduct)
                .quantity(5)
                .unitPrice(BigDecimal.valueOf(100))
                .build();
        savedOrder.getOrderItems().add(savedItem);

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // When
        OrderResponse response = orderService.createOrder(orderRequest, "testuser");

        // Then
        assertNotNull(response);
        assertEquals(OrderStatus.CREATED, response.getStatus());
        assertEquals(45, testProduct.getStockQuantity()); // 50 - 5
        assertEquals(1, response.getItems().size());
        assertEquals(BigDecimal.valueOf(500), response.getTotalAmount());

        verify(productRepository, times(1)).save(testProduct);
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("Yetersiz stok — InsufficientStockException fırlatmalı")
    void createOrder_InsufficientStock_ThrowsException() {
        // Given
        testProduct.setStockQuantity(3); // sadece 3 adet var

        OrderItemRequest itemRequest = OrderItemRequest.builder()
                .productId(1L)
                .quantity(10) // 10 adet isteniyor
                .build();

        OrderRequest orderRequest = OrderRequest.builder()
                .items(List.of(itemRequest))
                .build();

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(productRepository.findAllById(anyCollection())).thenReturn(List.of(testProduct));

        // When & Then
        assertThrows(InsufficientStockException.class, () ->
                orderService.createOrder(orderRequest, "testuser")
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    @DisplayName("CREATED → PAID durum geçişi — başarılı")
    void updateOrderStatus_CreatedToPaid_Success() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .user(testUser)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .orderItems(new ArrayList<>())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderStatusUpdateRequest request = OrderStatusUpdateRequest.builder()
                .status(OrderStatus.PAID)
                .build();

        // When
        OrderResponse response = orderService.updateOrderStatus(1L, request);

        // Then
        assertEquals(OrderStatus.PAID, response.getStatus());
    }

    @Test
    @DisplayName("SHIPPED → CANCELLED durum geçişi — InvalidOrderStateException")
    void updateOrderStatus_ShippedToCancelled_ThrowsException() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .user(testUser)
                .status(OrderStatus.SHIPPED)
                .createdAt(LocalDateTime.now())
                .orderItems(new ArrayList<>())
                .build();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderStatusUpdateRequest request = OrderStatusUpdateRequest.builder()
                .status(OrderStatus.CANCELLED)
                .build();

        // When & Then
        assertThrows(InvalidOrderStateException.class, () ->
                orderService.updateOrderStatus(1L, request)
        );
    }

    @Test
    @DisplayName("Sipariş iptal edildiğinde stok geri eklenmeli")
    void updateOrderStatus_CancelledOrder_StockRestored() {
        // Given
        Order order = Order.builder()
                .id(1L)
                .user(testUser)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .orderItems(new ArrayList<>())
                .build();

        Product product = Product.builder()
                .id(1L)
                .name("Test Ürün")
                .price(BigDecimal.valueOf(100))
                .stockQuantity(45) // stok düşmüş hali
                .version(1L)
                .build();

        OrderItem item = OrderItem.builder()
                .id(1L)
                .order(order)
                .product(product)
                .quantity(5)
                .unitPrice(BigDecimal.valueOf(100))
                .build();
        order.getOrderItems().add(item);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        OrderStatusUpdateRequest request = OrderStatusUpdateRequest.builder()
                .status(OrderStatus.CANCELLED)
                .build();

        // When
        orderService.updateOrderStatus(1L, request);

        // Then
        assertEquals(50, product.getStockQuantity()); // 45 + 5 = geri yüklendi
        verify(productRepository, times(1)).save(product);
    }
}
