package com.store.service;

import com.store.exception.ConflictException;
import com.store.exception.NotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.CategoryDto;
import com.store.web.dto.CategoryRequest;
import com.store.web.dto.ProductDto;
import com.store.web.dto.ProductRequest;
import com.store.web.dto.QuantityRequest;
import com.store.web.dto.SupplierRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StoreRulesTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private SupplierRepository supplierRepository;
    @Mock
    private ProductRepository productRepository;

    private CategoryService categoryService;
    private SupplierService supplierService;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        categoryService = new CategoryService(categoryRepository, productRepository);
        supplierService = new SupplierService(supplierRepository, productRepository);
        productService = new ProductService(productRepository, categoryRepository, supplierRepository);
    }

    @Test
    void categoryComputesProductCountAndInventoryValue() {
        Category cat = new Category("Laptops");
        Product p1 = new Product("A", 1000, 3, cat, new Supplier("S", "010", "Cairo"));
        Product p2 = new Product("B", 500, 4, cat, new Supplier("S", "010", "Cairo"));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(productRepository.findByCategoryId(any())).thenReturn(List.of(p1, p2));

        CategoryDto dto = categoryService.findById(1L);
        assertThat(dto.productCount()).isEqualTo(2);
        assertThat(dto.totalInventoryValue()).isEqualTo(5000L);
    }

    @Test
    void duplicateCategoryAndSupplierNamesReturnConflict() {
        when(categoryRepository.existsByNameIgnoreCase("Laptops")).thenReturn(true);
        assertThatThrownBy(() -> categoryService.create(new CategoryRequest("Laptops")))
                .isInstanceOf(ConflictException.class);

        when(supplierRepository.existsByNameIgnoreCase("Nile Tech")).thenReturn(true);
        assertThatThrownBy(() -> supplierService.create(new SupplierRequest("Nile Tech", "02", "Cairo")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void cannotDeleteCategoryOrSupplierWithProducts() {
        when(categoryRepository.existsById(1L)).thenReturn(true);
        when(productRepository.existsByCategoryId(1L)).thenReturn(true);
        assertThatThrownBy(() -> categoryService.delete(1L)).isInstanceOf(ConflictException.class);

        when(supplierRepository.existsById(1L)).thenReturn(true);
        when(productRepository.existsBySupplierId(1L)).thenReturn(true);
        assertThatThrownBy(() -> supplierService.delete(1L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void sellAndRestockEnforceStockRules() {
        Category cat = new Category("Accessories");
        Supplier sup = new Supplier("Nile Tech", "02", "Cairo");
        Product product = new Product("USB-C hub", 850, 5, cat, sup);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> productService.sell(1L, new QuantityRequest(6)))
                .isInstanceOf(ConflictException.class);

        ProductDto afterSell = productService.sell(1L, new QuantityRequest(3));
        assertThat(afterSell.stock()).isEqualTo(2);

        ProductDto afterRestock = productService.restock(1L, new QuantityRequest(10));
        assertThat(afterRestock.stock()).isEqualTo(12);
    }

    @Test
    void priceUpdateCannotExceedFiftyPercentEitherWay() {
        Category cat = new Category("Laptops");
        Supplier sup = new Supplier("Delta", "048", "Shebin");
        Product product = new Product("IdeaPad", 1000, 5, cat, sup);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(cat));
        when(supplierRepository.findById(1L)).thenReturn(Optional.of(sup));
        when(productRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> productService.update(1L, new ProductRequest("IdeaPad", 1501, 5, 1L, 1L)))
                .isInstanceOf(ConflictException.class);
        assertThatThrownBy(() -> productService.update(1L, new ProductRequest("IdeaPad", 499, 5, 1L, 1L)))
                .isInstanceOf(ConflictException.class);

        ProductDto updated = productService.update(1L, new ProductRequest("IdeaPad", 1500, 5, 1L, 1L));
        assertThat(updated.price()).isEqualTo(1500);
    }

    @Test
    void missingForeignKeyThrowsNotFound() {
        when(productRepository.existsByNameIgnoreCase("Mouse")).thenReturn(false);
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> productService.create(new ProductRequest("Mouse", 200, 10, 99L, 1L)))
                .isInstanceOf(NotFoundException.class);
    }
}
