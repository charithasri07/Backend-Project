package com.tribalart.service.impl;

import com.tribalart.model.*;
import com.tribalart.repository.CartRepository;
import com.tribalart.repository.OrderRepository;
import com.tribalart.repository.ProductRepository;
import com.tribalart.repository.UserRepository;
import com.tribalart.service.CartService;
import com.tribalart.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartService cartService;

    @Override
    @Transactional
    public OrderEntity placeOrder(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        OrderEntity order = new OrderEntity();
        order.setCustomer(customer);
        order.setTotalAmount(cart.getTotalAmount());

        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPriceAtPurchase(cartItem.getProduct().getPrice());
            order.getItems().add(orderItem);

            Product product = cartItem.getProduct();
            if (product.getStockQuantity() < cartItem.getQuantity()) {
                throw new RuntimeException("Insufficient stock for " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        OrderEntity savedOrder = orderRepository.save(order);
        cartService.clearCart(customerId);
        return savedOrder;
    }

    @Override
    public List<OrderEntity> getOrdersByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId);
    }

    @Override
    public OrderEntity getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @Override
    public Map<String, Object> getCustomerOrderStats(Long customerId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrders", orderRepository.countByCustomerId(customerId));
        List<OrderEntity> orders = orderRepository.findByCustomerIdOrderByOrderDateDesc(customerId);
        double totalSpent = orders.stream().mapToDouble(OrderEntity::getTotalAmount).sum();
        int totalItems = orders.stream().flatMapToInt(o -> o.getItems().stream().mapToInt(OrderItem::getQuantity)).sum();
        stats.put("totalSpent", totalSpent);
        stats.put("totalItemsBought", totalItems);
        return stats;
    }
}
