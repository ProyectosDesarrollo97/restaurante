package supermarket.dao;

import supermarket.model.Client;
import supermarket.model.PurchaseItem;

import java.util.List;

public interface ClientDao {
    List<Client> findAll();

    Client save(String name, List<PurchaseItem> items);
}
