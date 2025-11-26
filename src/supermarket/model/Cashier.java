package supermarket.model;

import java.util.Objects;

public final class Cashier {
    private final Integer id;
    private final String name;

    public Cashier(Integer id, String name) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
