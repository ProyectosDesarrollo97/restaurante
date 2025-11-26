package supermarket.dao;

import supermarket.model.Cashier;

import java.util.List;

public interface CashierDao {
    List<Cashier> findAll();

    Cashier save(String name);
}
