package com.tribalart.service;

import com.tribalart.model.OrderEntity;

import java.util.List;
import java.util.Map;

public interface OrderService {
    OrderEntity placeOrder(Long customerId);
    List<OrderEntity> getOrdersByCustomer(Long customerId);
    OrderEntity getOrderById(Long orderId);
    Map<String, Object> getCustomerOrderStats(Long customerId);
}
