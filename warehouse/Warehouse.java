package warehouse;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

import attributes.Price;
import logging.ILogger;
import logging.LogEvent;
import logging.LogLevel;
import logging.NullLogger;
import products.Product;

public class Warehouse implements Iterable<Product>, Cloneable {
    private final String name;
    private List<Product> products;
    private final int maxSize;
    private final ILogger logger;

    public Warehouse(int maxSize) {
        this("Main", maxSize, new NullLogger());
    }

    public Warehouse(int maxSize, ILogger logger) {
        this("Main", maxSize, logger);
    }

    public Warehouse(String name, int maxSize, ILogger logger) {
        if (maxSize <= 0) throw new IllegalArgumentException("Размер склада должен быть > 0");
        this.name = (name == null || name.isBlank()) ? "Main" : name;
        this.maxSize = maxSize;
        this.products = new ArrayList<>();
        this.logger = Objects.requireNonNullElseGet(logger, NullLogger::new);
    }

    public String getName() {
        return name;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public ILogger getLogger() {
        return logger;
    }

    public void replaceProducts(Warehouse source) {
        if (source == null) {
            return;
        }
        this.products = new ArrayList<>();
        for (Product p : source.products) {
            this.products.add(p.clone());
        }
    }

    public void addProduct(Product product) {
        if (products.size() >= maxSize) throw new IllegalStateException("Склад переполнен");
        products.add(product);
        logger.log(new LogEvent(
                LogLevel.INFO,
                LogEvent.SOURCE_WAREHOUSE,
                String.format("warehouse %s: received %d units of %s (#%d)",
                        name, product.getQuantity().getValue(), product.getName(), product.getId())
        ));
    }

    public void removeById(int id) {
        Product removed = findById(id);
        boolean removedFlag = products.removeIf(p -> p.getId() == id);
        if (removedFlag && removed != null) {
            logger.log(new LogEvent(
                    LogLevel.INFO,
                    LogEvent.SOURCE_WAREHOUSE,
                    String.format("warehouse %s: removed %d units of %s (#%d)",
                            name, removed.getQuantity().getValue(), removed.getName(), removed.getId())
            ));
        }
    }

    public void removeProduct(int id) {
        removeById(id);
    }

    public void moveProduct(int productId, String targetLocation) {
        Product product = findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("товар #" + productId + " не найден");
        }
        logger.log(new LogEvent(
                LogLevel.INFO,
                LogEvent.SOURCE_WAREHOUSE,
                String.format("warehouse %s: moved %s (#%d) to %s",
                        name, product.getName(), productId, targetLocation)
        ));
    }

    public void removeByIndex(int index) {
        if (index >= 0 && index < products.size()) {
            products.remove(index);
        } else {
            throw new IndexOutOfBoundsException("неверный индекс");
        }
    }

    public Product findById(int id) {
        for (Product p : products) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Warehouse '").append(name).append("' (").append(products.size()).append("/").append(maxSize).append("): ");
        if (products.isEmpty()) {
            sb.append("[empty]");
        } else {
            sb.append('[');
            for (int i = 0; i < products.size(); i++) {
                if (i > 0) sb.append(", ");
                Product p = products.get(i);
                sb.append(p.getName()).append('=').append(p.getQuantity().getValue());
            }
            sb.append(']');
        }
        return sb.toString();
    }

    @Override
    public Warehouse clone() {
        try {
            Warehouse cloned = (Warehouse) super.clone();
            cloned.products = new ArrayList<>();
            for (Product p : this.products) {
                cloned.products.add(p.clone());
            }
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }

    @Override
    public Iterator<Product> iterator() {
        return new WarehouseIterator();
    }

    public Iterator<Product> filterByCategory(String category) {
        return new CategoryFilterIterator(category);
    }

    public Iterator<Product> filterByPrice(Price targetPrice) {
        return new PriceFilterIterator(targetPrice);
    }

    private class WarehouseIterator implements Iterator<Product> {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() { return currentIndex < products.size(); }

        @Override
        public Product next() {
            if (!hasNext()) throw new NoSuchElementException();
            return products.get(currentIndex++);
        }
    }

    private class CategoryFilterIterator implements Iterator<Product> {
        private int index = 0;
        private String category;

        public CategoryFilterIterator(String category) {
            this.category = category;
            advanceToNextValid();
        }

        private void advanceToNextValid() {
            while (index < products.size() && !products.get(index).getCategory().equals(category)) {
                index++;
            }
        }

        @Override
        public boolean hasNext() { return index < products.size(); }

        @Override
        public Product next() {
            if (!hasNext()) throw new NoSuchElementException();
            Product p = products.get(index);
            index++;
            advanceToNextValid();
            return p;
        }
    }

    private class PriceFilterIterator implements Iterator<Product> {
        private int index = 0;
        private Price targetPrice;

        public PriceFilterIterator(Price targetPrice) {
            this.targetPrice = targetPrice;
            advanceToNextValid();
        }

        private void advanceToNextValid() {
            while (index < products.size() && products.get(index).getPrice().getValue() != targetPrice.getValue()) {
                index++;
            }
        }

        @Override
        public boolean hasNext() { return index < products.size(); }

        @Override
        public Product next() {
            if (!hasNext()) throw new NoSuchElementException();
            Product p = products.get(index);
            index++;
            advanceToNextValid();
            return p;
        }
    }
}