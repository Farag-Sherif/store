package com.store.service;

import com.store.exception.ConflictException;
import com.store.exception.NotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.ProductDto;
import com.store.web.dto.ProductRequest;
import com.store.web.dto.QuantityRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(
            ProductRepository repository,
            CategoryRepository categoryRepository,
            SupplierRepository supplierRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<ProductDto> findAll() {
        return toDtoList(repository.findAll());
    }

    public ProductDto findById(Long id) {
        return toDto(getProduct(id));
    }

    public List<ProductDto> findByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new NotFoundException("category " + categoryId + " not found");
        }
        return toDtoList(repository.findByCategoryId(categoryId));
    }

    public List<ProductDto> findBySupplierId(Long supplierId) {
        if (!supplierRepository.existsById(supplierId)) {
            throw new NotFoundException("supplier " + supplierId + " not found");
        }
        return toDtoList(repository.findBySupplierId(supplierId));
    }

    public ProductDto create(ProductRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("product '" + request.name() + "' already exists");
        }
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        Product product = new Product(request.name(), request.price(), request.stock(), category, supplier);
        return toDto(repository.save(product));
    }

    public ProductDto update(Long id, ProductRequest request) {
        Product product = getProduct(id);
        if (!product.getName().equalsIgnoreCase(request.name())
                && repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("product '" + request.name() + "' already exists");
        }
        // Price cannot change by more than 50% in a single update (up or down).
        if (Math.abs((long) request.price() - product.getPrice()) * 2 > product.getPrice()) {
            throw new ConflictException("price cannot change by more than 50% at once (current price: " + product.getPrice() + ")");
        }
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(getCategory(request.categoryId()));
        product.setSupplier(getSupplier(request.supplierId()));
        return toDto(repository.save(product));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("product " + id + " not found");
        }
        repository.deleteById(id);
    }

    public ProductDto sell(Long id, QuantityRequest request) {
        Product product = getProduct(id);
        if (request.quantity() > product.getStock()) {
            throw new ConflictException("cannot sell " + request.quantity() + " units; only " + product.getStock() + " in stock");
        }
        product.setStock(product.getStock() - request.quantity());
        return toDto(repository.save(product));
    }

    public ProductDto restock(Long id, QuantityRequest request) {
        Product product = getProduct(id);
        product.setStock(product.getStock() + request.quantity());
        return toDto(repository.save(product));
    }

    private Product getProduct(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("product " + id + " not found"));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("category " + id + " not found"));
    }

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("supplier " + id + " not found"));
    }

    private List<ProductDto> toDtoList(List<Product> products) {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            result.add(toDto(product));
        }
        return result;
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSupplier().getId(),
                product.getSupplier().getName()
        );
    }
}
