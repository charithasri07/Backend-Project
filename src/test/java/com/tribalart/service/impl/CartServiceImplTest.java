package com.tribalart.service.impl;

import com.tribalart.model.Cart;
import com.tribalart.model.CartItem;
import com.tribalart.model.Product;
import com.tribalart.model.User;
import com.tribalart.repository.CartItemRepository;
import com.tribalart.repository.CartRepository;
import com.tribalart.repository.ProductRepository;
import com.tribalart.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartServiceImpl cartService;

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

    private Cart buildCart(User customer) {
        Cart cart = new Cart();
        cart.setId(1L);
        cart.setCustomer(customer);
        return cart;
    }

    @Test
    void getCartByCustomerId_existingCart_returnsCart() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));

        Cart result = cartService.getCartByCustomerId(1L);
        assertEquals(cart, result);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void getCartByCustomerId_noCart_createsNewCart() {
        User customer = buildCustomer();
        Cart newCart = buildCart(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.empty());
        when(userRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(cartRepository.save(any(Cart.class))).thenReturn(newCart);

        Cart result = cartService.getCartByCustomerId(1L);
        assertNotNull(result);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void getCartByCustomerId_noCartNoUser_throwsException() {
        when(cartRepository.findByCustomerId(99L)).thenReturn(Optional.empty());
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> cartService.getCartByCustomerId(99L));
    }

    @Test
    void addToCart_newItem_addsToCart() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        Product product = buildProduct();
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 5L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.addToCart(1L, 5L, 2);
        assertEquals(1, result.getItems().size());
        assertEquals(2, result.getItems().get(0).getQuantity());
    }

    @Test
    void addToCart_existingItem_incrementsQuantity() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        Product product = buildProduct();
        CartItem existing = new CartItem();
        existing.setId(1L);
        existing.setCart(cart);
        existing.setProduct(product);
        existing.setQuantity(3);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(5L)).thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(1L, 5L)).thenReturn(Optional.of(existing));
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.addToCart(1L, 5L, 2);
        assertEquals(5, existing.getQuantity());
    }

    @Test
    void addToCart_productNotFound_throwsException() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> cartService.addToCart(1L, 99L, 1));
    }

    @Test
    void removeFromCart_removesMatchingItem() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        Product product = buildProduct();
        CartItem item = new CartItem();
        item.setProduct(product);
        item.setQuantity(1);
        cart.getItems().add(item);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.removeFromCart(1L, 5L);
        assertTrue(result.getItems().isEmpty());
    }

    @Test
    void updateCartItemQuantity_positiveQuantity_updatesItem() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        Product product = buildProduct();
        CartItem item = new CartItem();
        item.setId(1L);
        item.setProduct(product);
        item.setQuantity(2);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 5L)).thenReturn(Optional.of(item));
        when(cartItemRepository.save(any(CartItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.updateCartItemQuantity(1L, 5L, 7);
        assertEquals(7, item.getQuantity());
    }

    @Test
    void updateCartItemQuantity_zeroOrLess_removesItem() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        Product product = buildProduct();
        CartItem item = new CartItem();
        item.setId(1L);
        item.setProduct(product);
        item.setQuantity(3);
        cart.getItems().add(item);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 5L)).thenReturn(Optional.of(item));
        doNothing().when(cartItemRepository).delete(item);
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.updateCartItemQuantity(1L, 5L, 0);
        assertTrue(cart.getItems().isEmpty());
    }

    @Test
    void updateCartItemQuantity_itemNotInCart_throwsException() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 5L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> cartService.updateCartItemQuantity(1L, 5L, 2));
    }

    @Test
    void clearCart_clearsAllItems() {
        User customer = buildCustomer();
        Cart cart = buildCart(customer);
        Product product = buildProduct();
        CartItem item = new CartItem();
        item.setProduct(product);
        cart.getItems().add(item);
        when(cartRepository.findByCustomerId(1L)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.clearCart(1L);
        assertTrue(cart.getItems().isEmpty());
    }
}
