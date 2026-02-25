package com.ecommerce.shopping.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.ecommerce.shopping.model.Product;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Find products by category
    List<Product> findByCategory(String category);
    
    // Find products by brand
    List<Product> findByBrand(String brand);
    
    // Search products by name or description
    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchProducts(@Param("keyword") String keyword);
    
    // Get all distinct categories
    @Query("SELECT DISTINCT p.category FROM Product p")
    List<String> findAllCategories();
    
    // Get new arrivals (latest 10 products)
    List<Product> findTop10ByOrderByCreatedAtDesc();
    
    // Filter products by category and price range
    @Query("SELECT p FROM Product p WHERE (:category IS NULL OR p.category = :category) AND p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByCategoryAndPriceBetween(@Param("category") String category, @Param("minPrice") Double minPrice, @Param("maxPrice") Double maxPrice);
    
    // Get brands by category
    @Query("SELECT DISTINCT p.brand FROM Product p WHERE p.category = :category")
    List<String> findBrandsByCategory(@Param("category") String category);
}