package ua.chnu.tobaccoshop.inventory.repository;

import jakarta.enterprise.context.ApplicationScoped;
import ua.chnu.tobaccoshop.inventory.model.InventoryItem;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ApplicationScoped
public class InventoryRepository {
    private final Map<Long, InventoryItem> inventory = new ConcurrentHashMap<>();

    public InventoryRepository() {
        // Фейкові дані складу
        inventory.put(1L, new InventoryItem(1L, 500, "Warehouse A", 0));
        inventory.put(2L, new InventoryItem(2L, 300, "Warehouse A", 0));
        inventory.put(3L, new InventoryItem(3L, 50, "Warehouse B", 0));
        inventory.put(4L, new InventoryItem(4L, 120, "Warehouse A", 0));
        inventory.put(5L, new InventoryItem(5L, 200, "Warehouse B", 0));
    }

    public List<InventoryItem> findAll() {
        return new ArrayList<>(inventory.values());
    }

    public Optional<InventoryItem> findByProductId(Long productId) {
        return Optional.ofNullable(inventory.get(productId));
    }

    public boolean checkAvailability(Long productId, Integer quantity) {
        InventoryItem item = inventory.get(productId);
        return item != null && item.getAvailableQuantity() >= quantity;
    }

    public boolean reserveStock(Long productId, Integer quantity) {
        InventoryItem item = inventory.get(productId);
        if (item != null && item.getAvailableQuantity() >= quantity) {
            item.setReservedQuantity(item.getReservedQuantity() + quantity);
            return true;
        }
        return false;
    }

    public boolean releaseStock(Long productId, Integer quantity) {
        InventoryItem item = inventory.get(productId);
        if (item != null && item.getReservedQuantity() >= quantity) {
            item.setReservedQuantity(item.getReservedQuantity() - quantity);
            item.setQuantity(item.getQuantity() - quantity);
            return true;
        }
        return false;
    }

    public void updateStock(Long productId, Integer quantity) {
        InventoryItem item = inventory.get(productId);
        if (item != null) {
            item.setQuantity(quantity);
        } else {
            inventory.put(productId, new InventoryItem(productId, quantity, "Warehouse A", 0));
        }
    }
}