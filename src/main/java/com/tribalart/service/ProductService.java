package com.tribalart.service;

import com.tribalart.model.Product;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

public interface ProductService {
    Product addProduct(Long artisanId, String name, String description, Double price, String category, Integer stockQuantity, MultipartFile image);
    Product getProductById(Long id);
    List<Product> getAllProducts();
    List<Product> getApprovedProducts();
    List<Product> searchProducts(String keyword);
    List<Product> getProductsByArtisan(Long artisanId);
    List<Product> getPendingProducts();
    Product approveProduct(Long productId, String message);
    Product rejectProduct(Long productId, String message);
    Product updateProduct(Long productId, String name, String description, Double price, String category, Integer stockQuantity, MultipartFile image);
    void deleteProduct(Long productId);
    Map<String, Object> getArtisanDashboardStats(Long artisanId);
    byte[] getProductImage(Long productId);
}
