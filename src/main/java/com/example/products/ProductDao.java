
package com.example.products;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.NoSuchElementException;

@Repository
public class ProductDao {

    private RowMapper<Product> rowMapper = (rs, rowNum) -> new Product(
            rs.getLong("id"),
            rs.getString("name"),
            rs.getBigDecimal("price"),
            rs.getInt("stock")
    );

    private final JdbcTemplate jdbcTemplate;

    public ProductDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Product create(Product product) {
        String sql = """
                INSERT INTO products (name, price, stock)
                VALUES (?, ?, ?)
                RETURNING id
                """;
        Long id = jdbcTemplate.queryForObject(sql, Long.class, product.name(), product.price(), product.stock());

        return new Product(id, product.name(), product.price(), product.stock());
    }

    public Product findById(Long id) {
        String sql = "SELECT * FROM products WHERE id = ?";

        List<Product> products = jdbcTemplate.query(sql, rowMapper, id);
        if (products.isEmpty()) throw new NoSuchElementException("Product with id: " + id + " not found");

        return products.get(0);
    }

    public List<Product> findAll() {
        String sql = "SELECT * FROM products";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public void update(Product product) {
        String sql = """
                UPDATE products
                SET name = ?, price = ?, stock = ?
                WHERE id = ?
                """;
        int rows = jdbcTemplate.update(sql, product.name(), product.price(), product.stock(), product.id());

        if (rows == 0) throw new NoSuchElementException("Product with id: " + product.id() + " not found");
    }

    public void delete(Long id) {
        String sql = "DELETE FROM products WHERE id = ?";
        int rows = jdbcTemplate.update(sql, id);

        if (rows == 0) throw new NoSuchElementException("Product with id: " + id + " not found");
    }
}
