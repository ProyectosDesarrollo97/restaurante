package supermarket.dao;

import supermarket.model.Product;

import java.util.Map;
import java.util.Optional;

public interface ProductDao {
    Map<String, Product> findAll();

    Optional<Product> findById(String id);
}
