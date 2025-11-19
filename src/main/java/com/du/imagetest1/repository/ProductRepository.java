package com.du.imagetest1.repository;

import com.du.imagetest1.entity.CategoriEntity;
import com.du.imagetest1.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {
    Optional<ProductEntity> findByPcode(String pcode);
    
    @Query(value = "SELECT " +
            "CASE " +
            "WHEN price_min < 30000 THEN '30,000미만' " +
            "WHEN price_min < 60000 THEN '30,000~60,000' " +
            "WHEN price_min < 90000 THEN '60,000~90,000' " +
            "WHEN price_min < 120000 THEN '90,000~120,000' " +
            "WHEN price_min < 150000 THEN '120,000~150,000' " +
            "WHEN price_min < 180000 THEN '150,000~180,000' " +
            "WHEN price_min < 210000 THEN '180,000~210,000' " +
            "WHEN price_min < 240000 THEN '210,000~240,000' " +
            "WHEN price_min < 270000 THEN '240,000~270,000' " +
            "ELSE '270,000이상' " +
            "END AS priceRange, " +
            "COUNT(*) AS count " +
            "FROM product " +
            "WHERE price_min IS NOT NULL " +
            "GROUP BY priceRange " +
            "ORDER BY MIN(price_min)", nativeQuery = true)
    List<Object[]> countByPriceMinRange();
    
    @Query(value = "SELECT " +
            "CASE " +
            "WHEN price_max < 30000 THEN '30,000미만' " +
            "WHEN price_max < 60000 THEN '30,000~60,000' " +
            "WHEN price_max < 90000 THEN '60,000~90,000' " +
            "WHEN price_max < 120000 THEN '90,000~120,000' " +
            "WHEN price_max < 150000 THEN '120,000~150,000' " +
            "WHEN price_max < 180000 THEN '150,000~180,000' " +
            "WHEN price_max < 210000 THEN '180,000~210,000' " +
            "WHEN price_max < 240000 THEN '210,000~240,000' " +
            "WHEN price_max < 270000 THEN '240,000~270,000' " +
            "ELSE '270,000이상' " +
            "END AS priceRange, " +
            "COUNT(*) AS count " +
            "FROM product " +
            "WHERE price_max IS NOT NULL " +
            "GROUP BY priceRange " +
            "ORDER BY MIN(price_max)", nativeQuery = true)
    List<Object[]> countByPriceMaxRange();
}
