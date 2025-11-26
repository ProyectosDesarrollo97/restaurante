package supermarket.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class ReceiptItem {
    private final String productName;
    private final int quantity;
    private final BigDecimal totalPrice;
    private final long processingMs;

    public ReceiptItem(String productName, int quantity, BigDecimal totalPrice, long processingMs) {
        this.productName = Objects.requireNonNull(productName, "productName");
        this.quantity = quantity;
        this.totalPrice = Objects.requireNonNull(totalPrice, "totalPrice");
        this.processingMs = processingMs;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public long getProcessingMs() {
        return processingMs;
    }
}
