package com.tribalart.service.impl;

import com.tribalart.model.Product;
import com.tribalart.model.Product.ProductStatus;
import com.tribalart.model.User;
import com.tribalart.repository.OrderRepository;
import com.tribalart.repository.ProductRepository;
import com.tribalart.repository.UserRepository;
import com.tribalart.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public Product addProduct(Long artisanId, String name, String description, Double price, String category, Integer stockQuantity, MultipartFile image) {
        User artisan = userRepository.findById(artisanId)
                .orElseThrow(() -> new RuntimeException("Artisan not found"));

        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setStockQuantity(stockQuantity != null ? stockQuantity : 1);
        product.setArtisan(artisan);
        product.setStatus(ProductStatus.PENDING);

        if (image != null && !image.isEmpty()) {
            try {
                product.setImage(image.getBytes());
                product.setImageName(image.getOriginalFilename());
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image");
            }
        }
        return productRepository.save(product);
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getApprovedProducts() {
        return productRepository.findByStatusAndStockQuantityGreaterThan(ProductStatus.APPROVED, 0);
    }

    @Override
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getApprovedProducts();
        }
        return productRepository.searchApprovedProducts(Product.ProductStatus.APPROVED, keyword.trim());
    }

    @Override
    public List<Product> getProductsByArtisan(Long artisanId) {
        return productRepository.findByArtisanId(artisanId);
    }

    @Override
    public List<Product> getPendingProducts() {
        return productRepository.findByStatus(ProductStatus.PENDING);
    }

    @Override
    public Product approveProduct(Long productId, String message) {
        Product product = getProductById(productId);
        product.setStatus(ProductStatus.APPROVED);
        product.setReviewMessage(message);
        return productRepository.save(product);
    }

    @Override
    public Product rejectProduct(Long productId, String message) {
        Product product = getProductById(productId);
        product.setStatus(ProductStatus.REJECTED);
        product.setReviewMessage(message);
        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long productId, String name, String description, Double price, String category, Integer stockQuantity, MultipartFile image) {
        Product product = getProductById(productId);
        if (name != null) product.setName(name);
        if (description != null) product.setDescription(description);
        if (price != null) product.setPrice(price);
        if (category != null) product.setCategory(category);
        if (stockQuantity != null) product.setStockQuantity(stockQuantity);
        if (image != null && !image.isEmpty()) {
            try {
                product.setImage(image.getBytes());
                product.setImageName(image.getOriginalFilename());
            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image");
            }
        }
        product.setStatus(ProductStatus.PENDING);
        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long productId) {
        productRepository.deleteById(productId);
    }

    @Override
    public Map<String, Object> getArtisanDashboardStats(Long artisanId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productRepository.countByArtisanId(artisanId));
        stats.put("approvedProducts", productRepository.countByArtisanIdAndStatus(artisanId, ProductStatus.APPROVED));
        stats.put("pendingProducts", productRepository.countByArtisanIdAndStatus(artisanId, ProductStatus.PENDING));
        stats.put("rejectedProducts", productRepository.countByArtisanIdAndStatus(artisanId, ProductStatus.REJECTED));
        stats.put("totalSold", orderRepository.countSoldByArtisanId(artisanId));
        stats.put("totalIncome", orderRepository.totalIncomeByArtisanId(artisanId));
        return stats;
    }

    @Override
    public byte[] getProductImage(Long productId) {
        Product product = getProductById(productId);
        return product.getImage();
    }
}
