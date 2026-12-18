package com.store.service;

import com.store.exception.ConflictException;
import com.store.exception.NotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.web.dto.CategoryDto;
import com.store.web.dto.CategoryRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<CategoryDto> findAll() {
        List<CategoryDto> result = new ArrayList<>();
        for (Category category : repository.findAll()) {
            result.add(toDto(category));
        }
        return result;
    }

    public CategoryDto findById(Long id) {
        return toDto(getCategory(id));
    }

    public CategoryDto create(CategoryRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("category '" + request.name() + "' already exists");
        }
        Category category = new Category(request.name());
        return toDto(repository.save(category));
    }

    public CategoryDto update(Long id, CategoryRequest request) {
        Category category = getCategory(id);
        if (!category.getName().equalsIgnoreCase(request.name())
                && repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("category '" + request.name() + "' already exists");
        }
        category.setName(request.name());
        return toDto(repository.save(category));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("category " + id + " not found");
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new ConflictException("cannot delete category " + id + " because it has products");
        }
        repository.deleteById(id);
    }

    private Category getCategory(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("category " + id + " not found"));
    }

    private CategoryDto toDto(Category category) {
        List<Product> products = productRepository.findByCategoryId(category.getId());
        long totalValue = 0;
        for (Product product : products) {
            totalValue += (long) product.getPrice() * product.getStock();
        }
        return new CategoryDto(category.getId(), category.getName(), products.size(), totalValue);
    }
}
