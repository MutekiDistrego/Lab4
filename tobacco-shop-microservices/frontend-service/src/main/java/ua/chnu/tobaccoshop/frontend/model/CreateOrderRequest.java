package ua.chnu.tobaccoshop.frontend.model;

import java.util.List;

public class CreateOrderRequest {
    public String customerName;
    public String customerAge;
    public List<OrderItemRequest> items;

    public CreateOrderRequest() {}
}