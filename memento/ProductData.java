package memento;

import java.util.Objects;

public class ProductData {
    private final int id;
    private final String name;
    private final String category;
    private final int price;
    private final double weight;
    private final String manufacturer;
    private final String baseCharacteristics;

    public ProductData(int id,
                       String name,
                       String category,
                       int price,
                       double weight,
                       String manufacturer,
                       String baseCharacteristics) {
        this.id = id;
        this.name = Objects.requireNonNullElse(name, "");
        this.category = Objects.requireNonNullElse(category, "");
        this.price = price;
        this.weight = weight;
        this.manufacturer = Objects.requireNonNullElse(manufacturer, "generic");
        this.baseCharacteristics = Objects.requireNonNullElse(baseCharacteristics, "");
    }

    public ProductData copy() {
        return new ProductData(id, name, category, price, weight, manufacturer, baseCharacteristics);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public int getPrice() {
        return price;
    }

    public double getWeight() {
        return weight;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public String getBaseCharacteristics() {
        return baseCharacteristics;
    }
}