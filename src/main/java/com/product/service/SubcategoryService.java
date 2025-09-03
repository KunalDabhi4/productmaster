package com.product.service;

import com.product.dto.SubcategoryDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface SubcategoryService {
    SubcategoryDTO add(SubcategoryDTO dto);
    SubcategoryDTO update(SubcategoryDTO dto);
    void delete(Integer id);
    SubcategoryDTO findById(Integer id);
    List<Object[]> findAll();
    List<Map<String, Object>> getActiveCategories();
    List<Map<String, Object>> getActiveSubcategories();
    List<Map<String, Object>> getActiveSubcategoriesByCategoryId(Integer categoryId);
    boolean isDuplicate(String subcategoryName);
    boolean isDuplicateForUpdate(String subcategoryName, Integer id);
    byte[] exportFilteredSubcategoryExcel(String search) throws IOException;
}