package com.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.product.dto.CategoryDTO;
import com.product.entity.Category;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Integer> {
	
	@Query("SELECT new com.product.dto.CategoryDTO(c.categoryId, c.categoryName) FROM Category c WHERE c.categoryActive = true")
	List<CategoryDTO> getActiveCategories();

    boolean existsByCategoryNameIgnoreCase(String categoryName); // 🔁 Duplicate check 
    
    @Query("SELECT c FROM Category c WHERE " +
    	       "CAST(c.categoryId AS string) LIKE %:search% OR " +
    	       "LOWER(c.categoryName) LIKE %:search% OR " +
    	       "LOWER(c.categoryDescription) LIKE %:search% OR " +
    	       "LOWER(CAST(c.categoryActive AS string)) LIKE %:search%")
    	List<Category> findBySearchText(@Param("search") String search);

}
