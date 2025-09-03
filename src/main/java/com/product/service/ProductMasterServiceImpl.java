package com.product.service;

import com.product.dto.CategoryDTO;
import com.product.dto.ProductDTO;
import com.product.dto.SubcategoryDTO;
import com.product.entity.ProductMaster;
import com.product.repository.CategoryRepository;
import com.product.repository.ProductMasterRepository;
import com.product.repository.SubcategoryRepository;

import org.apache.commons.io.output.ByteArrayOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ProductMasterServiceImpl implements ProductMasterService {
	
    @Autowired
    private ProductMasterRepository productMasterRepo;
    
    @Autowired
    private CategoryRepository categoryRepo;
    
    @Autowired
    private SubcategoryRepository subcategoryRepo;

    private ProductMaster toEntity(ProductDTO dto) {
        ProductMaster entity = new ProductMaster();
        entity.setProductId(dto.getProductId());
        entity.setProductName(dto.getProductName());
        entity.setProductDescription(dto.getProductDescription());
        entity.setCategoryId(dto.getCategoryId());
        entity.setSubCategoryId(dto.getSubCategoryId());
        entity.setProductPrice(dto.getProductPrice());
        entity.setProductManufactureDate(dto.getProductManufactureDate());
        entity.setProductSerialNo(dto.getProductSerialNo());
        entity.setProductWarrantySupport(dto.getProductWarrantySupport());
        entity.setProductImage(dto.getProductImage());
        entity.setProductCondition(dto.getProductCondition());
        entity.setProductColor(dto.getProductColor());
        entity.setProductDiscount(dto.getProductDiscount());
        entity.setProductValidFrom(dto.getProductValidFrom());
        entity.setProductValidTo(dto.getProductValidTo());
        entity.setProductActive(dto.isProductActive());
        return entity;
    }

    private ProductDTO toDTO(ProductMaster entity) {
        ProductDTO dto = new ProductDTO();
        dto.setProductId(entity.getProductId());
        dto.setProductName(entity.getProductName());
        dto.setProductDescription(entity.getProductDescription());
        dto.setCategoryId(entity.getCategoryId());
        dto.setSubCategoryId(entity.getSubCategoryId());
        dto.setProductPrice(entity.getProductPrice());
        dto.setProductManufactureDate(entity.getProductManufactureDate());
        dto.setProductSerialNo(entity.getProductSerialNo());
        dto.setProductWarrantySupport(entity.getProductWarrantySupport());
        dto.setProductImage(entity.getProductImage());
        dto.setProductCondition(entity.getProductCondition());
        dto.setProductColor(entity.getProductColor());
        dto.setProductDiscount(entity.getProductDiscount());
        dto.setProductValidFrom(entity.getProductValidFrom());
        dto.setProductValidTo(entity.getProductValidTo());
        dto.setProductActive(entity.isProductActive());
        return dto;
    }

    @Override
    public ProductDTO add(ProductDTO dto) {
        ProductMaster entity = toEntity(dto);
        ProductMaster saved = productMasterRepo.save(entity);
        return toDTO(saved);
    }

    @Override
    public ProductDTO update(ProductDTO dto) {
        Optional<ProductMaster> existing = productMasterRepo.findById(dto.getProductId());
        if (existing.isPresent()) {
            ProductMaster entity = toEntity(dto);
            ProductMaster updated = productMasterRepo.save(entity);
            return toDTO(updated);
        } else {
            throw new RuntimeException("Product not found: " + dto.getProductId());
        }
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
    public void delete(Integer id) {
        productMasterRepo.deleteById(id);
    }
    
    @Override
    public ProductDTO findById(Integer id) {
        Optional<ProductMaster> opt = productMasterRepo.findById(id);
        if (opt.isPresent()) {
            return toDTO(opt.get());
        }
        throw new RuntimeException("Product not found: " + id);
    }

    @Override
    public List<Object[]> findAll() {
        List<Object[]> list = new ArrayList<>();
        Iterable<ProductMaster> products = productMasterRepo.findAll();
        list=productMasterRepo.getGrid();
        return list;
    }

    @Override
    public boolean isDuplicate(String productName) {
        ProductMaster existing = productMasterRepo.findByProductName(productName);
        return existing != null;
    }

    @Override
    public boolean isDuplicateForUpdate(String productName, Integer productId) {
        ProductMaster existing = productMasterRepo.findByProductName(productName);
        if (existing != null) {
            Integer existingId = existing.getProductId();
            if (!existingId.equals(productId)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<ProductDTO> getAllActiveProductsWithCategoryAndSubcategory() {
        List<Object[]> data = productMasterRepo.fetchProductWithActiveCategoryAndSubcategory();
        List<ProductDTO> dtoList = new ArrayList<>();

        for (Object[] obj : data) {
            ProductDTO dto = new ProductDTO();
            dto.setProductId((Integer) obj[0]);
            dto.setProductName((String) obj[1]);
            dto.setProductDescription((String) obj[2]);
            dto.setCategoryId((int) obj[3]);
            dto.setSubCategoryId((int) obj[4]);
            dto.setProductPrice((String) obj[5]);
            dto.setProductManufactureDate((String) obj[6]);
            dto.setProductSerialNo((String) obj[7]);
            dto.setProductWarrantySupport((String) obj[8]);
            dto.setProductImage((String) obj[9]);
            dto.setProductCondition((String) obj[10]);
            dto.setProductColor((String) obj[11]);
            dto.setProductDiscount((String) obj[12]);
            dto.setProductValidFrom((String) obj[13]);
            dto.setProductValidTo((String) obj[14]);
            dto.setProductActive((Boolean) obj[15]);

            dtoList.add(dto);
        }

        return dtoList;
    }
    
    @Override
    public byte[] exportFilteredProductExcel(String search) throws IOException {
        try {
            List<Object[]> results;

            if (search != null && !search.trim().isEmpty()) {
                results = productMasterRepo.searchProductsForExcel(search);
                System.out.println("Filtered rows: " + results.size());
            } else {
                results = productMasterRepo.getGrid();
                System.out.println("All rows: " + results.size());
            }

            XSSFWorkbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("Product Data");

            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Product ID");
            headerRow.createCell(1).setCellValue("Product Name");
            headerRow.createCell(2).setCellValue("Description");
            headerRow.createCell(3).setCellValue("Active");
            headerRow.createCell(4).setCellValue("Image");
            headerRow.createCell(5).setCellValue("Price");
            headerRow.createCell(6).setCellValue("Discount");
            headerRow.createCell(7).setCellValue("Category Name");

            int rowNum = 1;
            for (Object[] row : results) {
                Row excelRow = sheet.createRow(rowNum++);
                excelRow.createCell(0).setCellValue(row[0] != null ? row[0].toString() : "");
                excelRow.createCell(1).setCellValue(row[1] != null ? row[1].toString() : "");
                excelRow.createCell(2).setCellValue(row[2] != null ? row[2].toString() : "");
                excelRow.createCell(3).setCellValue(row[3] != null ? row[3].toString() : "");
                excelRow.createCell(4).setCellValue(row[4] != null ? row[4].toString() : "");
                excelRow.createCell(5).setCellValue(row[5] != null ? row[5].toString() : "");
                excelRow.createCell(6).setCellValue(row[6] != null ? row[6].toString() : "");
                excelRow.createCell(7).setCellValue(row[7] != null ? row[7].toString() : "");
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
