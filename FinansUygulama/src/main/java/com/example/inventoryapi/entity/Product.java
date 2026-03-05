package com.example.inventoryapi.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ürün adı boş olamaz")
    @Column(nullable = false)
    private String name;

    @Positive(message = "Fiyat pozitif olmalıdır")
    @Column(nullable = false)
    private BigDecimal price;

    @PositiveOrZero(message = "Stok miktarı negatif olamaz")
    @Column(nullable = false)
    private Integer stockQuantity;

    @Version
    private Long version;
}
