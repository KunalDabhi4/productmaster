package com.product.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.product.dto.CategoryDTO;
import com.product.entity.Category;
import com.product.repository.CategoryRepository;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        dto.setCategoryId(category.getCategoryId());
        dto.setCategoryName(category.getCategoryName());
        dto.setCategoryDescription(category.getCategoryDescription());
        dto.setCategoryActive(category.isCategoryActive());
        dto.setCreatedby(category.getCreatedby());
        dto.setModifiedby(category.getModifiedby());
        return dto;
    }

    private Category convertToEntity(CategoryDTO dto) {
        Category category = new Category();
        category.setCategoryId(dto.getCategoryId());
        category.setCategoryName(dto.getCategoryName());
        category.setCategoryDescription(dto.getCategoryDescription());
        category.setCategoryActive(dto.isCategoryActive());
        category.setCreatedby(dto.getCreatedby());
        category.setModifiedby(dto.getModifiedby());
        return category;
    }

    @Override
    public CategoryDTO saveCategory(CategoryDTO dto) throws Exception {
        if (dto.getCategoryId() == 0) {
            if (categoryRepository.existsByCategoryNameIgnoreCase(dto.getCategoryName())) {
                throw new Exception("Category name already exists");
            }
        } else {
            Optional<Category> existing = categoryRepository.findById(dto.getCategoryId());
            if (existing.isPresent()) {
                String existingName = existing.get().getCategoryName();
                if (!existingName.equalsIgnoreCase(dto.getCategoryName()) &&
                    categoryRepository.existsByCategoryNameIgnoreCase(dto.getCategoryName())) {
                    throw new Exception("Category name already exists");
                }
            }
        }

        Category category = convertToEntity(dto);
        Category saved = categoryRepository.save(category);
        return convertToDTO(saved);
    }

    @Override
    public CategoryDTO getCategoryById(Integer id) {
        Optional<Category> optional = categoryRepository.findById(id);
        return optional.map(this::convertToDTO).orElse(null);
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        List<CategoryDTO> dtoList = new ArrayList<>();

        for (Category category : categories) {
            dtoList.add(convertToDTO(category));
        }
        return dtoList;
    }


    @Override
    public void deleteCategory(Integer id) {
        categoryRepository.deleteById(id);
    }
    
    @Override
    public List<Map<String, Object>> getActiveCategories() {
        List<CategoryDTO> list = categoryRepository.getActiveCategories();
        List<Map<String, Object>> result = new ArrayList<>();

        for (CategoryDTO item : list) {
           Map<String, Object> map = new HashMap<>();
           map.put("id", item.getCategoryId());
           map.put("name", item.getCategoryName());
            result.add(map);
       }
        return result;
    }
    
    @Override
    public byte[] generateFilteredExcel(String search) throws IOException {
        List<Category> categories;

        if (search != null && !search.trim().isEmpty()) {
            categories = categoryRepository.findBySearchText(search.toLowerCase());
        } else {
            categories = categoryRepository.findAll();
        }

        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Categories");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Category ID");
            headerRow.createCell(1).setCellValue("Active");
            headerRow.createCell(2).setCellValue("Category Name");
            headerRow.createCell(3).setCellValue("Description");

            int rowNum = 1;
            for (Category category : categories) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(category.getCategoryId());
                row.createCell(1).setCellValue(category.isCategoryActive() ? "Yes" : "No");
                row.createCell(2).setCellValue(category.getCategoryName());
                row.createCell(3).setCellValue(category.getCategoryDescription());
            }

            workbook.write(out);
            return out.toByteArray();
        }
    }

}
