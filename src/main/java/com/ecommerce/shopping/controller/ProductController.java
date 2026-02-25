package com.ecommerce.shopping.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.shopping.model.Product;
import com.ecommerce.shopping.service.ProductService;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @GetMapping("/products")
    public String products(
            @RequestParam(required = false) String category,
            Model model) {
        
        List<Product> products;
        List<String> categories = productService.getAllCategories();
        
        if (category != null && !category.isEmpty()) {
            products = productService.getProductsByCategory(category);
            model.addAttribute("selectedCategory", category);
        } else {
            products = productService.getAllProducts();
        }
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categories);
        model.addAttribute("content", "products");
        
        return "layout";
    }
    
    @GetMapping("/product/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        Optional<Product> productOpt = productService.getProductById(id);
        
        if (productOpt.isPresent()) {
            Product product = productOpt.get();
            model.addAttribute("product", product);
            
            // Get related products (same category, exclude current)
            List<Product> relatedProducts = productService.getProductsByCategory(product.getCategory())
                    .stream()
                    .filter(p -> !p.getId().equals(id))
                    .limit(4)
                    .collect(Collectors.toList());
            
            model.addAttribute("relatedProducts", relatedProducts);
        } else {
            return "redirect:/products";
        }
        
        model.addAttribute("content", "product-detail");
        return "layout";
    }
    
    @GetMapping("/search")
    public String search(@RequestParam String keyword, Model model) {
        List<Product> results = productService.searchProducts(keyword);
        model.addAttribute("products", results);
        model.addAttribute("keyword", keyword);
        model.addAttribute("content", "search");
        return "layout";
    }
}