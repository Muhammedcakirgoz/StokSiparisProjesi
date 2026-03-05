package com.example.inventoryapi.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockUpdateRequest {

    @NotNull(message = "Stok miktarı boş olamaz")
    @PositiveOrZero(message = "Stok miktarı negatif olamaz")
    private Integer stockQuantity;
}
