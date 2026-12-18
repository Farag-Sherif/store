package com.store.service;

import com.store.exception.ConflictException;
import com.store.exception.NotFoundException;
import com.store.model.Supplier;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.SupplierDto;
import com.store.web.dto.SupplierRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository repository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<SupplierDto> findAll() {
        List<SupplierDto> result = new ArrayList<>();
        for (Supplier supplier : repository.findAll()) {
            result.add(toDto(supplier));
        }
        return result;
    }

    public SupplierDto findById(Long id) {
        return toDto(getSupplier(id));
    }

    public SupplierDto create(SupplierRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("supplier '" + request.name() + "' already exists");
        }
        Supplier supplier = new Supplier(request.name(), request.phone(), request.city());
        return toDto(repository.save(supplier));
    }

    public SupplierDto update(Long id, SupplierRequest request) {
        Supplier supplier = getSupplier(id);
        if (!supplier.getName().equalsIgnoreCase(request.name())
                && repository.existsByNameIgnoreCase(request.name())) {
            throw new ConflictException("supplier '" + request.name() + "' already exists");
        }
        supplier.setName(request.name());
        supplier.setPhone(request.phone());
        supplier.setCity(request.city());
        return toDto(repository.save(supplier));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("supplier " + id + " not found");
        }
        if (productRepository.existsBySupplierId(id)) {
            throw new ConflictException("cannot delete supplier " + id + " because it has products");
        }
        repository.deleteById(id);
    }

    private Supplier getSupplier(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("supplier " + id + " not found"));
    }

    private SupplierDto toDto(Supplier supplier) {
        return new SupplierDto(supplier.getId(), supplier.getName(), supplier.getPhone(), supplier.getCity());
    }
}
