package com.product.controller;

import com.product.dto.ProductDTO;
import com.product.service.CategoryService;
import com.product.service.ProductMasterService;
import com.product.service.SubcategoryService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/product")
public class ProductMasterController {
    
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private SubcategoryService subcategoryService;
    
    @Autowired
    private ProductMasterService productMasterService;

    @GetMapping("/list")
    public List<Object[]> listAll() {
        return productMasterService.findAll();
    }
    
    @GetMapping("/category/active")
    public ResponseEntity<List<Map<String, Object>>> getActiveCategories() {
        List<Map<String, Object>> data = categoryService.getActiveCategories();
        return ResponseEntity.ok(data);
    }
    
    @GetMapping("/subcategory/active")
    public ResponseEntity<List<Map<String, Object>>> getActiveSubcategories() {
        List<Map<String, Object>> data = subcategoryService.getActiveSubcategories();
        return ResponseEntity.ok(data);
    }
    
    @GetMapping("/subcategory/active/{categoryId}")
    public ResponseEntity<List<Map<String, Object>>> getActiveSubcategoriesByCategory(@PathVariable Integer categoryId) {
        List<Map<String, Object>> data = subcategoryService.getActiveSubcategoriesByCategoryId(categoryId);
        return ResponseEntity.ok(data);
    }

    @GetMapping("/active")
    public List<ProductDTO> getAllActiveProducts() {
        return productMasterService.getAllActiveProductsWithCategoryAndSubcategory();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO> findById(@PathVariable Integer id) {
        try {
            ProductDTO dto = productMasterService.findById(id);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping(value = "/save", consumes = {"multipart/form-data"})
    public ResponseEntity<String> saveProduct(
            @RequestParam int categoryId,
            @RequestParam int subCategoryId,
            @RequestParam String productName,
            @RequestParam String productDescription,
            @RequestParam String productPrice,
            @RequestParam String productSerialNo,
            @RequestParam String productManufactureDate,
            @RequestParam String productWarrantySupport,
            @RequestParam String productCondition,
            @RequestParam String productColor,
            @RequestParam String productDiscount,
            @RequestParam String productValidFrom,
            @RequestParam String productValidTo,
            @RequestParam Boolean productActive,
            @RequestParam(required = false) MultipartFile productImage
    ) {
        try {
            if (productMasterService.isDuplicate(productName)) {
                return ResponseEntity.badRequest().body("Product name already exists.");
            }

            String imageFileName = null;
            if (productImage != null && !productImage.isEmpty()) {
                String uploadDir = "E:/upload";
                imageFileName = System.currentTimeMillis() + "_" + productImage.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                try (InputStream inputStream = productImage.getInputStream()) {
                    Path filePath = uploadPath.resolve(imageFileName);
                    Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
            }

            ProductDTO product = new ProductDTO();
            product.setCategoryId(categoryId);
            product.setSubCategoryId(subCategoryId);
            product.setProductName(productName);
            product.setProductDescription(productDescription);
            product.setProductPrice(productPrice);
            product.setProductSerialNo(productSerialNo);
            product.setProductManufactureDate(productManufactureDate);
            product.setProductWarrantySupport(productWarrantySupport);
            product.setProductCondition(productCondition);
            product.setProductColor(productColor);
            product.setProductDiscount(productDiscount);
            product.setProductValidFrom(productValidFrom);
            product.setProductValidTo(productValidTo);
            product.setProductActive(productActive);

            if (imageFileName != null) {
                product.setProductImage(imageFileName);
            }

            productMasterService.add(product);
            return ResponseEntity.ok("Product saved successfully.");
        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error saving product image.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to save product.");
        }
    }

    @PostMapping(value = "/update/{id}", consumes = {"multipart/form-data"})
    public ResponseEntity<String> updateProduct(
            @PathVariable Integer id,
            @RequestParam int categoryId,
            @RequestParam int subCategoryId,
            @RequestParam String productName,
            @RequestParam String productDescription,
            @RequestParam String productPrice,
            @RequestParam String productSerialNo,
            @RequestParam String productManufactureDate,
            @RequestParam String productWarrantySupport,
            @RequestParam String productCondition,
            @RequestParam String productColor,
            @RequestParam String productDiscount,
            @RequestParam String productValidFrom,
            @RequestParam String productValidTo,
            @RequestParam(required = false, defaultValue = "false") Boolean productActive,
            @RequestParam(required = false) MultipartFile productImage
    ) {
        try {
            if (productMasterService.isDuplicateForUpdate(productName, id)) {
                return ResponseEntity.badRequest().body("Product name already exists.");
            }

            ProductDTO existing = productMasterService.findById(id);
            if (existing == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found.");
            }

            String imageFileName = existing.getProductImage();

            if (productImage != null && !productImage.isEmpty()) {
                String uploadDir = "E:/upload";
                imageFileName = System.currentTimeMillis() + "_" + productImage.getOriginalFilename();
                Path uploadPath = Paths.get(uploadDir);

                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                try (InputStream inputStream = productImage.getInputStream()) {
                    Path filePath = uploadPath.resolve(imageFileName);
                    Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
            }

            ProductDTO product = new ProductDTO();
            product.setProductId(id);
            product.setCategoryId(categoryId);
            product.setSubCategoryId(subCategoryId);
            product.setProductName(productName);
            product.setProductDescription(productDescription);
            product.setProductPrice(productPrice);
            product.setProductSerialNo(productSerialNo);
            product.setProductManufactureDate(productManufactureDate);
            product.setProductWarrantySupport(productWarrantySupport);
            product.setProductCondition(productCondition);
            product.setProductColor(productColor);
            product.setProductDiscount(productDiscount);
            product.setProductValidFrom(productValidFrom);
            product.setProductValidTo(productValidTo);
            product.setProductActive(productActive);
            product.setProductImage(imageFileName);

            productMasterService.update(product);
            return ResponseEntity.ok("Product updated successfully.");

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error uploading product image.");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update product.");
        }
    }
    
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> delete(@PathVariable Integer id) {
        productMasterService.delete(id);
        return ResponseEntity.ok("Product deleted successfully.");
    }

    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportProductExcel(@RequestParam(required = false) String search) throws IOException {
        System.out.println("Product Excel export called with search: " + search);

        byte[] excelData = productMasterService.exportFilteredProductExcel(search);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "products.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }

}

