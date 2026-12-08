
package com.Springbootcourse.demo;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;

import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import com.Springbootcourse.demo.entity.StockMovement;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.Springbootcourse.demo.dto.StockMovementRequest;
import com.Springbootcourse.demo.entity.Category;
import com.Springbootcourse.demo.entity.Product;
import com.Springbootcourse.demo.exception.ProductNotFoundException;
import com.Springbootcourse.demo.exception.StockAmountExceededException;
import com.Springbootcourse.demo.repository.CategoryRepository;
import com.Springbootcourse.demo.repository.ProductRepository;
import com.Springbootcourse.demo.repository.StockMovementRepository;
import com.Springbootcourse.demo.service.StockMovementService;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class InventoryApplicationTest {

    @Autowired
    private StockMovementService stockMovementService;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

   @MockitoSpyBean
private StockMovementRepository stockMovementRepository;

    @Autowired
    private MockMvc mockMvc;

    private Long productId;

    // =====================================
    // TEST DATA SETUP
    // =====================================

    @BeforeEach
    void setUp() {

        stockMovementRepository.deleteAll();
        productRepository.deleteAll();
        categoryRepository.deleteAll();

        Category category = new Category();
        category.setName("Test Electronics");

        category = categoryRepository.save(category);

        Product product = new Product();
        product.setName("Test Keyboard");
        product.setPrice(new BigDecimal("50.00"));
        product.setStock(10);
        product.setDescription("Inventory test product");
        product.setCategory(category);

        product = productRepository.save(product);

        productId = product.getId();
    }

    // =====================================
    // STOCK-IN TESTS
    // =====================================

    @Test
void shouldRollbackStockWhenMovementSaveFails() {

    // Arrange
    StockMovementRequest request =
            new StockMovementRequest(5, "PURCHASE");

    doThrow(new RuntimeException("Simulated database failure"))
            .when(stockMovementRepository)
            .save(any(StockMovement.class));

    // Act + Assert
    assertThrows(
            RuntimeException.class,
            () -> stockMovementService.stockIn(productId, request)
    );

    // Verify stock was rolled back
    Product unchanged = productRepository.findById(productId)
            .orElseThrow();

    assertEquals(10, unchanged.getStock());

    // Verify no movement was saved
    var movements = stockMovementRepository.findByProductId(
            productId,
            PageRequest.of(0, 10)
    );

    assertEquals(0, movements.getTotalElements());
}
    @Test
    void shouldIncreaseStock() {

        StockMovementRequest request =
                new StockMovementRequest(5, "PURCHASE");

        stockMovementService.stockIn(productId, request);

        Product updated = productRepository.findById(productId)
                .orElseThrow();

        assertEquals(15, updated.getStock());
    }

    @Test
    void shouldSaveStockInMovement() {

        StockMovementRequest request =
                new StockMovementRequest(5, "PURCHASE");

        stockMovementService.stockIn(productId, request);

        var movements = stockMovementRepository.findByProductId(
                productId,
                PageRequest.of(0, 10)
        );

        assertEquals(1, movements.getTotalElements());
    }

    // =====================================
    // STOCK-OUT TESTS
    // =====================================

    @Test
    void shouldDecreaseStock() {

        StockMovementRequest request =
                new StockMovementRequest(4, "CUSTOMER_ORDER");

        stockMovementService.stockOut(productId, request);

        Product updated = productRepository.findById(productId)
                .orElseThrow();

        assertEquals(6, updated.getStock());
    }

    @Test
    void shouldRejectInsufficientStock() {

        StockMovementRequest request =
                new StockMovementRequest(15, "CUSTOMER_ORDER");

        assertThrows(
                StockAmountExceededException.class,
                () -> stockMovementService.stockOut(productId, request)
        );

        Product unchanged = productRepository.findById(productId)
                .orElseThrow();

        assertEquals(10, unchanged.getStock());

        var movements = stockMovementRepository.findByProductId(
                productId,
                PageRequest.of(0, 10)
        );

        assertEquals(0, movements.getTotalElements());
    }

    // =====================================
    // PRODUCT NOT FOUND
    // =====================================

    @Test
    void shouldRejectUnknownProduct() {

        StockMovementRequest request =
                new StockMovementRequest(5, "PURCHASE");

        assertThrows(
                ProductNotFoundException.class,
                () -> stockMovementService.stockIn(-999L, request)
        );
    }

    // =====================================
    // MOVEMENT HISTORY
    // =====================================

    @Test
    void shouldReturnMovementHistory() {

        stockMovementService.stockIn(
                productId,
                new StockMovementRequest(5, "PURCHASE")
        );

        var movements = stockMovementService
                .getStockMovementsByProductId(
                        productId,
                        PageRequest.of(0, 10)
                );

        assertEquals(1, movements.getTotalElements());

        var movement = movements.getContent().get(0);

        assertEquals(productId, movement.productId());
        assertEquals("Test Keyboard", movement.productName());
        assertEquals(5, movement.quantity());
    }

    // =====================================
    // API TESTS
    // =====================================

    @Test
    void shouldAcceptStockInRequest() throws Exception {

        mockMvc.perform(post("/products/" + productId + "/stock-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "quantity": 5,
                        "reason": "PURCHASE"
                    }
                    """))
                .andExpect(status().isOk());

        Product updated = productRepository.findById(productId)
                .orElseThrow();

        assertEquals(15, updated.getStock());
    }

    @Test
    void shouldRejectInsufficientStockRequest() throws Exception {

        mockMvc.perform(post("/products/" + productId + "/stock-out")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "quantity": 15,
                        "reason": "CUSTOMER_ORDER"
                    }
                    """))
                .andExpect(status().isConflict());
    }

    // =====================================
    // CONCURRENCY TEST
    // =====================================

    @Test
    void shouldPreventOversellingDuringConcurrentStockOut()
            throws Exception {

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<Boolean> firstRequest = executor.submit(() -> {

                ready.countDown();
                start.await();

                try {
                    stockMovementService.stockOut(
                            productId,
                            new StockMovementRequest(7, "ORDER_1")
                    );

                    return true;

                } catch (StockAmountExceededException exception) {
                    return false;
                }
            });

            Future<Boolean> secondRequest = executor.submit(() -> {

                ready.countDown();
                start.await();

                try {
                    stockMovementService.stockOut(
                            productId,
                            new StockMovementRequest(7, "ORDER_2")
                    );

                    return true;

                } catch (StockAmountExceededException exception) {
                    return false;
                }
            });

            ready.await();
            start.countDown();

            boolean firstResult = firstRequest.get();
            boolean secondResult = secondRequest.get();

            // Exactly one request should succeed
            assertNotEquals(firstResult, secondResult);

            Product updated = productRepository.findById(productId)
                    .orElseThrow();

            assertEquals(3, updated.getStock());

            var movements = stockMovementRepository.findByProductId(
                    productId,
                    PageRequest.of(0, 10)
            );

            assertEquals(1, movements.getTotalElements());

        } finally {
            executor.shutdownNow();
        }
    }
}
