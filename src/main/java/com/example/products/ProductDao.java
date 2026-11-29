package com.example.products;

import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class ProductDao {

    private final Map<Long, Product> products = new HashMap<>();
    private long sequence = 0;

    public Product create(Product p) {
        Product created = new Product(
                ++sequence,
                p.name(),
                p.price(),
                p.stock()
        );

        products.put(created.id(), created);
        return created;
    }

    public Product findById(Long id) {
        Product product = products.get(id);

        if (product == null)
            throw new NoSuchElementException("Product not found");

        return product;
    }

    public List<Product> findAll() {
        return List.copyOf(products.values());
    }

    public void update(Product p) {
        if (p.id() == null || !products.containsKey(p.id()))
            throw new NoSuchElementException("Product not found");

        products.put(p.id(), p);
    }

    public void delete(Long id) {
        if (products.remove(id) == null)
            throw new NoSuchElementException("Product not found");
    }
}
