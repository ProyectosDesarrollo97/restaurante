package supermarket.model;

import java.util.List;

public record SimulationResult(List<Receipt> receipts, long totalSimulationMs) {
}
