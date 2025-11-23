package ua.chnu.tobaccoshop.inventory.model;

public class InventoryItem {
    private Long productId;
    private Integer quantity;
    private String warehouse;
    private Integer reservedQuantity;

    public InventoryItem() {}

    public InventoryItem(Long productId, Integer quantity, String warehouse, Integer reservedQuantity) {
        this.productId = productId;
        this.quantity = quantity;
        this.warehouse = warehouse;
        this.reservedQuantity = reservedQuantity;
    }

    // Getters and Setters
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public String getWarehouse() { return warehouse; }
    public void setWarehouse(String warehouse) { this.warehouse = warehouse; }

    public Integer getReservedQuantity() { return reservedQuantity; }
    public void setReservedQuantity(Integer reservedQuantity) { this.reservedQuantity = reservedQuantity; }

    public Integer getAvailableQuantity() {
        return quantity - reservedQuantity;
    }
}