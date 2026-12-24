package com.sakthi.vibecart.service;

import com.sakthi.vibecart.payload.CategoryDTO;
import com.sakthi.vibecart.payload.CategoryResponse;


public interface CategoryService {

    CategoryResponse getAllCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

    CategoryDTO addCategory(CategoryDTO categoryDTO);

    CategoryDTO deleteCategory(Long id);

    CategoryDTO updateCategory(CategoryDTO category, Long categoryId);
}
