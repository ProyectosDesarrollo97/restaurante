package supermarket.dao;

import supermarket.config.DatabaseConfig;
import supermarket.model.Client;
import supermarket.model.Product;
import supermarket.model.PurchaseItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SqlServerClientDao implements ClientDao {
    private final ProductDao productDao;

    public SqlServerClientDao(ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public List<Client> findAll() {
        Map<Integer, ClientBuilder> clientMap = new LinkedHashMap<>();
        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement ps = connection.prepareStatement("""
                     SELECT c.id, c.name, ci.product_id, ci.quantity
                     FROM clients c
                     LEFT JOIN client_items ci ON c.id = ci.client_id
                     ORDER BY c.id
                     """);
             ResultSet rs = ps.executeQuery()) {

            Map<String, Product> products = productDao.findAll();

            while (rs.next()) {
                int clientId = rs.getInt("id");
                String clientName = rs.getString("name");
                ClientBuilder builder = clientMap.get(clientId);
                if (builder == null) {
                    builder = new ClientBuilder(clientId, clientName);
                    clientMap.put(clientId, builder);
                }

                String productId = rs.getString("product_id");
                int quantity = rs.getInt("quantity");
                if (productId != null) {
                    Product product = products.get(productId);
                    if (product != null) {
                        builder.items.add(new PurchaseItem(product, quantity));
                    }
                }
            }

            List<Client> clients = new ArrayList<>();
            for (ClientBuilder builder : clientMap.values()) {
                clients.add(builder.build());
            }
            return clients;
        } catch (SQLException e) {
            throw new IllegalStateException("Error consultando clientes", e);
        }
    }

    @Override
    public Client save(String name, List<PurchaseItem> items) {
        try (Connection connection = DatabaseConfig.getConnection()) {
            int clientId = insertClient(connection, name);
            insertClientItems(connection, clientId, items);
            return new Client(clientId, name, items);
        } catch (SQLException e) {
            throw new IllegalStateException("Error guardando cliente", e);
        }
    }

    private int insertClient(Connection connection, String name) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO clients (name) OUTPUT INSERTED.id VALUES (?)")) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("No se pudo obtener el id del cliente");
    }

    private void insertClientItems(Connection connection, int clientId, List<PurchaseItem> items) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO client_items (client_id, product_id, quantity) VALUES (?, ?, ?)")) {
            for (PurchaseItem item : items) {
                ps.setInt(1, clientId);
                ps.setString(2, item.getProduct().getId());
                ps.setInt(3, item.getQuantity());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private static final class ClientBuilder {
        private final int id;
        private final String name;
        private final List<PurchaseItem> items = new ArrayList<>();

        private ClientBuilder(int id, String name) {
            this.id = id;
            this.name = name;
        }

        private Client build() {
            return new Client(id, name, items);
        }
    }
}
