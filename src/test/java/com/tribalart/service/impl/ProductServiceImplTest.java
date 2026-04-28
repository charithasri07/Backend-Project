package com.tribalart.service.impl;

import com.tribalart.model.Product;
import com.tribalart.model.Product.ProductStatus;
import com.tribalart.model.User;
import com.tribalart.repository.OrderRepository;
import com.tribalart.repository.ProductRepository;
import com.tribalart.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private User buildArtisan() {
        User u = new User();
        u.setId(10L);
        u.setFullName("Art Artisan");
        u.setEmail("artisan@example.com");
        u.setRole(User.Role.ARTISAN);
        u.setApproved(true);
        u.setActive(true);
        return u;
    }

    private Product buildProduct() {
        Product p = new Product();
        p.setId(1L);
        p.setName("Tribal Mask");
        p.setDescription("Handcrafted tribal mask");
        p.setPrice(150.0);
        p.setCategory("Masks");
        p.setStockQuantity(5);
        p.setStatus(ProductStatus.PENDING);
        p.setArtisan(buildArtisan());
        return p;
    }

    @Test
    void addProduct_success_noImage() {
        User artisan = buildArtisan();
        when(userRepository.findById(10L)).thenReturn(Optional.of(artisan));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.addProduct(10L, "Mask", "Desc", 100.0, "Art", 3, null);
        assertNotNull(result);
        assertEquals(ProductStatus.PENDING, result.getStatus());
        assertEquals(artisan, result.getArtisan());
    }

    @Test
    void addProduct_artisanNotFound_throwsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
                () -> productService.addProduct(99L, "Mask", "Desc", 100.0, "Art", 1, null));
    }

    @Test
    void addProduct_nullStockQuantity_defaultsToOne() {
        User artisan = buildArtisan();
        when(userRepository.findById(10L)).thenReturn(Optional.of(artisan));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.addProduct(10L, "Mask", "Desc", 100.0, "Art", null, null);
        assertEquals(1, result.getStockQuantity());
    }

    @Test
    void addProduct_withImage_setsImageBytes() throws Exception {
        User artisan = buildArtisan();
        MultipartFile mockImage = mock(MultipartFile.class);
        when(mockImage.isEmpty()).thenReturn(false);
        when(mockImage.getBytes()).thenReturn(new byte[]{1, 2, 3});
        when(mockImage.getOriginalFilename()).thenReturn("mask.jpg");
        when(userRepository.findById(10L)).thenReturn(Optional.of(artisan));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.addProduct(10L, "Mask", "Desc", 100.0, "Art", 2, mockImage);
        assertArrayEquals(new byte[]{1, 2, 3}, result.getImage());
        assertEquals("mask.jpg", result.getImageName());
    }

    @Test
    void getProductById_found() {
        Product p = buildProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        assertEquals(p, productService.getProductById(1L));
    }

    @Test
    void getProductById_notFound_throwsException() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> productService.getProductById(99L));
    }

    @Test
    void getAllProducts_returnsList() {
        when(productRepository.findAll()).thenReturn(List.of(buildProduct()));
        assertEquals(1, productService.getAllProducts().size());
    }

    @Test
    void getApprovedProducts_returnsApproved() {
        Product p = buildProduct();
        p.setStatus(ProductStatus.APPROVED);
        when(productRepository.findByStatusAndStockQuantityGreaterThan(ProductStatus.APPROVED, 0))
                .thenReturn(List.of(p));
        assertEquals(1, productService.getApprovedProducts().size());
    }

    @Test
    void searchProducts_withKeyword_callsSearch() {
        Product p = buildProduct();
        p.setStatus(ProductStatus.APPROVED);
        when(productRepository.searchApprovedProducts(Product.ProductStatus.APPROVED, "mask")).thenReturn(List.of(p));
        List<Product> result = productService.searchProducts("mask");
        assertEquals(1, result.size());
    }

    @Test
    void searchProducts_emptyKeyword_returnsApproved() {
        Product p = buildProduct();
        p.setStatus(ProductStatus.APPROVED);
        when(productRepository.findByStatusAndStockQuantityGreaterThan(ProductStatus.APPROVED, 0))
                .thenReturn(List.of(p));
        List<Product> result = productService.searchProducts("  ");
        assertEquals(1, result.size());
    }

    @Test
    void searchProducts_nullKeyword_returnsApproved() {
        Product p = buildProduct();
        p.setStatus(ProductStatus.APPROVED);
        when(productRepository.findByStatusAndStockQuantityGreaterThan(ProductStatus.APPROVED, 0))
                .thenReturn(List.of(p));
        List<Product> result = productService.searchProducts(null);
        assertEquals(1, result.size());
    }

    @Test
    void getProductsByArtisan_returnsArtisanProducts() {
        when(productRepository.findByArtisanId(10L)).thenReturn(List.of(buildProduct()));
        assertEquals(1, productService.getProductsByArtisan(10L).size());
    }

    @Test
    void getPendingProducts_returnsPendingList() {
        when(productRepository.findByStatus(ProductStatus.PENDING)).thenReturn(List.of(buildProduct()));
        assertEquals(1, productService.getPendingProducts().size());
    }

    @Test
    void approveProduct_setsStatusApproved() {
        Product p = buildProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.approveProduct(1L, "Looks great");
        assertEquals(ProductStatus.APPROVED, result.getStatus());
        assertEquals("Looks great", result.getReviewMessage());
    }

    @Test
    void rejectProduct_setsStatusRejected() {
        Product p = buildProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.rejectProduct(1L, "Quality issues");
        assertEquals(ProductStatus.REJECTED, result.getStatus());
        assertEquals("Quality issues", result.getReviewMessage());
    }

    @Test
    void updateProduct_updatesFields() {
        Product p = buildProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.updateProduct(1L, "New Name", "New Desc", 200.0, "New Cat", 10, null);
        assertEquals("New Name", result.getName());
        assertEquals(200.0, result.getPrice());
        assertEquals(10, result.getStockQuantity());
        assertEquals(ProductStatus.PENDING, result.getStatus());
    }

    @Test
    void updateProduct_nullFields_keepsExistingValues() {
        Product p = buildProduct();
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        Product result = productService.updateProduct(1L, null, null, null, null, null, null);
        assertEquals("Tribal Mask", result.getName());
        assertEquals(150.0, result.getPrice());
    }

    @Test
    void deleteProduct_invokesRepository() {
        doNothing().when(productRepository).deleteById(1L);
        productService.deleteProduct(1L);
        verify(productRepository).deleteById(1L);
    }

    @Test
    void getArtisanDashboardStats_returnsAllKeys() {
        when(productRepository.countByArtisanId(10L)).thenReturn(5L);
        when(productRepository.countByArtisanIdAndStatus(10L, ProductStatus.APPROVED)).thenReturn(3L);
        when(productRepository.countByArtisanIdAndStatus(10L, ProductStatus.PENDING)).thenReturn(1L);
        when(productRepository.countByArtisanIdAndStatus(10L, ProductStatus.REJECTED)).thenReturn(1L);
        when(orderRepository.countSoldByArtisanId(10L)).thenReturn(20L);
        when(orderRepository.totalIncomeByArtisanId(10L)).thenReturn(3000.0);

        Map<String, Object> stats = productService.getArtisanDashboardStats(10L);
        assertEquals(5L, stats.get("totalProducts"));
        assertEquals(3L, stats.get("approvedProducts"));
        assertEquals(20L, stats.get("totalSold"));
        assertEquals(3000.0, stats.get("totalIncome"));
    }

    @Test
    void getProductImage_returnsImageBytes() {
        Product p = buildProduct();
        p.setImage(new byte[]{10, 20, 30});
        when(productRepository.findById(1L)).thenReturn(Optional.of(p));

        byte[] img = productService.getProductImage(1L);
        assertArrayEquals(new byte[]{10, 20, 30}, img);
    }
}
