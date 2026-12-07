package memento;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ShopLoader {
    public ShopMemento load(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("имя файла загрузки не может быть пустым");
        }
        Path path = Path.of(filename.trim());
        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IllegalArgumentException("файл сохранения не найден: " + path);
        }

        String signatureLine;
        String versionLine;
        String checksumLine;
        String jsonPayload;

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            signatureLine = reader.readLine();
            if (!FileValidator.validateSignature(signatureLine)) {
                throw new IllegalArgumentException("Неверная сигнатура файла сохранения (ожидается " + FileValidator.SIGNATURE + ")");
            }

            versionLine = reader.readLine();
            if (!FileValidator.validateVersion(versionLine)) {
                throw new IllegalArgumentException("Неподдерживаемая или повреждённая версия формата сохранения: " + versionLine);
            }

            checksumLine = reader.readLine();
            List<String> lines = reader.lines().toList();
            if (lines.isEmpty()) {
                throw new IllegalArgumentException("Файл сохранения не содержит данных состояния");
            }
            jsonPayload = String.join("\n", lines);
        } catch (IOException e) {
            throw new IllegalArgumentException("Ошибка чтения файла сохранения: " + path + " (" + e.getMessage() + ")", e);
        }

        if (!FileValidator.validateChecksum(checksumLine, jsonPayload)) {
            throw new IllegalArgumentException("Контрольная сумма файла не совпадает — файл повреждён или изменён");
        }

        return parseMementoFromJson(jsonPayload, checksumLine.substring("SHA256=".length()).trim());
    }

    public ShopMemento parseMementoFromJson(String json, String checksum) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("Пустое JSON-тело снимка");
        }

        int version = extractInt(json, "version", FileValidator.SUPPORTED_VERSION);
        if (version != FileValidator.SUPPORTED_VERSION) {
            throw new IllegalArgumentException("Неверная версия снимка в JSON: " + version);
        }

        String settingsBlock = extractObjectBlock(json, "shopSettings");
        ShopSettingsData settings = new ShopSettingsData(
                extractInt(settingsBlock, "maxActiveOrders", 3),
                extractInt(settingsBlock, "warehouseLoadLimit", 50),
                extractString(settingsBlock, "defaultDeliveryType", "pickup"),
                extractString(settingsBlock, "region", "Москва"),
                extractDouble(settingsBlock, "vatRate", 20.0)
        );

        List<ProductData> products = new ArrayList<>();
        for (String obj : extractArrayObjects(extractArrayBlock(json, "productsData"))) {
            products.add(new ProductData(
                    extractInt(obj, "id", 0),
                    extractString(obj, "name", ""),
                    extractString(obj, "category", ""),
                    extractInt(obj, "price", 0),
                    extractDouble(obj, "weight", 0.0),
                    extractString(obj, "manufacturer", "Generic"),
                    extractString(obj, "baseCharacteristics", "")
            ));
        }

        List<WarehouseStockData> stock = new ArrayList<>();
        for (String obj : extractArrayObjects(extractArrayBlock(json, "warehouseStock"))) {
            stock.add(new WarehouseStockData(
                    extractString(obj, "warehouseId", "Main"),
                    extractInt(obj, "productId", 0),
                    extractInt(obj, "quantity", 0)
            ));
        }

        List<OrderData> orders = new ArrayList<>();
        for (String obj : extractArrayObjects(extractArrayBlock(json, "ordersData"))) {
            String itemsArray = extractOptionalArrayBlock(obj, "items");
            List<OrderItemData> items = new ArrayList<>();
            for (String itemObj : extractArrayObjects(itemsArray)) {
                items.add(new OrderItemData(
                        extractInt(itemObj, "productId", 0),
                        extractString(itemObj, "productName", ""),
                        extractString(itemObj, "category", ""),
                        extractDouble(itemObj, "weight", 0.0),
                        extractInt(itemObj, "quantity", 0),
                        extractInt(itemObj, "priceAtOrder", 0)
                ));
            }
            List<String> applied = extractStringArray(extractOptionalArrayBlock(obj, "appliedDiscounts"));
            orders.add(new OrderData(
                    extractInt(obj, "id", 0),
                    extractString(obj, "customer", ""),
                    extractString(obj, "region", "Москва"),
                    items,
                    extractString(obj, "status", "PENDING"),
                    extractString(obj, "deliveryType", "pickup"),
                    applied,
                    extractDouble(obj, "itemsPriceAfterDiscounts", 0.0),
                    extractDouble(obj, "cashbackEarned", 0.0),
                    extractBoolean(obj, "freeDelivery", false),
                    extractString(obj, "createdAt", "")
            ));
        }

        List<DiscountData> discounts = new ArrayList<>();
        for (String obj : extractArrayObjects(extractArrayBlock(json, "activeDiscounts"))) {
            discounts.add(new DiscountData(
                    extractString(obj, "type", "percent"),
                    extractDouble(obj, "percent", 0.0),
                    extractDouble(obj, "cashbackRate", 0.0),
                    extractString(obj, "giftName", ""),
                    extractBoolean(obj, "active", true),
                    extractString(obj, "validUntil", "2099-12-31")
            ));
        }

        return new ShopMemento(products, stock, orders, discounts, settings, version, checksum);
    }

    private String extractObjectBlock(String json, String key) {
        int idx = findKeyValueIndex(json, key);
        int start = json.indexOf('{', idx);
        if (start < 0) {
            throw new IllegalArgumentException("Отсутствует объект '" + key + "' в файле сохранения");
        }
        return extractBalancedBlock(json, start, '{', '}');
    }

    private String extractArrayBlock(String json, String key) {
        int idx = findKeyValueIndex(json, key);
        int start = json.indexOf('[', idx);
        if (start < 0) {
            throw new IllegalArgumentException("Отсутствует массив '" + key + "' в файле сохранения");
        }
        return extractBalancedBlock(json, start, '[', ']');
    }

    private String extractOptionalArrayBlock(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:").matcher(json);
        if (!m.find()) {
            return "[]";
        }
        int start = json.indexOf('[', m.end());
        if (start < 0) {
            return "[]";
        }
        return extractBalancedBlock(json, start, '[', ']');
    }

    private int findKeyValueIndex(String json, String key) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:").matcher(json);
        if (!m.find()) {
            throw new IllegalArgumentException("Отсутствует обязательное поле '" + key + "'");
        }
        return m.end();
    }

    private String extractBalancedBlock(String text, int startIndex, char openChar, char closeChar) {
        int depth = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = startIndex; i < text.length(); i++) {
            char c = text.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\') {
                escaped = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (!inString) {
                if (c == openChar) {
                    depth++;
                } else if (c == closeChar) {
                    depth--;
                    if (depth == 0) {
                        return text.substring(startIndex, i + 1);
                    }
                }
            }
        }
        throw new IllegalArgumentException("Несбалансированные скобки в файле сохранения");
    }

    private List<String> extractArrayObjects(String arrayJson) {
        List<String> result = new ArrayList<>();
        if (arrayJson == null || arrayJson.isBlank()) {
            return result;
        }
        String trimmed = arrayJson.trim();
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) {
            throw new IllegalArgumentException("Некорректный формат массива в JSON");
        }
        int i = 1;
        int end = trimmed.length() - 1;
        while (i < end) {
            while (i < end && Character.isWhitespace(trimmed.charAt(i))) {
                i++;
            }
            if (i >= end) {
                break;
            }
            if (trimmed.charAt(i) == '{') {
                String obj = extractBalancedBlock(trimmed, i, '{', '}');
                result.add(obj);
                i += obj.length();
            } else {
                i++;
            }
        }
        return result;
    }

    private List<String> extractStringArray(String arrayJson) {
        List<String> list = new ArrayList<>();
        if (arrayJson == null || arrayJson.isBlank()) {
            return list;
        }
        Matcher m = Pattern.compile("\"((?:\\\\.|[^\"])*)\"").matcher(arrayJson);
        while (m.find()) {
            list.add(unescapeJson(m.group(1)));
        }
        return list;
    }

    private String extractString(String block, String key, String defaultVal) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").matcher(block);
        if (!m.find()) {
            return defaultVal;
        }
        return unescapeJson(m.group(1));
    }

    private int extractInt(String block, String key, int defaultVal) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+)").matcher(block);
        if (!m.find()) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(m.group(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное целое число для поля '" + key + "'", e);
        }
    }

    private double extractDouble(String block, String key, double defaultVal) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)").matcher(block);
        if (!m.find()) {
            return defaultVal;
        }
        try {
            return Double.parseDouble(m.group(1));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное число с плавающей точкой для поля '" + key + "'", e);
        }
    }

    private boolean extractBoolean(String block, String key, boolean defaultVal) {
        Matcher m = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*(true|false)").matcher(block);
        if (!m.find()) {
            return defaultVal;
        }
        return Boolean.parseBoolean(m.group(1));
    }

    private String unescapeJson(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c == '\\' && i + 1 < raw.length()) {
                char next = raw.charAt(++i);
                switch (next) {
                    case '\\' -> out.append('\\');
                    case '"' -> out.append('"');
                    case 'n' -> out.append('\n');
                    case 'r' -> out.append('\r');
                    case 't' -> out.append('\t');
                    default -> out.append(next);
                }
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}