package com.example.products;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private ProductDao productDao;

    public DataInitializer(ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public void run(String... args) throws Exception {
        productDao.create(new Product(null, "Samsung Galaxy S25", new BigDecimal("899.99"), 15));
        productDao.create(new Product(null, "Logitech G Pro X", new BigDecimal("119.90"), 8));
    }
}
