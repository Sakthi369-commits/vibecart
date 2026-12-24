package com.sakthi.vibecart.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;
    @NotBlank
    @Size(min = 2, message = "Product Name should have atleast two characters")
    private String productName;
    private String productImage;
    @NotBlank
    @Size(min=10, message = "Product description should have atleast 10 characters")
    private String productDescription;
    private Integer productQuantity;

    private Double productPrice;//100
    private Double productDiscount;//25 //(%)
    private Double productSpecialPrice;//75

    @ManyToOne
    @JoinColumn(name = "cateogory_id")
    private Category category;


}
