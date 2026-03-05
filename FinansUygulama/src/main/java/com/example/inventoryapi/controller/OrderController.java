package com.example.inventoryapi.controller;

import com.example.inventoryapi.dto.OrderRequest;
import com.example.inventoryapi.dto.OrderResponse;
import com.example.inventoryapi.dto.OrderStatusUpdateRequest;
import com.example.inventoryapi.entity.OrderStatus;
import com.example.inventoryapi.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Sipariş oluşturma, listeleme ve durum yönetimi")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Sipariş oluştur",
            description = "Yeni sipariş oluşturur. Stok kontrolü yapılır, yeterliyse stok düşülür. " +
                    "Concurrent sipariş durumunda optimistic locking ile güvenlik sağlanır.")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication) {
        OrderResponse response = orderService.createOrder(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Siparişleri listele",
            description = "USER: kendi siparişlerini görür. ADMIN: tüm siparişleri görür. " +
                    "Opsiyonel status filtresi ve pagination destekler.")
    public ResponseEntity<Page<OrderResponse>> getOrders(
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 10) Pageable pageable,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        Page<OrderResponse> orders;
        if (isAdmin) {
            orders = orderService.getAllOrders(status, pageable);
        } else {
            orders = orderService.getOrdersByUser(authentication.getName(), status, pageable);
        }

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Sipariş detayı", description = "Belirtilen ID'ye sahip siparişi getirir.")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Sipariş durumunu güncelle",
            description = "Sipariş durumunu günceller. State machine kuralları: " +
                    "CREATED→PAID, PAID→SHIPPED, CREATED/PAID→CANCELLED. " +
                    "SHIPPED→CANCELLED geçişi yapılamaz. Sadece ADMIN.")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }
}
