package ua.chnu.tobaccoshop.product.rest;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import ua.chnu.tobaccoshop.product.model.Product;
import ua.chnu.tobaccoshop.product.repository.ProductRepository;

import java.util.List;

/**
 * Ресурс для керування товарами.
 * Доступ до ВСІХ методів цього класу мають лише користувачі з роллю "admin".
 */
@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
// 🎯 Єдина анотація: ВСІ методи цього класу вимагають роль "admin"
@RolesAllowed({"admin"})
public class ProductResource {

    @Inject
    ProductRepository productRepository;

    // 1. Отримання списку товарів (Успадковує @RolesAllowed({"admin"}))
    @GET
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // 2. Отримання товару за ID (Успадковує @RolesAllowed({"admin"}))
    @GET
    @Path("/{id}")
    public Response getProductById(@PathParam("id") Long id) {
        return productRepository.findById(id)
                .map(product -> Response.ok(product).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    // 3. Отримання товарів за типом (Успадковує @RolesAllowed({"admin"}))
    @GET
    @Path("/type/{type}")
    public List<Product> getProductsByType(@PathParam("type") String type) {
        return productRepository.findByType(type);
    }

    // 4. Створення товару (Успадковує @RolesAllowed({"admin"}))
    @POST
    public Response createProduct(Product product) {
        Product created = productRepository.addProduct(product);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    // 5. Оновлення товару (Успадковує @RolesAllowed({"admin"}))
    @PUT
    @Path("/{id}")
    public Response updateProduct(@PathParam("id") Long id, Product product) {
        return productRepository.updateProduct(id, product)
                .map(updated -> Response.ok(updated).build())
                .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    // 6. Видалення товару (Успадковує @RolesAllowed({"admin"}))
    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") Long id) {
        boolean deleted = productRepository.deleteProduct(id);
        return deleted ? Response.noContent().build()
                : Response.status(Response.Status.NOT_FOUND).build();
    }
}