package com.product.repository;

import com.product.dto.ProductDTO;
import com.product.entity.ProductMaster;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductMasterRepository extends JpaRepository<ProductMaster, Integer> {
	
    ProductMaster findByProductName(String productName);
	
	@Query(value = """
	        SELECT 
	            p.product_id,
	            p.product_name,
	            p.product_description,
	            c.category_name,
	            s.subcategory_name,
	            p.product_price,
	            p.product_manufacture_date,
	            p.product_serial_no,
	            p.product_warranty_support,
	            p.product_image,
	            p.product_condition,
	            p.product_color,
	            p.product_discount,
	            p.product_valid_from,
	            p.product_valid_to,
	            p.product_active
	        FROM product p
	        JOIN category c ON p.product_category = c.category_id
	        JOIN subcategory s ON p.product_sub_category = s.subcategory_id
	        WHERE c.active = 'Yes' AND s.active = 'Yes'
	    """, nativeQuery = true)
	    List<Object[]> fetchProductWithActiveCategoryAndSubcategory();
	    
	    @Query(value = "Select p.product_id,p.product_name,p.product_description,p.product_active,p.product_image,p.product_price,p.product_discount,c.category_name FROM product p JOIN category c ON c.category_id=p.category_id",nativeQuery = true)
	    List<Object[]> getGrid();
	    
	    @Query(value = "Select p.product_id,p.product_name,p.product_discription,p.product_active,p.product_image,p.product_price,p.product_discount,sc.subcategory_name FROM product p JOIN subcategory sc ON sc.subcategory_id=p.subcategory_id",nativeQuery = true)
	    List<Object[]> getsubGrid();

	    List<ProductDTO> findByProductNameContainingIgnoreCase(String name);
	    
	    @Query(value = """
	            SELECT 
	                p.product_id, 
	                p.product_name, 
	                p.product_description, 
	                p.product_active, 
	                p.product_image, 
	                p.product_price, 
	                p.product_discount, 
	                c.category_name
	            FROM product p
	            JOIN category c ON c.category_id = p.category_id
	            WHERE 
	                (:search IS NULL OR 
	                 CAST(p.product_id AS TEXT) ILIKE CONCAT('%', :search, '%') OR
	                 LOWER(p.product_name) ILIKE CONCAT('%', :search, '%') OR
	                 LOWER(p.product_description) ILIKE CONCAT('%', :search, '%') OR
	                 LOWER(p.product_discount) ILIKE CONCAT('%', :search, '%') OR
	                 LOWER(c.category_name) ILIKE CONCAT('%', :search, '%') OR
	                 CAST(p.product_price AS TEXT) ILIKE CONCAT('%', :search, '%') OR
	                 CAST(p.product_active AS TEXT) ILIKE CONCAT('%', :search, '%'))
	            """, nativeQuery = true)
	    List<Object[]> searchProductsForExcel(@Param("search") String search);


}
