package com.Springbootcourse.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Springbootcourse.demo.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    
}
