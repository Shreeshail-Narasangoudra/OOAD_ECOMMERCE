package com.ecommerce.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecommerce.model.Product;
import com.ecommerce.repository.ProductRepository;

@Service
public class ProductService {

    @Autowired
    private ProductRepository repo;

    public Product save(Product p) {
        return repo.save(p);
    }

    public List<Product> getAll() {
        return repo.findAll();
    }

    public Optional<Product> getById(Long id) {
        return repo.findById(id);
    }

    public boolean exists(Long id) {
        return repo.existsById(id);
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public Product updateStock(Long id) {
        Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found: " + id));
        if (p.getStock() > 0) p.setStock(p.getStock() - 1);
        return repo.save(p);
    }

    public Product setStock(Long id, int quantity) {
        Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found: " + id));
        p.setStock(Math.max(0, quantity));
        return repo.save(p);
    }

    public Product reduceStock(Long id, int quantity) {
        Product p = repo.findById(id).orElseThrow(() -> new RuntimeException("Product not found: " + id));
        int currentStock = p.getStock() != null ? p.getStock() : 0;
        int updatedStock = Math.max(0, currentStock - Math.max(quantity, 0));
        p.setStock(updatedStock);
        return repo.save(p);
    }
}