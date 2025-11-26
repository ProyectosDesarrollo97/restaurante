package supermarket.model;

import java.util.List;
import java.util.Objects;

public final class Client {
    private final Integer id;
    private final String name;
    private final List<PurchaseItem> items;

    public Client(Integer id, String name, List<PurchaseItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El cliente debe tener productos");
        }
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.items = List.copyOf(items);
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<PurchaseItem> getItems() {
        return items;
    }
}
