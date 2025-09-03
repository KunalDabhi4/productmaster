package com.product.dto;

public class ProductDTO {
    private int productId;
    private String productName;
    private String productDescription;
    private int CategoryId;
    private int SubCategoryId;
    private String CategoryName;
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
    
    
    
	public ProductDTO() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ProductDTO(int productId, String productName, String productDescription, String categoryName, String productPrice,
			String productImage, String productDiscount, boolean productActive) {
		super();
		this.productId = productId;
		this.productName = productName;
		this.productDescription = productDescription;
		this.CategoryName = categoryName;
		this.productPrice = productPrice;
		this.productImage = productImage;
		this.productDiscount = productDiscount;
		this.productActive = productActive;
	}
    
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
	
	public String getCategoryName() {
		return CategoryName;
	}
	public void setCategoryName(String CategoryName) {
		this.CategoryName = CategoryName;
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
}
