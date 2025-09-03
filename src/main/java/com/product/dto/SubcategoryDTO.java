package com.product.dto;

import java.time.LocalDateTime;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SubcategoryDTO {

    private int subcategoryId;
    
    private Integer categoryId;
    private String categoryName;
    
	@NotBlank(message = "Subcategory name is required")
    private String subcategoryName;

    private String subcategoryDescription;

    @NotNull(message = "Active status is required")
    private Boolean subcategoryActive;

    private int createdBy;
    private LocalDateTime createdOn;
    private int modifiedBy;
    private LocalDateTime modifiedOn;
    
    public SubcategoryDTO(int subcategoryId, String subcategoryName) {
        this.subcategoryId = subcategoryId;
        this.subcategoryName = subcategoryName;
    }
    
	public SubcategoryDTO() {
		// TODO Auto-generated constructor stub
	}

	public int getSubcategoryId() {
		return subcategoryId;
	}
	public void setSubcategoryId(int subcategoryId) {
		this.subcategoryId = subcategoryId;
	}

	public Integer getCategoryId() {
	    return categoryId;
	}

	public void setCategoryId(Integer categoryId) {
	    this.categoryId = categoryId;
	}
	public String getCategoryName() {
		return categoryName;
	}

	public void setCategoryName(String categoryName) {
		this.categoryName = categoryName;
	}
	public String getSubcategoryName() {
		return subcategoryName;
	}
	public void setSubcategoryName(String subcategoryName) {
		this.subcategoryName = subcategoryName;
	}
	public String getSubcategoryDescription() {
		return subcategoryDescription;
	}
	public void setSubcategoryDescription(String subcategoryDescription) {
		this.subcategoryDescription = subcategoryDescription;
	}
	public Boolean getSubcategoryActive() {
		return subcategoryActive;
	}
	public void setSubcategoryActive(Boolean subcategoryActive) {
		this.subcategoryActive = subcategoryActive;
	}
	public int getCreatedBy() {
		return createdBy;
	}
	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}
	public LocalDateTime getCreatedOn() {
		return createdOn;
	}
	public void setCreatedOn(LocalDateTime createdOn) {
		this.createdOn = createdOn;
	}
	public int getModifiedBy() {
		return modifiedBy;
	}
	public void setModifiedBy(int modifiedBy) {
		this.modifiedBy = modifiedBy;
	}
	public LocalDateTime getModifiedOn() {
		return modifiedOn;
	}
	public void setModifiedOn(LocalDateTime modifiedOn) {
		this.modifiedOn = modifiedOn;
	}    
}
