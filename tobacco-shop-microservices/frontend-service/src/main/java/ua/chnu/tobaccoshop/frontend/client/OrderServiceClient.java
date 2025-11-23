package ua.chnu.tobaccoshop.frontend.client;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import ua.chnu.tobaccoshop.frontend.model.CreateOrderRequest;
import ua.chnu.tobaccoshop.frontend.model.OrderDTO;

import java.util.List;

@RegisterRestClient(configKey = "order-service")
@Path("/api/orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface OrderServiceClient {

    @GET
    List<OrderDTO> getAllOrders();

    @POST
    OrderDTO createOrder(CreateOrderRequest request);
}