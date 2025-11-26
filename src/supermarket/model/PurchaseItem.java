package supermarket.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class PurchaseItem {
    private final Product product;
    private final int quantity;

    public PurchaseItem(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        this.product = Objects.requireNonNull(product, "product");
        this.quantity = quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public long getProcessingTimeMs() {
        return product.getProcessingMs() * quantity;
    }

    public BigDecimal getTotalPrice() {
        return product.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
    }
}
