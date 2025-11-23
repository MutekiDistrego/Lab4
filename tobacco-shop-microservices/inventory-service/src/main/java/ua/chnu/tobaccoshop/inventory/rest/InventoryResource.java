package ua.chnu.tobaccoshop.inventory.rest;

import jakarta.annotation.security.RolesAllowed; // <--- Додати цей імпорт
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ua.chnu.tobaccoshop.inventory.model.InventoryItem;
import ua.chnu.tobaccoshop.inventory.repository.InventoryRepository;

import java.util.List;
import java.util.Map;

@Path("/api/inventory")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InventoryResource {

    @Inject
    InventoryRepository inventoryRepository;

    // --- 1. Отримання всіх записів інвентаризації ---
    // Це операція управління, доступна лише адміністраторам.
    @GET
    @RolesAllowed({"admin"})
    public List<InventoryItem> getAllInventory() {
        return inventoryRepository.findAll();
    }

    // --- 2. Отримання інвентарного запису за ID товару ---
    // Доступно адміністратору, або, можливо, internal-service (order-service).
    @GET
    @Path("/{productId}")
    @RolesAllowed({"admin"})
    public Response getInventoryByProductId(@PathParam("productId") Long productId) {
        return inventoryRepository.findByProductId(productId)
                .map(item -> Response.ok(item).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    // --- 3. Перевірка наявності ---
    // Цей метод викликається *order-service* для перевірки перед створенням замовлення.
    // Його варто обмежити ролями, які мають право створювати замовлення (user, admin).
    @GET
    @Path("/check/{productId}/{quantity}")
    @RolesAllowed({"user", "admin"})
    public Response checkAvailability(@PathParam("productId") Long productId,
                                      @PathParam("quantity") Integer quantity) {
        boolean available = inventoryRepository.checkAvailability(productId, quantity);
        return Response.ok(Map.of("available", available)).build();
    }

    // --- 4. Резервування запасу ---
    // Цей метод викликається *order-service* під час створення замовлення.
    // Його має право викликати тільки користувач, який створює замовлення.
    @POST
    @Path("/reserve/{productId}/{quantity}")
    @RolesAllowed({"user", "admin"})
    public Response reserveStock(@PathParam("productId") Long productId,
                                 @PathParam("quantity") Integer quantity) {
        boolean reserved = inventoryRepository.reserveStock(productId, quantity);
        if (reserved) {
            return Response.ok(Map.of("reserved", true)).build();
        }
        return Response.status(Response.Status.CONFLICT)
                .entity(Map.of("reserved", false, "message", "Insufficient stock"))
                .build();
    }

    // --- 5. Звільнення запасу ---
    // Цей метод викликається, наприклад, при скасуванні замовлення. Операція управління.
    @POST
    @Path("/release/{productId}/{quantity}")
    @RolesAllowed({"admin"})
    public Response releaseStock(@PathParam("productId") Long productId,
                                 @PathParam("quantity") Integer quantity) {
        boolean released = inventoryRepository.releaseStock(productId, quantity);
        return Response.ok(Map.of("released", released)).build();
    }

    // --- 6. Оновлення запасу (ручне) ---
    // Це пряма операція управління запасами, доступна лише адміністраторам.
    @PUT
    @Path("/{productId}/{quantity}")
    @RolesAllowed({"admin"})
    public Response updateStock(@PathParam("productId") Long productId,
                                @PathParam("quantity") Integer quantity) {
        inventoryRepository.updateStock(productId, quantity);
        return Response.ok().build();
    }
}