package ua.chnu.tobaccoshop.order.rest;

import jakarta.annotation.security.RolesAllowed; // <--- Необхідний імпорт!
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ua.chnu.tobaccoshop.order.model.Order;
import ua.chnu.tobaccoshop.order.service.OrderService;

import java.util.List;
import java.util.Map;

@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject
    OrderService orderService;

    // --- 1. Отримання всіх замовлень ---
    // Доступно користувачам (для перегляду своїх) та адміністраторам (для перегляду всіх).
    // У реальному житті тут потрібно фільтрувати замовлення за ID користувача, але для ЛР
    // часто вимагають загальну анотацію ролей.
    @GET
    @RolesAllowed({"user", "admin"})
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    // --- 2. Отримання замовлення за ID ---
    // Доступно користувачам (для перегляду свого) та адміністраторам.
    @GET
    @Path("/{id}")
    @RolesAllowed({"user", "admin"})
    public Response getOrderById(@PathParam("id") Long id) {
        try {
            Order order = orderService.getOrderById(id);
            return Response.ok(order).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    // --- 3. Створення замовлення ---
    // Доступно звичайним користувачам.
    @POST
    @RolesAllowed({"user", "admin"})
    public Response createOrder(Order order) {
        try {
            Order created = orderService.createOrder(order);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    // --- 4. Скасування замовлення ---
    // Доступно користувачам (для скасування свого) та адміністраторам.
    @DELETE
    @Path("/{id}")
    @RolesAllowed({"user", "admin"})
    public Response cancelOrder(@PathParam("id") Long id) {
        try {
            orderService.cancelOrder(id);
            return Response.ok(Map.of("message", "Order cancelled")).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}