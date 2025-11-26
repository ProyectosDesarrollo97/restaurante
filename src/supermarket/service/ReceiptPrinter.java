package supermarket.service;

import supermarket.model.Receipt;
import supermarket.model.ReceiptItem;
import supermarket.model.SimulationResult;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ReceiptPrinter {
    private final DecimalFormat money;

    public ReceiptPrinter() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        this.money = new DecimalFormat("$#,##0.00", symbols);
    }

    public void print(SimulationResult result) {
        List<Receipt> ordered = result.receipts().stream()
                .sorted(Comparator.comparingLong(Receipt::getStartedAtNs))
                .collect(Collectors.toList());

        long simulationStart = ordered.stream()
                .mapToLong(Receipt::getStartedAtNs)
                .min()
                .orElse(System.nanoTime());

        for (Receipt receipt : ordered) {
            printReceipt(receipt, simulationStart);
        }

        System.out.println("Tiempo total de cobro para todas las compras: " + result.totalSimulationMs() + " ms");
    }

    private void printReceipt(Receipt receipt, long simulationStart) {
        System.out.println("Cliente: " + receipt.getClientName() + " | Atendido por: " + receipt.getCashierName());
        System.out.println("  Inicio: +" + Duration.ofNanos(receipt.getStartedAtNs() - simulationStart).toMillis() + " ms");

        for (ReceiptItem item : receipt.getItems()) {
            String line = String.format("  - %-20s x%-2d -> %s (tiempo: %d ms)",
                    item.getProductName(),
                    item.getQuantity(),
                    money.format(item.getTotalPrice()),
                    item.getProcessingMs());
            System.out.println(line);
        }

        System.out.println("  Total compra: " + money.format(receipt.getTotalPrice()) + " en " + receipt.getTotalDurationMs() + " ms");
        System.out.println();
    }
}
