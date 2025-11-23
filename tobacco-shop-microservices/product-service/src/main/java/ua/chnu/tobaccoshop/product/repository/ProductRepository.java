package ua.chnu.tobaccoshop.product.repository;

import jakarta.enterprise.context.ApplicationScoped;
import ua.chnu.tobaccoshop.product.model.Product;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@ApplicationScoped
public class ProductRepository {
    private final Map<Long, Product> products = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public ProductRepository() {
        // Фейкові дані
        addProduct(new Product(null, "Marlboro Red", "CIGARETTE", "Marlboro", 85.0, "Класичні міцні сигарети", 18));
        addProduct(new Product(null, "Parliament Aqua Blue", "CIGARETTE", "Parliament", 95.0, "Легкі сигарети з фільтром", 18));
        addProduct(new Product(null, "Cohiba Robusto", "CIGAR", "Cohiba", 450.0, "Преміум кубинська сигара", 18));
        addProduct(new Product(null, "Mac Baren Vanilla", "TOBACCO", "Mac Baren", 320.0, "Ароматизований тютюн для трубки", 18));
        addProduct(new Product(null, "Zippo Classic", "ACCESSORY", "Zippo", 890.0, "Класична запальничка", 0));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }

    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    public Product addProduct(Product product) {
        if (product.getId() == null) {
            product.setId(idGenerator.incrementAndGet());
        }
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> updateProduct(Long id, Product product) {
        if (products.containsKey(id)) {
            product.setId(id);
            products.put(id, product);
            return Optional.of(product);
        }
        return Optional.empty();
    }

    public boolean deleteProduct(Long id) {
        return products.remove(id) != null;
    }

    public List<Product> findByType(String type) {
        return products.values().stream()
                .filter(p -> p.getType().equalsIgnoreCase(type))
                .toList();
    }
}