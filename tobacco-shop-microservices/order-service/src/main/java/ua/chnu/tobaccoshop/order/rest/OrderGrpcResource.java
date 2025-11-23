package ua.chnu.tobaccoshop.order.rest;

import jakarta.annotation.security.RolesAllowed; // <--- Додайте цей імпорт
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ua.chnu.tobaccoshop.order.model.Order;
import ua.chnu.tobaccoshop.order.service.OrderServiceGrpc;

import java.util.Map;

@Path("/api/orders-grpc")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class OrderGrpcResource {

    @Inject
    OrderServiceGrpc orderServiceGrpc;

    // --- 1. Створення замовлення через gRPC ---
    // Доступно користувачам (для створення) та адміністраторам.
    @POST
    @RolesAllowed({"user", "admin"}) // <--- Додано захист
    public Response createOrderWithGrpc(Order order) {
        try {
            Order created = orderServiceGrpc.createOrderWithGrpc(order);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }

    // --- 2. Скасування замовлення через gRPC ---
    // Доступно користувачам (для скасування свого) та адміністраторам.
    @DELETE
    @Path("/{id}")
    @RolesAllowed({"user", "admin"}) // <--- Додано захист
    public Response cancelOrderWithGrpc(@PathParam("id") Long id) {
        try {
            orderServiceGrpc.cancelOrderWithGrpc(id);
            return Response.ok(Map.of("message", "Order cancelled via gRPC")).build();
        } catch (RuntimeException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", e.getMessage()))
                    .build();
        }
    }
}