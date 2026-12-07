package factories;

import products.Product;

public abstract class ProductFactory {
    public abstract Product createProduct(String name, int price, int quantity, double weight);

    public Product createProductWithId(int id, String name, int price, int quantity, double weight) {
        Product created = createProduct(name, price, quantity, weight);
        try {
            var field = Product.class.getDeclaredField("id");
            field.setAccessible(true);
            field.setInt(created, id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("не удалось восстановить ID товара: " + id, e);
        }
        return created;
    }
}