package com.product.service;

import com.product.dto.CategoryDTO;
import com.product.dto.SubcategoryDTO;
import com.product.entity.Subcategory;
import com.product.repository.SubcategoryRepository;
import com.product.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service
public class SubcategoryServiceImpl implements SubcategoryService {

    @Autowired
    private SubcategoryRepository subcategoryRepo;

    @Autowired
    private CategoryRepository categoryRepo;

    // Convert DTO to Entity
    private Subcategory toEntity(SubcategoryDTO dto) {
        Subcategory entity = new Subcategory();
        entity.setSubcategoryId(dto.getSubcategoryId());
        entity.setCategoryId(dto.getCategoryId());
        entity.setSubcategoryName(dto.getSubcategoryName());
        entity.setSubcategoryDescription(dto.getSubcategoryDescription());
        entity.setSubcategoryActive(dto.getSubcategoryActive());
        entity.setCreatedBy(dto.getCreatedBy());
        entity.setCreatedOn(dto.getCreatedOn());
        entity.setModifiedBy(dto.getModifiedBy());
        entity.setModifiedOn(dto.getModifiedOn());
        return entity;
    }

    // Convert Entity to DTO
    private SubcategoryDTO toDTO(Subcategory entity) {
        SubcategoryDTO dto = new SubcategoryDTO();
        dto.setSubcategoryId(entity.getSubcategoryId());
        dto.setCategoryId(entity.getCategoryId());
        dto.setSubcategoryName(entity.getSubcategoryName());
        dto.setSubcategoryDescription(entity.getSubcategoryDescription());
        dto.setSubcategoryActive(entity.isSubcategoryActive());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedOn(entity.getCreatedOn());
        dto.setModifiedBy(entity.getModifiedBy());
        dto.setModifiedOn(entity.getModifiedOn());
        return dto;
    }

    @Override
    public SubcategoryDTO add(SubcategoryDTO dto) {
        Subcategory entity = toEntity(dto);
        entity.setCreatedOn(java.time.LocalDateTime.now());
        Subcategory saved = subcategoryRepo.save(entity);
        return toDTO(saved);
    }

    @Override
    public SubcategoryDTO update(SubcategoryDTO dto) {
        Optional<Subcategory> existing = subcategoryRepo.findById(dto.getSubcategoryId());
        if (existing.isPresent()) {
            Subcategory entity = toEntity(dto);
            entity.setModifiedOn(java.time.LocalDateTime.now());
            Subcategory updated = subcategoryRepo.save(entity);
            return toDTO(updated);
        } else {
            throw new RuntimeException("Subcategory not found: " + dto.getSubcategoryId());
        }
    }

    @Override
    public void delete(Integer id) {
        subcategoryRepo.deleteById(id);
    }

    @Override
    public SubcategoryDTO findById(Integer id) {
        Optional<Subcategory> opt = subcategoryRepo.findById(id);
        if (opt.isPresent()) {
            return toDTO(opt.get());
        }
        throw new RuntimeException("Subcategory not found: " + id);
    }

    @Override
    public List<Object[]> findAll() {
        List<Object[]> list = new ArrayList<>();
        Iterable<Subcategory> subcategories = subcategoryRepo.findAll();
        list=subcategoryRepo.getGrid();
       
        return list;
    }
    
    @Override
    public List<Map<String, Object>> getActiveCategories() {
        List<CategoryDTO> list = categoryRepo.getActiveCategories();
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
    public List<Map<String, Object>> getActiveSubcategories() {
        List<SubcategoryDTO> list = subcategoryRepo.getActiveSubcategories();
        List<Map<String, Object>> result = new ArrayList<>();

        for (SubcategoryDTO item : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getSubcategoryId());
            map.put("name", item.getSubcategoryName());
            result.add(map);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getActiveSubcategoriesByCategoryId(Integer categoryId) {
        List<Subcategory> list = subcategoryRepo.findActiveSubcategoriesByCategoryId(categoryId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Subcategory item : list) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getSubcategoryId());
            map.put("name", item.getSubcategoryName());
            result.add(map);
        }
        return result;
    }

    
    @Override
    public boolean isDuplicate(String subcategoryName) {
        Subcategory existing = subcategoryRepo.findBySubcategoryName(subcategoryName);
        return existing != null;
    }

    @Override
    public boolean isDuplicateForUpdate(String subcategoryName, Integer subcategoryId) {
        Subcategory existing = subcategoryRepo.findBySubcategoryName(subcategoryName);
        if (existing != null) {
            Integer existingId = existing.getSubcategoryId();
            if (!existingId.equals(subcategoryId)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public byte[] exportFilteredSubcategoryExcel(String search) throws IOException {
        try {
            List<Object[]> results;

            if (search != null && !search.trim().isEmpty()) {
                results = subcategoryRepo.searchSubcategories(search);
                System.out.println("Filtered rows: " + results.size());
            } else {
                results = subcategoryRepo.getGrid();
                System.out.println("All rows: " + results.size());
            }

            XSSFWorkbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Subcategory Data");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Subcategory ID");
            headerRow.createCell(1).setCellValue("Category Name");
            headerRow.createCell(2).setCellValue("Subcategory Name");
            headerRow.createCell(3).setCellValue("Description");
            headerRow.createCell(4).setCellValue("Active");

            int rowNum = 1;
            for (Object[] row : results) {
                Row excelRow = sheet.createRow(rowNum++);
                excelRow.createCell(0).setCellValue(row[0] != null ? row[0].toString() : "");
                excelRow.createCell(1).setCellValue(row[1] != null ? row[1].toString() : "");
                excelRow.createCell(2).setCellValue(row[2] != null ? row[2].toString() : "");
                excelRow.createCell(3).setCellValue(row[3] != null ? row[3].toString() : "");
                excelRow.createCell(4).setCellValue(row[4] != null ? row[4].toString() : "");
            }

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            workbook.close();
            return outputStream.toByteArray();

        } catch (Exception e) {
            System.err.println("Excel Export Error: " + e.getMessage());
            e.printStackTrace();
            throw new IOException("Error exporting Excel: " + e.getMessage(), e);
        }
    }


}