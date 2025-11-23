package ua.chnu.tobaccoshop.frontend.model;

import java.time.LocalDateTime;
import java.util.List;

public class OrderDTO {
    public Long id;
    public String customerName;
    public String customerAge;
    public List<OrderItemDTO> items;
    public Double totalPrice;
    public String status;
    public LocalDateTime createdAt;

    public OrderDTO() {}
}