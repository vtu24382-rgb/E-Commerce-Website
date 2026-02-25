package com.ecommerce.shopping.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.ecommerce.shopping.service.ProductService;

@Controller
public class HomeController {
    
    @Autowired
    private ProductService productService;
    
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("newArrivals", productService.getNewArrivals());
        model.addAttribute("categories", productService.getAllCategories());
        model.addAttribute("content", "index");
        return "layout";
    }
}