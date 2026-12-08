package com.Springbootcourse.demo.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.Springbootcourse.demo.dto.CategoryRequest;
import com.Springbootcourse.demo.dto.CategoryResponse;
import com.Springbootcourse.demo.entity.Category;
import com.Springbootcourse.demo.exception.CategoryInUseException;
import com.Springbootcourse.demo.exception.CategoryNotFoundException;
import com.Springbootcourse.demo.repository.CategoryRepository;

@Service 
public class CategoryService {
    private final CategoryRepository categoryRepository;
    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }
    public CategoryResponse createCategory(CategoryRequest categoryRequest) {
    Category category = new Category();
    category.setName(categoryRequest.name());

    Category savedCategory = categoryRepository.save(category);

    return new CategoryResponse(
        savedCategory.getId(),
        savedCategory.getName()
    );
    }
    public CategoryResponse getCategoryById(Long id) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new CategoryNotFoundException(
            String.valueOf(id)
        ));

    return new CategoryResponse(category.getId(), category.getName());
}
public List<CategoryResponse> getAllCategories() {
    return categoryRepository.findAll()
        .stream()
        .map(category -> new CategoryResponse(
            category.getId(),
            category.getName()
        ))
        .toList();
}
public void deleteCategory(Long id) {
    Category category = categoryRepository.findById(id)
        .orElseThrow(() -> new CategoryNotFoundException(
            String.valueOf(id)
        ));

    if (!category.getProducts().isEmpty()) {
        throw new CategoryInUseException(
            "Cannot delete category because it contains products"
        );
    }

    categoryRepository.delete(category);
}
}
