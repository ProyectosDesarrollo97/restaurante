package supermarket.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class Product {
    private final String id;
    private final String name;
    private final BigDecimal unitPrice;
    private final long processingMs;

    public Product(String id, String name, BigDecimal unitPrice, long processingMs) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = Objects.requireNonNull(name, "name");
        this.unitPrice = Objects.requireNonNull(unitPrice, "unitPrice");
        this.processingMs = processingMs;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public long getProcessingMs() {
        return processingMs;
    }
}
