package com.example.inventoryapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @NotBlank(message = "Ürün adı boş olamaz")
    private String name;

    @Positive(message = "Fiyat pozitif olmalıdır")
    private BigDecimal price;

    @PositiveOrZero(message = "Stok miktarı negatif olamaz")
    private Integer stockQuantity;
}
