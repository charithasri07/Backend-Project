package com.tribalart.service.impl;

import com.tribalart.model.*;
import com.tribalart.repository.CartRepository;
import com.tribalart.repository.OrderRepository;
import com.tribalart.repository.ProductRepository;
import com.tribalart.repository.UserRepository;
import com.tribalart.service.CartService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartService cartService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private User buildCustomer() {
        User u = new User();
        u.setId(1L);
        u.setEmail("customer@example.com");
        u.setRole(User.Role.CUSTOMER);
        u.setApproved(true);
        u.setActive(true);
        return u;
    }

    private Product buildProduct() {
        Product p = new Product();
        p.setId(5L);
        p.setName("Tribal Mask");
        p.setPrice(100.0);
        p.setStockQuantity(10);
        return p;
    }

    private Cart buildCartWithItem(User customer, Product product) {
        Cart cart = new Cart();
        cart.setId(1L);
        cart.setCustomer(customer);
        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(2);
        cart.getItems().add(item);
        return cart;
    }

    @Test
    void placeOrder_success_createsOrderAndClearsCart() {
        User customer = buildCustomer();
        Product product = buildProduct();
        Cart cart = buildCartWithItem(customer, product);
        OrderEntity savedOrder = new OrderEntity();
        savedOrder.setId(1L);
        savedOrder.setCustomer(customer);
        savedOrder.setTotalAmount(200.0);

        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(savedOrder);
        doNothing().when(cartService).clearCart(1L);

        OrderEntity result = orderService.placeOrder(1L);
        assertNotNull(result);
        verify(cartService).clearCart(1L);
    }

    @Test
    void placeOrder_emptyCart_throwsException() {
        User customer = buildCustomer();
        Cart emptyCart = new Cart();
        emptyCart.setId(1L);
        emptyCart.setCustomer(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(emptyCart));

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(1L));
    }

    @Test
    void placeOrder_cartNotFound_throwsException() {
        when(cartRepository.findByCustomerId(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> orderService.placeOrder(99L));
    }

    @Test
    void placeOrder_customerNotFound_throwsException() {
        User customer = buildCustomer();
        Product product = buildProduct();
        Cart cart = buildCartWithItem(customer, product);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> orderService.placeOrder(1L));
    }

    @Test
    void placeOrder_reducesProductStockQuantity() {
        User customer = buildCustomer();
        Product product = buildProduct();
        Cart cart = buildCartWithItem(customer, product);
        OrderEntity savedOrder = new OrderEntity();
        savedOrder.setId(1L);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(orderRepository.save(any(OrderEntity.class))).thenReturn(savedOrder);
        doNothing().when(cartService).clearCart(1L);

        orderService.placeOrder(1L);
        assertEquals(8, product.getStockQuantity());
    }

    @Test
    void getOrdersByCustomer_returnsOrderList() {
        OrderEntity order = new OrderEntity();
        order.setId(1L);
        when(orderRepository.findByCustomerIdOrderByOrderDateDesc(1L)).thenReturn(List.of(order));

        List<OrderEntity> result = orderService.getOrdersByCustomer(1L);
        assertEquals(1, result.size());
    }

    @Test
    void getOrderById_found_returnsOrder() {
        OrderEntity order = new OrderEntity();
        order.setId(1L);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderEntity result = orderService.getOrderById(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void getOrderById_notFound_throwsException() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> orderService.getOrderById(99L));
    }

    @Test
    void getCustomerOrderStats_returnsCorrectStats() {
        OrderEntity order = new OrderEntity();
        order.setTotalAmount(250.0);
        OrderItem item = new OrderItem();
        item.setQuantity(3);
        item.setPriceAtPurchase(50.0);
        order.getItems().add(item);
        when(orderRepository.countByCustomerId(1L)).thenReturn(2L);
        when(orderRepository.findByCustomerIdOrderByOrderDateDesc(1L)).thenReturn(List.of(order));

        Map<String, Object> stats = orderService.getCustomerOrderStats(1L);
        assertEquals(2L, stats.get("totalOrders"));
        assertEquals(250.0, (Double) stats.get("totalSpent"), 0.01);
        assertEquals(3, (Integer) stats.get("totalItemsBought"));
    }
}
