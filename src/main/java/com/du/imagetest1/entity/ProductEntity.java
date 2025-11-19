package com.du.imagetest1.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@Table(name="product")
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pcode")
    private String pcode;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "url", columnDefinition = "TEXT")
    private String url;

    @Column(name = "image", columnDefinition = "TEXT")
    private String image;

    @Column(name = "price_min")
    private Integer priceMin;

    @Column(name = "price_max")
    private Integer priceMax;

    @Column(name = "price_balance", columnDefinition = "TEXT")
    private String priceBalance;
    
    @Lob
    @Column(name = "image_file")
    private byte[] imageFile;

    // 비영속성: 유사도 (임시 저장용, DB에 저장 안됨)
    @Transient
    private Double similarity;
}
