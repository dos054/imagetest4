package com.du.imagetest1.service;

import com.du.imagetest1.entity.ProductEntity;
import com.du.imagetest1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // 모든 상품 조회 (ID 목록용)
    public List<ProductEntity> getAllProducts() {
        return productRepository.findAll();
    }

    // 특정 상품 조회 (ID)
    public ProductEntity getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("상품을 찾을 수 없습니다."));
    }
    
    // 특정 상품 조회 (pcode)
    public ProductEntity getProductByPcode(String pcode) {
        return productRepository.findByPcode(pcode)
                .orElseThrow(() -> new RuntimeException("상품을 찾을 수 없습니다."));
    }
    
    // 최저가 구간별 집계
    public List<Object[]> getPriceMinRangeCount() {
        return productRepository.countByPriceMinRange();
    }
    
    // 최고가 구간별 집계
    public List<Object[]> getPriceMaxRangeCount() {
        return productRepository.countByPriceMaxRange();
    }
}