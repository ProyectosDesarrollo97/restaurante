package supermarket.dao;

import supermarket.config.DatabaseConfig;
import supermarket.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class SqlServerProductDao implements ProductDao {
    @Override
    public Map<String, Product> findAll() {
        Map<String, Product> products = new LinkedHashMap<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT id, name, unit_price, processing_ms FROM products");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Product p = mapRow(rs);
                products.put(p.getId(), p);
            }
            return Map.copyOf(products);
        } catch (SQLException e) {
            throw new IllegalStateException("Error consultando productos", e);
        }
    }

    @Override
    public Optional<Product> findById(String id) {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT id, name, unit_price, processing_ms FROM products WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error consultando producto " + id, e);
        }
    }

    private Product mapRow(ResultSet rs) throws SQLException {
        return new Product(
                rs.getString("id"),
                rs.getString("name"),
                rs.getBigDecimal("unit_price"),
                rs.getLong("processing_ms"));
    }
}
