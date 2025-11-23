package ua.chnu.tobaccoshop.frontend.resource;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.PermitAll; // <-- Новий імпорт для відкритого доступу
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import ua.chnu.tobaccoshop.frontend.client.OrderServiceClient;
import ua.chnu.tobaccoshop.frontend.client.ProductServiceClient;
import ua.chnu.tobaccoshop.frontend.model.CreateOrderRequest;
import ua.chnu.tobaccoshop.frontend.model.OrderDTO;
import ua.chnu.tobaccoshop.frontend.model.ProductDTO;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Ресурс для відображення фронтенд-сторінок (MVC).
 * Більшість сторінок вимагають автентифікації.
 */
@Path("/")
// 🎯 Основна анотація: Захищаємо більшість шляхів ролями "user" або "admin"
@RolesAllowed({"user", "admin"})
public class FrontendResource {

    // Впровадження клієнтів для взаємодії з backend
    @Inject @RestClient
    ProductServiceClient productServiceClient;

    @Inject @RestClient
    OrderServiceClient orderServiceClient;

    // Впровадження Keycloak / OIDC Identity
    @Inject
    SecurityIdentity identity;

    // Впровадження Qute шаблонів
    @Inject
    Template index;

    @Inject
    Template products;

    @Inject
    Template orders;

    @Inject
    Template createOrder;

    // --- 1. Головна сторінка ---
    @GET
    // Успадковує @RolesAllowed({"user", "admin"}) від класу
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getIndex() {
        // Використовуємо identity для отримання імені та email
        String userName = identity.getAttribute("preferred_username");
        String userEmail = identity.getAttribute("email");

        return index.data("userName", userName, "userEmail", userEmail);
    }

    // --- 2. Сторінка каталогу товарів (ВІДКРИТИЙ ДОСТУП) ---
    @GET
    @Path("/products")
    @RolesAllowed({"admin"})// 🛑 РОБИМО ЦЕЙ МЕТОД ПОВНІСТЮ ВІДКРИТИМ
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getProducts() {
        // Увага: Оскільки цей метод @PermitAll, identity тут може бути неіснуючим (null)
        // Якщо ви використовуєте ідентифікатор усередині, це може викликати помилку.
        List<ProductDTO> allProducts = productServiceClient.getAllProducts();
        return products.data("products", allProducts);
    }

    // --- 3. Сторінка зі списком замовлень ---
    @GET
    @Path("/orders")
    // Успадковує @RolesAllowed({"user", "admin"}) від класу
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getOrders() {
        List<OrderDTO> allOrders = orderServiceClient.getAllOrders();
        return orders.data("orders", allOrders);
    }

    // --- 4. Сторінка створення замовлення (GET) ---
    @GET
    @Path("/create-order")
    // Зберігаємо явну вимогу ролей, щоб не успадковувати відкритості
    @RolesAllowed({"user", "admin"})
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getCreateOrderPage() {
        List<ProductDTO> allProducts = productServiceClient.getAllProducts();
        return createOrder.data("products", allProducts);
    }

    // --- 5. Обробка створення замовлення (POST) ---
    @POST
    @Path("/create-order")
    // Зберігаємо явну вимогу ролей, щоб не успадковувати відкритості
    @RolesAllowed({"user", "admin"})
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance createOrder(@FormParam("customerName") String customerName,
                                        @FormParam("customerAge") String customerAge,
                                        @FormParam("productId[]") List<Long> productIds,
                                        @FormParam("quantity[]") List<Integer> quantities) {

        // ... Логіка перевірки віку та створення замовлення ...

        // Перевірка віку, оскільки Keycloak може мати лише email/name
        if (Integer.parseInt(customerAge) < 18) {
            List<ProductDTO> allProducts = productServiceClient.getAllProducts();
            return createOrder.data("products", allProducts, "error", "Ви повинні бути старше 18 років, щоб робити замовлення.");
        }

        // Побудова запиту CreateOrderRequest з параметрів форми
        CreateOrderRequest request = new CreateOrderRequest();
        request.customerName = customerName;
        request.customerAge = customerAge;
        request.items = productIds.stream()
                .map(productId -> {
                    int index = productIds.indexOf(productId);
                    return new ua.chnu.tobaccoshop.frontend.model.OrderItemRequest(productId, quantities.get(index));
                })
                .collect(Collectors.toList());

        try {
            orderServiceClient.createOrder(request);
            // Перенаправлення на сторінку замовлень після успішного створення
            return orders.data("orders", orderServiceClient.getAllOrders());
        } catch (Exception e) {
            // Обробка помилки, наприклад, якщо inventory-service відмовив
            List<ProductDTO> allProducts = productServiceClient.getAllProducts();
            return createOrder.data("products", allProducts, "error", "Помилка при створенні замовлення: " + e.getMessage());
        }
    }
    @GET
    @Path("/login")
    @Authenticated
    public Response login() {
        return Response.seeOther(URI.create("/")).build();}
}