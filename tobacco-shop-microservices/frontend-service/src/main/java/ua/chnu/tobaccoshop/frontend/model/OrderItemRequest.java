package ua.chnu.tobaccoshop.frontend.model;

public class OrderItemRequest {
    public Long productId;
    public Integer quantity;

    public OrderItemRequest() {}

    public OrderItemRequest(Long productId, Integer quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }
}