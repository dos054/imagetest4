package com.du.imagetest1.repository;

import com.du.imagetest1.entity.CategoriEntity;
import com.du.imagetest1.entity.ReviewEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<ReviewEntity, Long> {
}
