package memento;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

public class ShopSaver {
    public void save(ShopSystem shopSystem, String filename) {
        if (shopSystem == null) {
            throw new IllegalArgumentException("ShopSystem не может быть null");
        }
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("имя файла сохранения не может быть пустым");
        }

        ShopMemento memento = shopSystem.createMemento();
        String jsonPayload = serializeMementoToJson(memento);
        String checksum = FileValidator.computeSha256Hex(jsonPayload);

        Path targetPath = Path.of(filename.trim());
        try {
            Path parent = targetPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(targetPath, StandardCharsets.UTF_8)) {
                writer.write(FileValidator.SIGNATURE);
                writer.newLine();
                writer.write("VERSION=" + memento.getVersion());
                writer.newLine();
                writer.write("SHA256=" + checksum);
                writer.newLine();
                writer.write(jsonPayload);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка записи файла сохранения: " + targetPath, e);
        }
    }

    public String serializeMementoToJson(ShopMemento memento) {
        Objects.requireNonNull(memento, "memento не может быть null");
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"version\": ").append(memento.getVersion()).append(",\n");
        sb.append("  \"shopSettings\": ").append(settingsToJson(memento.getShopSettings())).append(",\n");
        sb.append("  \"productsData\": ").append(productsToJson(memento.getProductsData())).append(",\n");
        sb.append("  \"warehouseStock\": ").append(stockToJson(memento.getWarehouseStock())).append(",\n");
        sb.append("  \"ordersData\": ").append(ordersToJson(memento.getOrdersData())).append(",\n");
        sb.append("  \"activeDiscounts\": ").append(discountsToJson(memento.getActiveDiscounts())).append("\n");
        sb.append("}");
        return sb.toString();
    }

    private String settingsToJson(ShopSettingsData s) {
        return "{\n"
                + "    \"maxActiveOrders\": " + s.getMaxActiveOrders() + ",\n"
                + "    \"warehouseLoadLimit\": " + s.getWarehouseLoadLimit() + ",\n"
                + "    \"defaultDeliveryType\": \"" + escapeJson(s.getDefaultDeliveryType()) + "\",\n"
                + "    \"region\": \"" + escapeJson(s.getRegion()) + "\",\n"
                + "    \"vatRate\": " + s.getVatRate() + "\n"
                + "  }";
    }

    private String productsToJson(List<ProductData> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            ProductData p = list.get(i);
            sb.append("    {\n")
                    .append("      \"id\": ").append(p.getId()).append(",\n")
                    .append("      \"name\": \"").append(escapeJson(p.getName())).append("\",\n")
                    .append("      \"category\": \"").append(escapeJson(p.getCategory())).append("\",\n")
                    .append("      \"price\": ").append(p.getPrice()).append(",\n")
                    .append("      \"weight\": ").append(p.getWeight()).append(",\n")
                    .append("      \"manufacturer\": \"").append(escapeJson(p.getManufacturer())).append("\",\n")
                    .append("      \"baseCharacteristics\": \"").append(escapeJson(p.getBaseCharacteristics())).append("\"\n")
                    .append("    }");
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    private String stockToJson(List<WarehouseStockData> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            WarehouseStockData w = list.get(i);
            sb.append("    {\n")
                    .append("      \"warehouseId\": \"").append(escapeJson(w.getWarehouseId())).append("\",\n")
                    .append("      \"productId\": ").append(w.getProductId()).append(",\n")
                    .append("      \"quantity\": ").append(w.getQuantity()).append("\n")
                    .append("    }");
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    private String ordersToJson(List<OrderData> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            OrderData o = list.get(i);
            sb.append("    {\n")
                    .append("      \"id\": ").append(o.getId()).append(",\n")
                    .append("      \"customer\": \"").append(escapeJson(o.getCustomer())).append("\",\n")
                    .append("      \"region\": \"").append(escapeJson(o.getRegion())).append("\",\n")
                    .append("      \"status\": \"").append(escapeJson(o.getStatus())).append("\",\n")
                    .append("      \"deliveryType\": \"").append(escapeJson(o.getDeliveryType())).append("\",\n")
                    .append("      \"itemsPriceAfterDiscounts\": ").append(o.getItemsPriceAfterDiscounts()).append(",\n")
                    .append("      \"cashbackEarned\": ").append(o.getCashbackEarned()).append(",\n")
                    .append("      \"freeDelivery\": ").append(o.isFreeDelivery()).append(",\n")
                    .append("      \"createdAt\": \"").append(escapeJson(o.getCreatedAt())).append("\",\n")
                    .append("      \"appliedDiscounts\": ").append(stringListToJson(o.getAppliedDiscounts())).append(",\n")
                    .append("      \"items\": ").append(orderItemsToJson(o.getItems())).append("\n")
                    .append("    }");
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    private String orderItemsToJson(List<OrderItemData> items) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < items.size(); i++) {
            OrderItemData item = items.get(i);
            sb.append("        {\n")
                    .append("          \"productId\": ").append(item.getProductId()).append(",\n")
                    .append("          \"productName\": \"").append(escapeJson(item.getProductName())).append("\",\n")
                    .append("          \"category\": \"").append(escapeJson(item.getCategory())).append("\",\n")
                    .append("          \"weight\": ").append(item.getWeight()).append(",\n")
                    .append("          \"quantity\": ").append(item.getQuantity()).append(",\n")
                    .append("          \"priceAtOrder\": ").append(item.getPriceAtOrder()).append("\n")
                    .append("        }");
            if (i < items.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("      ]");
        return sb.toString();
    }

    private String discountsToJson(List<DiscountData> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            DiscountData d = list.get(i);
            sb.append("    {\n")
                    .append("      \"type\": \"").append(escapeJson(d.getType())).append("\",\n")
                    .append("      \"percent\": ").append(d.getPercent()).append(",\n")
                    .append("      \"cashbackRate\": ").append(d.getCashbackRate()).append(",\n")
                    .append("      \"giftName\": \"").append(escapeJson(d.getGiftName())).append("\",\n")
                    .append("      \"active\": ").append(d.isActive()).append(",\n")
                    .append("      \"validUntil\": \"").append(escapeJson(d.getValidUntil())).append("\"\n")
                    .append("    }");
            if (i < list.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("  ]");
        return sb.toString();
    }

    private String stringListToJson(List<String> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append('"').append(escapeJson(values.get(i))).append('"');
        }
        sb.append("]");
        return sb.toString();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> out.append("\\\\");
                case '"' -> out.append("\\\"");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}