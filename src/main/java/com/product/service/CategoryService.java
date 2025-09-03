package com.product.service;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.product.dto.CategoryDTO;

public interface CategoryService {
    CategoryDTO saveCategory(CategoryDTO categoryDTO) throws Exception;
    CategoryDTO getCategoryById(Integer id);
    List<CategoryDTO> getAllCategories();
    void deleteCategory(Integer id);
    List<Map<String, Object>> getActiveCategories();
    byte[] generateFilteredExcel(String search) throws IOException;
}
