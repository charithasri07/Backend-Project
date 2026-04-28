package com.tribalart.repository;

import com.tribalart.model.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<OrderEntity, Long> {
    List<OrderEntity> findByCustomerIdOrderByOrderDateDesc(Long customerId);

    @Query("SELECT COUNT(o) FROM OrderEntity o WHERE o.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);

    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi JOIN oi.order o JOIN oi.product p WHERE p.artisan.id = :artisanId")
    long countSoldByArtisanId(@Param("artisanId") Long artisanId);

    @Query("SELECT COALESCE(SUM(oi.priceAtPurchase * oi.quantity), 0) FROM OrderItem oi JOIN oi.order o JOIN oi.product p WHERE p.artisan.id = :artisanId")
    double totalIncomeByArtisanId(@Param("artisanId") Long artisanId);
}
