package ua.chnu.tobaccoshop.order.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import ua.chnu.tobaccoshop.order.client.InventoryServiceClient;
import ua.chnu.tobaccoshop.order.client.ProductDTO;
import ua.chnu.tobaccoshop.order.client.ProductServiceClient;
import ua.chnu.tobaccoshop.order.model.Order;
import ua.chnu.tobaccoshop.order.model.OrderItem;
import ua.chnu.tobaccoshop.order.repository.OrderRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class OrderService {

    @Inject
    OrderRepository orderRepository;

    @Inject
    @RestClient
    ProductServiceClient productServiceClient;

    @Inject
    @RestClient
    InventoryServiceClient inventoryServiceClient;

    public Order createOrder(Order order) {
        // Перевірка віку для тютюнових виробів
        int customerAge = Integer.parseInt(order.getCustomerAge());

        List<OrderItem> validatedItems = new ArrayList<>();
        double totalPrice = 0.0;

        for (OrderItem item : order.getItems()) {
            // Отримати інформацію про продукт через REST
            ProductDTO product = productServiceClient.getProductById(item.getProductId());

            if (product == null) {
                throw new RuntimeException("Product not found: " + item.getProductId());
            }

            // Перевірка віку
            if (product.getAgeRestriction() > 0 && customerAge < product.getAgeRestriction()) {
                throw new RuntimeException("Customer age restriction violated for product: " + product.getName());
            }

            // Резервування товару через REST
            Map<String, Object> reservationResult = inventoryServiceClient
                    .reserveStock(item.getProductId(), item.getQuantity());

            if (!(Boolean) reservationResult.get("reserved")) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }

            // Додати до замовлення
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            validatedItems.add(item);
            totalPrice += product.getPrice() * item.getQuantity();
        }

        order.setItems(validatedItems);
        order.setTotalPrice(totalPrice);
        order.setStatus("CONFIRMED");
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }

    public void cancelOrder(Long id) {
        Order order = getOrderById(id);

        // Звільнити зарезервований товар
        for (OrderItem item : order.getItems()) {
            inventoryServiceClient.releaseStock(item.getProductId(), item.getQuantity());
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }
}