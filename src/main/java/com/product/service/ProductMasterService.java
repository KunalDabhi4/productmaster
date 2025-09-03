package com.product.service;

import com.product.dto.ProductDTO;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface ProductMasterService {
    ProductDTO add(ProductDTO dto);
    ProductDTO update(ProductDTO dto);
    void delete(Integer id);
    ProductDTO findById(Integer id);
    List<Object[]> findAll();
    List<Map<String, Object>> getActiveCategories();
    List<Map<String, Object>> getActiveSubcategories();
    boolean isDuplicate(String productName);
    boolean isDuplicateForUpdate(String productName, Integer productId);
    byte[] exportFilteredProductExcel(String search) throws IOException;
    List<ProductDTO> getAllActiveProductsWithCategoryAndSubcategory();
}
