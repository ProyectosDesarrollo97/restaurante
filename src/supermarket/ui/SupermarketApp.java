package supermarket.ui;


import supermarket.dao.CashierDao;
import supermarket.dao.ClientDao;
import supermarket.dao.ProductDao;
import supermarket.dao.SqlServerCashierDao;
import supermarket.dao.SqlServerClientDao;
import supermarket.dao.SqlServerProductDao;
import supermarket.model.Cashier;
import supermarket.model.Product;
import supermarket.model.PurchaseItem;
import supermarket.model.Receipt;
import supermarket.model.ReceiptItem;
import supermarket.model.SimulationResult;
import supermarket.service.CheckoutService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class SupermarketApp extends JFrame {
    private final ProductDao productDao;
    private final ClientDao clientDao;
    private final CashierDao cashierDao;
    private final CheckoutService checkoutService;
    private final JTextArea output;
    private final DecimalFormat money;

    public SupermarketApp(ProductDao productDao, ClientDao clientDao, CashierDao cashierDao, CheckoutService checkoutService) {
        super("Simulacion Supermercado");
        this.productDao = productDao;
        this.clientDao = clientDao;
        this.cashierDao = cashierDao;
        this.checkoutService = checkoutService;
        this.output = new JTextArea(20, 80);
        this.output.setEditable(false);
        this.output.setLineWrap(true);
        this.output.setWrapStyleWord(true);
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        this.money = new DecimalFormat("$#,##0.00", symbols);
        buildUi();
    }

    private void buildUi() {
        JButton addClientBtn = new JButton("Agregar cliente");
        JButton addCashierBtn = new JButton("Agregar cajera");
        JButton runSimulationBtn = new JButton("Ejecutar simulacion");

        addClientBtn.addActionListener(e -> handleAddClient());
        addCashierBtn.addActionListener(e -> handleAddCashier());
        runSimulationBtn.addActionListener(e -> handleRunSimulation(runSimulationBtn));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(addClientBtn);
        actions.add(addCashierBtn);
        actions.add(runSimulationBtn);

        JScrollPane scrollPane = new JScrollPane(output);
        setLayout(new BorderLayout());
        add(actions, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        setDynamicSize();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void setDynamicSize() {
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int width = (int) Math.max(900, screen.width * 0.65);
        int height = (int) Math.max(650, screen.height * 0.65);
        setPreferredSize(new Dimension(width, height));
        setMinimumSize(new Dimension(800, 600));
    }

    private void handleAddClient() {
        String name = JOptionPane.showInputDialog(this, "Nombre del cliente:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        Map<String, Product> products = productDao.findAll();
        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay productos en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        List<PurchaseItem> items = new ArrayList<>();
        boolean addMore = true;
        while (addMore) {
            Product product = askProduct(products);
            if (product == null) {
                break;
            }
            Integer qty = askQuantity();
            if (qty == null) {
                break;
            }
            items.add(new PurchaseItem(product, qty));
            int option = JOptionPane.showConfirmDialog(this, "¿Agregar otro producto para este cliente?", "Continuar", JOptionPane.YES_NO_OPTION);
            addMore = option == JOptionPane.YES_OPTION;
        }

        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No se agregaron productos, cliente cancelado.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            clientDao.save(name.trim(), items);
            output.append("Cliente agregado: " + name + "\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error guardando cliente: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Product askProduct(Map<String, Product> products) {
        List<Product> values = new ArrayList<>(products.values());
        values.sort(Comparator.comparing(Product::getName));
        JComboBox<Product> combo = new JComboBox<>(values.toArray(new Product[0]));
        combo.setRenderer((list, value, index, isSelected, cellHasFocus) ->
                new javax.swing.JLabel(value != null ? value.getName() + " (" + value.getId() + ")" : ""));
        combo.setPreferredSize(new Dimension(320, 28));

        int result = JOptionPane.showConfirmDialog(this, combo, "Seleccione producto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            return (Product) combo.getSelectedItem();
        }
        return null;
    }

    private Integer askQuantity() {
        String value = JOptionPane.showInputDialog(this, "Cantidad:");
        if (value == null) {
            return null;
        }
        try {
            int qty = Integer.parseInt(value.trim());
            if (qty <= 0) {
                throw new NumberFormatException();
            }
            return qty;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida.", "Error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void handleAddCashier() {
        String name = JOptionPane.showInputDialog(this, "Nombre de la cajera:");
        if (name == null || name.trim().isEmpty()) {
            return;
        }
        try {
            cashierDao.save(name.trim());
            output.append("Cajera agregada: " + name + "\n");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error guardando cajera: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRunSimulation(JButton runButton) {
        List<Cashier> cashiers = cashierDao.findAll();
        if (cashiers.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay cajeras registradas.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        output.append("\n=== Ejecutando simulacion ===\n");
        runButton.setEnabled(false);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                SimulationResult result = checkoutService.processPurchases(cashiers);
                appendReceipts(result);
                return null;
            }

            @Override
            protected void done() {
                runButton.setEnabled(true);
            }
        }.execute();
    }

    private void appendReceipts(SimulationResult result) {
        List<Receipt> ordered = result.receipts().stream()
                .sorted(Comparator.comparingLong(Receipt::getStartedAtNs))
                .collect(Collectors.toList());
        long simulationStart = ordered.stream()
                .mapToLong(Receipt::getStartedAtNs)
                .min()
                .orElse(System.nanoTime());

        for (Receipt receipt : ordered) {
            output.append(formatReceipt(receipt, simulationStart));
        }
        output.append("Tiempo total de cobro para todas las compras: " + result.totalSimulationMs() + " ms\n");
    }

    private String formatReceipt(Receipt receipt, long simulationStart) {
        StringBuilder sb = new StringBuilder();
        sb.append("Cliente: ").append(receipt.getClientName()).append(" | Atendido por: ").append(receipt.getCashierName()).append("\n");
        sb.append("  Inicio: +").append(Duration.ofNanos(receipt.getStartedAtNs() - simulationStart).toMillis()).append(" ms\n");
        for (ReceiptItem item : receipt.getItems()) {
            sb.append(String.format("  - %-20s x%-2d -> %s (tiempo: %d ms)%n",
                    item.getProductName(),
                    item.getQuantity(),
                    money.format(item.getTotalPrice()),
                    item.getProcessingMs()));
        }
        sb.append("  Total compra: ").append(money.format(receipt.getTotalPrice()))
                .append(" en ").append(receipt.getTotalDurationMs()).append(" ms\n\n");
        return sb.toString();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                ProductDao productDao = new SqlServerProductDao();
                ClientDao clientDao = new SqlServerClientDao(productDao);
                CashierDao cashierDao = new SqlServerCashierDao();
                CheckoutService checkoutService = new CheckoutService(clientDao);
                new SupermarketApp(productDao, clientDao, cashierDao, checkoutService).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Error iniciando la aplicacion: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
