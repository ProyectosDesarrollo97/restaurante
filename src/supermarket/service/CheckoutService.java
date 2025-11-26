package supermarket.service;

import supermarket.dao.ClientDao;
import supermarket.model.Client;
import supermarket.model.Cashier;
import supermarket.model.PurchaseItem;
import supermarket.model.Receipt;
import supermarket.model.ReceiptItem;
import supermarket.model.SimulationResult;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;

public class CheckoutService {
    private final ClientDao clientDao;

    public CheckoutService(ClientDao clientDao) {
        this.clientDao = clientDao;
    }

    public SimulationResult processPurchases(List<Cashier> cashiers) {
        int cashierCount = cashiers.size();
        if (cashierCount <= 0) {
            throw new IllegalArgumentException("Debe haber al menos una cajera");
        }
        List<Client> clients = new ArrayList<>(clientDao.findAll());
        BlockingQueue<Client> queue = new LinkedBlockingQueue<>(clients);
        ExecutorService executor = Executors.newFixedThreadPool(cashierCount);
        List<Future<List<Receipt>>> futures = new ArrayList<>();
        long simulationStart = System.nanoTime();

        try {
            for (Cashier cashier : cashiers) {
                futures.add(executor.submit(new CashierWorker(cashier.getName(), queue)));
            }

            List<Receipt> receipts = collectReceipts(futures);
            long simulationEnd = System.nanoTime();
            long totalSimulationMs = Duration.ofNanos(simulationEnd - simulationStart).toMillis();
            return new SimulationResult(receipts, totalSimulationMs);
        } finally {
            executor.shutdownNow();
        }
    }

    private List<Receipt> collectReceipts(List<Future<List<Receipt>>> futures) {
        List<Receipt> receipts = new ArrayList<>();
        for (Future<List<Receipt>> future : futures) {
            try {
                receipts.addAll(future.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (ExecutionException e) {
                throw new IllegalStateException("Error al procesar una compra", e.getCause());
            }
        }
        return receipts;
    }

    private static final class CashierWorker implements Callable<List<Receipt>> {
        private final String name;
        private final BlockingQueue<Client> queue;

        CashierWorker(String name, BlockingQueue<Client> queue) {
            this.name = name;
            this.queue = queue;
        }

        @Override
        public List<Receipt> call() {
            List<Receipt> processed = new ArrayList<>();
            Client client;

            while ((client = queue.poll()) != null) {
                long clientStartNs = System.nanoTime();
                List<ReceiptItem> items = new ArrayList<>();
                BigDecimal totalPrice = BigDecimal.ZERO;

                for (PurchaseItem item : client.getItems()) {
                    long itemProcessing = item.getProcessingTimeMs();
                    totalPrice = totalPrice.add(item.getTotalPrice());

                    try {
                        Thread.sleep(itemProcessing);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return processed;
                    }

                    items.add(new ReceiptItem(
                            item.getProduct().getName(),
                            item.getQuantity(),
                            item.getTotalPrice(),
                            itemProcessing
                    ));
                }

                long clientEndNs = System.nanoTime();
                long totalDurationMs = Duration.ofNanos(clientEndNs - clientStartNs).toMillis();

                processed.add(new Receipt(
                        name,
                        client.getName(),
                        items,
                        totalPrice,
                        totalDurationMs,
                        clientStartNs
                ));
            }

            return processed;
        }
    }
}
