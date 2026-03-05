package com.example.inventoryapi.service;

import com.example.inventoryapi.dto.*;
import com.example.inventoryapi.entity.*;
import com.example.inventoryapi.exception.*;
import com.example.inventoryapi.repository.OrderRepository;
import com.example.inventoryapi.repository.ProductRepository;
import com.example.inventoryapi.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Sipariş oluşturma — tek transaction içinde stok kontrolü ve düşümü.
     * @Version (optimistic locking) sayesinde concurrent sipariş güvenli.
     *
     * Akış:
     * 1. Tüm ürünleri getir
     * 2. Her ürün için stok kontrolü
     * 3. Stok düşümü
     * 4. Order + OrderItem kaydet
     *
     * Race condition durumunda OptimisticLockException fırlatılır
     * ve GlobalExceptionHandler tarafından yakalanır.
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı: " + username));

        // Tüm benzersiz ürün ID'lerini topla
        Set<Long> productIds = request.getItems().stream()
                .map(OrderItemRequest::getProductId)
                .collect(Collectors.toSet());

        // Ürünleri tek sorguda getir
        Map<Long, Product> productMap = productRepository.findAllById(productIds).stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // Eksik ürün kontrolü
        for (Long productId : productIds) {
            if (!productMap.containsKey(productId)) {
                throw new ProductNotFoundException(productId);
            }
        }

        // Order oluştur
        Order order = Order.builder()
                .user(user)
                .status(OrderStatus.CREATED)
                .build();

        // Her item için stok kontrolü ve düşümü
        for (OrderItemRequest itemRequest : request.getItems()) {
            Product product = productMap.get(itemRequest.getProductId());

            // Stok kontrolü
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new InsufficientStockException(
                        product.getName(),
                        product.getStockQuantity(),
                        itemRequest.getQuantity()
                );
            }

            // Stok düşümü
            product.setStockQuantity(product.getStockQuantity() - itemRequest.getQuantity());
            productRepository.save(product); // @Version ile optimistic lock

            // OrderItem oluştur
            OrderItem orderItem = OrderItem.builder()
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .unitPrice(product.getPrice())
                    .build();

            order.addOrderItem(orderItem);
        }

        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    /**
     * Sipariş durumu güncelleme — State Machine kuralları:
     * CREATED → PAID ✅
     * PAID → SHIPPED ✅
     * CREATED → CANCELLED ✅
     * PAID → CANCELLED ✅
     * SHIPPED → CANCELLED ❌
     * Diğer geçersiz geçişler ❌
     */
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatusUpdateRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        OrderStatus currentStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        validateStatusTransition(currentStatus, newStatus);

        // Eğer sipariş iptal ediliyorsa, stokları geri ekle
        if (newStatus == OrderStatus.CANCELLED) {
            restoreStock(order);
        }

        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);
        return mapToResponse(saved);
    }

    /**
     * Kullanıcının kendi siparişlerini listele (pagination + opsiyonel status filtre)
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByUser(String username, OrderStatus status, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Kullanıcı bulunamadı: " + username));

        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByUserAndStatus(user, status, pageable);
        } else {
            orders = orderRepository.findByUser(user, pageable);
        }

        return orders.map(this::mapToResponse);
    }

    /**
     * Admin: tüm siparişleri listele (pagination + opsiyonel status filtre)
     */
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(OrderStatus status, Pageable pageable) {
        Page<Order> orders;
        if (status != null) {
            orders = orderRepository.findByStatus(status, pageable);
        } else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        return mapToResponse(order);
    }

    // ========== PRIVATE HELPERS ==========

    private void validateStatusTransition(OrderStatus from, OrderStatus to) {
        boolean valid = switch (from) {
            case CREATED -> to == OrderStatus.PAID || to == OrderStatus.CANCELLED;
            case PAID -> to == OrderStatus.SHIPPED || to == OrderStatus.CANCELLED;
            case SHIPPED, CANCELLED -> false; // Terminal durumlar — geçiş yapılamaz
        };

        if (!valid) {
            throw new InvalidOrderStateException(from, to);
        }
    }

    private void restoreStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
            productRepository.save(product);
        }
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getOrderItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalAmount = itemResponses.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return OrderResponse.builder()
                .id(order.getId())
                .username(order.getUser().getUsername())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .items(itemResponses)
                .totalAmount(totalAmount)
                .build();
    }
}
