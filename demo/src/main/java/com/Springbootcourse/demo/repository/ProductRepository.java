package com.Springbootcourse.demo.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.Springbootcourse.demo.entity.Product;

import jakarta.persistence.LockModeType;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryId(Long categoryId);
    List<Product> findByPriceGreaterThanEqualAndPriceLessThanEqual(
    BigDecimal minPrice,
    BigDecimal maxPrice
);
List<Product> findByNameContainingIgnoreCase(String keyword);
List<Product> findByNameContainingIgnoreCaseAndPriceGreaterThanEqualAndPriceLessThanEqual(
    String keyword,
    BigDecimal minPrice,
    BigDecimal maxPrice
);
@Lock(LockModeType.PESSIMISTIC_WRITE)
Optional<Product> findWithLockingById(Long id);
}
