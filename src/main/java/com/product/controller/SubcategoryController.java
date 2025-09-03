package com.product.controller;

import com.product.dto.SubcategoryDTO;
import com.product.service.CategoryService;
import com.product.service.SubcategoryService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subcategory")
public class SubcategoryController {

    @Autowired
    private SubcategoryService subcategoryService;

    @Autowired
    private CategoryService categoryService;
    
    @GetMapping("/category/active")
    public ResponseEntity<List<Map<String, Object>>> getActiveCategories() {
        List<Map<String, Object>> data = categoryService.getActiveCategories();
        return new ResponseEntity<>(data, HttpStatus.OK);
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<Map<String, Object>>> getActiveSubcategories() {
        List<Map<String, Object>> data = subcategoryService.getActiveSubcategories();
        return new ResponseEntity<>(data, HttpStatus.OK);
    }
    
    @GetMapping("/list")
    public List<Object[]> listAll() {
        return subcategoryService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubcategoryDTO> findById(@PathVariable Integer id) {
        try {
            SubcategoryDTO dto = subcategoryService.findById(id);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException ex) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/save")
    public ResponseEntity<String> save(@Valid @RequestBody SubcategoryDTO dto) {
        if (subcategoryService.isDuplicate(dto.getSubcategoryName())) {
            return ResponseEntity.badRequest().body("Subcategory name already exists.");
        }
        subcategoryService.add(dto);
        return ResponseEntity.ok("Subcategory saved successfully.");
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<String> update(@PathVariable Integer id, @Valid @RequestBody SubcategoryDTO dto) {
        dto.setSubcategoryId(id);
        if (subcategoryService.isDuplicateForUpdate(dto.getSubcategoryName(), id)) {
            return ResponseEntity.badRequest().body("Subcategory name already exists.");
        }
        subcategoryService.update(dto);
        return ResponseEntity.ok("Subcategory updated successfully.");
    }

    @DeleteMapping("/delete/{id}")
    public void delete(@PathVariable Integer id) {
        subcategoryService.delete(id);
    }
    
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportSubcategoryExcel(@RequestParam(required = false) String search) throws IOException {
        System.out.println("Excel export called with search: " + search); // debug

        byte[] excelData = subcategoryService.exportFilteredSubcategoryExcel(search);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "subcategory.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(excelData);
    }
}
