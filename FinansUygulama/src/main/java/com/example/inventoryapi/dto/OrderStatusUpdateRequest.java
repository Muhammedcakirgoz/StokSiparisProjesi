package com.example.inventoryapi.dto;

import com.example.inventoryapi.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusUpdateRequest {

    @NotNull(message = "Yeni durum boş olamaz")
    private OrderStatus status;
}
