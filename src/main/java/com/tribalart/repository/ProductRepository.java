package com.tribalart.repository;

import com.tribalart.model.Product;
import com.tribalart.model.Product.ProductStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByArtisanId(Long artisanId);
    List<Product> findByStatus(ProductStatus status);
    List<Product> findByStatusAndStockQuantityGreaterThan(ProductStatus status, int quantity);

    @Query("SELECT p FROM Product p WHERE p.status = :status AND p.stockQuantity > 0 AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Product> searchApprovedProducts(@Param("status") ProductStatus status, @Param("keyword") String keyword);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.artisan.id = :artisanId")
    long countByArtisanId(@Param("artisanId") Long artisanId);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.artisan.id = :artisanId AND p.status = :status")
    long countByArtisanIdAndStatus(@Param("artisanId") Long artisanId, @Param("status") ProductStatus status);
}
