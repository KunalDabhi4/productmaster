package com.product.entity;

import jakarta.persistence.*;
import java.sql.Timestamp;

@Entity
@Table(name = "product")
public class ProductMaster {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int productId;
    private String productName;
    private String productDescription;
    private int CategoryId;
    private int SubCategoryId;
    private String productPrice;
    private String productManufactureDate;
    private String productSerialNo;
    private String productWarrantySupport;
    private String productImage;
    private String productCondition;
    private String productColor;
    private String productDiscount;
    private String productValidFrom;
    private String productValidTo;
    private boolean productActive;
    private int createdBy;
    private Timestamp createdOn;
    private int modifiedBy;
    private Timestamp modifiedOn;
	public int getProductId() {
		return productId;
	}
	public void setProductId(int productId) {
		this.productId = productId;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public String getProductDescription() {
		return productDescription;
	}
	public void setProductDescription(String productDescription) {
		this.productDescription = productDescription;
	}
	public int getCategoryId() {
		return CategoryId;
	}
	public void setCategoryId(int CategoryId) {
		this.CategoryId = CategoryId;
	}
	public int getSubCategoryId() {
		return SubCategoryId;
	}
	public void setSubCategoryId(int SubCategoryId) {
		this.SubCategoryId = SubCategoryId;
	}
	public String getProductPrice() {
		return productPrice;
	}
	public void setProductPrice(String productPrice) {
		this.productPrice = productPrice;
	}
	public String getProductManufactureDate() {
		return productManufactureDate;
	}
	public void setProductManufactureDate(String productManufactureDate) {
		this.productManufactureDate = productManufactureDate;
	}
	public String getProductSerialNo() {
		return productSerialNo;
	}
	public void setProductSerialNo(String productSerialNo) {
		this.productSerialNo = productSerialNo;
	}
	public String getProductWarrantySupport() {
		return productWarrantySupport;
	}
	public void setProductWarrantySupport(String productWarrantySupport) {
		this.productWarrantySupport = productWarrantySupport;
	}
	public String getProductImage() {
		return productImage;
	}
	public void setProductImage(String productImage) {
		this.productImage = productImage;
	}
	public String getProductCondition() {
		return productCondition;
	}
	public void setProductCondition(String productCondition) {
		this.productCondition = productCondition;
	}
	public String getProductColor() {
		return productColor;
	}
	public void setProductColor(String productColor) {
		this.productColor = productColor;
	}
	public String getProductDiscount() {
		return productDiscount;
	}
	public void setProductDiscount(String productDiscount) {
		this.productDiscount = productDiscount;
	}
	public String getProductValidFrom() {
		return productValidFrom;
	}
	public void setProductValidFrom(String productValidFrom) {
		this.productValidFrom = productValidFrom;
	}
	public String getProductValidTo() {
		return productValidTo;
	}
	public void setProductValidTo(String productValidTo) {
		this.productValidTo = productValidTo;
	}
	public boolean isProductActive() {
		return productActive;
	}
	public void setProductActive(boolean productActive) {
		this.productActive = productActive;
	}
	public int getCreatedBy() {
		return createdBy;
	}
	public void setCreatedBy(int createdBy) {
		this.createdBy = createdBy;
	}
	public Timestamp getCreatedOn() {
		return createdOn;
	}
	public void setCreatedOn(Timestamp createdOn) {
		this.createdOn = createdOn;
	}
	public int getModifiedBy() {
		return modifiedBy;
	}
	public void setModifiedBy(int modifiedBy) {
		this.modifiedBy = modifiedBy;
	}
	public Timestamp getModifiedOn() {
		return modifiedOn;
	}
	public void setModifiedOn(Timestamp modifiedOn) {
		this.modifiedOn = modifiedOn;
	}
}
