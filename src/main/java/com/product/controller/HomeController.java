package com.product.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
	@GetMapping("/index")
    public String getindexUrl() {
        return "index";  
    }
	
	@GetMapping("/signup")
    public String getsignupUrl() {
        return "signup";  
    }
	
	@GetMapping("/product_master")
    public String getproduct_masterUrl() {
        return "product_master";  
    }
	
	@GetMapping("/category_master")
    public String getcategory_masterUrl() {
        return "category_master";  
    }
	
	@GetMapping("/sub_category_master")
    public String getsub_category_masterUrl() {
        return "sub_category_master";  
    }
}

