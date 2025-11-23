package ua.chnu.tobaccoshop.product.model;

public class Product {
    private Long id;
    private String name;
    private String type; // CIGARETTE, CIGAR, TOBACCO, ACCESSORY
    private String brand;
    private Double price;
    private String description;
    private Integer ageRestriction;

    // Конструктори
    public Product() {}

    public Product(Long id, String name, String type, String brand, Double price, String description, Integer ageRestriction) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.brand = brand;
        this.price = price;
        this.description = description;
        this.ageRestriction = ageRestriction;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getAgeRestriction() { return ageRestriction; }
    public void setAgeRestriction(Integer ageRestriction) { this.ageRestriction = ageRestriction; }
}