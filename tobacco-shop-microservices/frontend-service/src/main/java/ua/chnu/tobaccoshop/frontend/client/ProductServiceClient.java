package ua.chnu.tobaccoshop.frontend.client;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import ua.chnu.tobaccoshop.frontend.model.ProductDTO;

import java.util.List;

@RegisterRestClient(configKey = "product-service")
@Path("/api/products")
public interface ProductServiceClient {

    @GET
    List<ProductDTO> getAllProducts();

    @GET
    @Path("/{id}")
    ProductDTO getProductById(@PathParam("id") Long id);
}