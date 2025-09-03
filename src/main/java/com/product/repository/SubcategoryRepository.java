package com.product.repository;

import com.product.dto.SubcategoryDTO;
import com.product.entity.Subcategory;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository

public interface SubcategoryRepository extends JpaRepository<Subcategory, Integer> {

    Subcategory findBySubcategoryName(String subcategoryName);

    Subcategory findBySubcategoryNameAndSubcategoryIdNot(String subcategoryName, Integer id);
    
    @Query("SELECT new com.product.dto.SubcategoryDTO(s.subcategoryId, s.subcategoryName) FROM Subcategory s WHERE s.subcategoryActive = true")
    List<SubcategoryDTO> getActiveSubcategories();
    
    @Query(value = "SELECT * FROM subcategory WHERE subcategory_active = 'Yes' AND category_id = :categoryId", nativeQuery = true)
    List<Subcategory> findActiveSubcategoriesByCategoryId(@Param("categoryId") Integer categoryId);
    
    @Query(value = "SELECT sc.subcategory_id, sc.subcategory_name, sc.subcategory_description, sc.subcategory_active, c.category_name FROM subcategory sc JOIN category c ON c.category_id = sc.category_id", nativeQuery = true)
    List<Object[]> getGrid();
    
    @Query(value = "SELECT sc.subcategory_id, c.category_name, sc.subcategory_name, sc.subcategory_description, sc.subcategory_active " +
            "FROM subcategory sc " +
            "JOIN category c ON c.category_id = sc.category_id " +
            "WHERE CAST(sc.subcategory_id AS TEXT) LIKE CONCAT('%', :keyword, '%') " +
            "OR LOWER(sc.subcategory_name) LIKE CONCAT('%', LOWER(:keyword), '%') " +
            "OR LOWER(sc.subcategory_description) LIKE CONCAT('%', LOWER(:keyword), '%') " +
            "OR LOWER(c.category_name) LIKE CONCAT('%', LOWER(:keyword), '%') " +
            "OR LOWER(CAST(sc.subcategory_active AS TEXT)) LIKE CONCAT('%', LOWER(:keyword), '%')",
            nativeQuery = true)
    List<Object[]> searchSubcategories(@Param("keyword") String keyword);
}
