package ua.chnu.tobaccoshop.order.client;

import jakarta.ws.rs.*;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.Map;

@RegisterRestClient(configKey = "inventory-service")
@Path("/api/inventory")
public interface InventoryServiceClient {

    @POST
    @Path("/reserve/{productId}/{quantity}")
    Map<String, Object> reserveStock(@PathParam("productId") Long productId,
                                     @PathParam("quantity") Integer quantity);

    @POST
    @Path("/release/{productId}/{quantity}")
    Map<String, Object> releaseStock(@PathParam("productId") Long productId,
                                     @PathParam("quantity") Integer quantity);
}