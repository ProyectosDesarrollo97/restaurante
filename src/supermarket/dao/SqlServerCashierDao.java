package supermarket.dao;

import supermarket.config.DatabaseConfig;
import supermarket.model.Cashier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SqlServerCashierDao implements CashierDao {
    @Override
    public List<Cashier> findAll() {
        List<Cashier> cashiers = new ArrayList<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("SELECT id, name FROM cashiers ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cashiers.add(new Cashier(rs.getInt("id"), rs.getString("name")));
            }
            return cashiers;
        } catch (SQLException e) {
            throw new IllegalStateException("Error consultando cajeras", e);
        }
    }

    @Override
    public Cashier save(String name) {
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     "INSERT INTO cashiers (name) OUTPUT INSERTED.id VALUES (?)")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cashier(rs.getInt(1), name);
                }
                throw new SQLException("No se pudo insertar la cajera");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error guardando cajera", e);
        }
    }
}
