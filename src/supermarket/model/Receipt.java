package supermarket.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public final class Receipt {
    private final String cashierName;
    private final String clientName;
    private final List<ReceiptItem> items;
    private final BigDecimal totalPrice;
    private final long totalDurationMs;
    private final long startedAtNs;

    public Receipt(String cashierName, String clientName, List<ReceiptItem> items, BigDecimal totalPrice, long totalDurationMs, long startedAtNs) {
        this.cashierName = Objects.requireNonNull(cashierName, "cashierName");
        this.clientName = Objects.requireNonNull(clientName, "clientName");
        this.items = List.copyOf(items);
        this.totalPrice = Objects.requireNonNull(totalPrice, "totalPrice");
        this.totalDurationMs = totalDurationMs;
        this.startedAtNs = startedAtNs;
    }

    public String getCashierName() {
        return cashierName;
    }

    public String getClientName() {
        return clientName;
    }

    public List<ReceiptItem> getItems() {
        return items;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public long getTotalDurationMs() {
        return totalDurationMs;
    }

    public long getStartedAtNs() {
        return startedAtNs;
    }
}
