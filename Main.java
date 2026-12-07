
import commands.CommandHistory;
import facade.ShopFacade;
import handlers.*;
import logging.ConsoleLogger;
import logging.LoggingProxy;
import logging.TextFormatter;
import mediator.DeliveryService;
import mediator.PaymentSystem;
import mediator.ShopMediator;
import orders.OrderManager;
import warehouse.Warehouse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    private static ShopFacade buildFacade(LoggingProxy loggingProxy) {
        Warehouse warehouse = new Warehouse("Main", 50, loggingProxy);
        OrderManager orderManager = new OrderManager(3, 20, loggingProxy);
        PaymentSystem paymentSystem = new PaymentSystem();
        DeliveryService deliveryService = new DeliveryService();
        ShopMediator mediator = new ShopMediator(warehouse, orderManager, paymentSystem, deliveryService);
        CommandHistory history = new CommandHistory();

        ShopFacade facade = new ShopFacade(warehouse, orderManager, mediator, history, loggingProxy);

        Handler head = new AddProductHandler(facade);
        head.setNext(new ChangePriceHandler(facade))
                .setNext(new ChangeQuantityHandler(facade))
                .setNext(new MoveProductHandler(facade))
                .setNext(new RemoveProductHandler(facade))
                .setNext(new CreateOrderHandler(facade))
                .setNext(new CancelOrderHandler(facade))
                .setNext(new ConfirmPaymentHandler(facade))
                .setNext(new ShipOrderHandler(facade))
                .setNext(new ActivateDiscountHandler(facade))
                .setNext(new ShowProductsHandler(facade))
                .setNext(new ShowWarehouseHandler(facade))
                .setNext(new ShowOrdersHandler(facade))
                .setNext(new ShowStatisticsHandler(facade))
                .setNext(new SetLoggerHandler(facade))
                .setNext(new SetFormatHandler(facade))
                .setNext(new SaveShopHandler(facade))
                .setNext(new LoadShopHandler(facade))
                .setNext(new HelpHandler(facade));

        facade.setChainHead(head);
        return facade;
    }

    private static void corruptFileBytes(String filename) {
        try {
            Path path = Path.of(filename);
            if (!Files.exists(path)) {
                return;
            }
            String content = Files.readString(path, StandardCharsets.UTF_8);
            String tampered = content.replaceFirst("iPhone 15", "CorruptedPhone");
            if (tampered.equals(content)) {
                tampered = content + "\n# tampered";
            }
            Files.writeString(path, tampered, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("не удалось повредить тестовый файл: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        try (LoggingProxy loggingProxy = new LoggingProxy(new ConsoleLogger(), new TextFormatter())) {
            ShopFacade facade = buildFacade(loggingProxy);

            System.out.println("сценарий 1: сохранение текущего состояния");
            facade.processInput("add product Smartphone \"iPhone 15\" 100000 5 0.2");
            facade.processInput("create order \"Иван\" 1 courier Москва");
            facade.processInput("save shop1.sav");

            System.out.println("\nсценарий 2: загрузка сохранённого состояния");
            facade.processInput("add product Laptop \"MacBook Pro\" 200000 2 2.2");
            facade.processInput("load shop1.sav");
            facade.processInput("show products");
            facade.processInput("show orders");

            System.out.println("\nсценарий 3: загрузка повреждённого файла с ошибкой валидации");
            corruptFileBytes("shop1.sav");
            facade.processInput("load shop1.sav");
            facade.processInput("show products");

            System.out.println("\nсценарий 4: сохранение во время работы, изменение и загрузка без перезапуска");
            facade.processInput("save mid.sav");
            facade.processInput("change price 1 90000");
            facade.processInput("show products");
            facade.processInput("load mid.sav");
            facade.processInput("show products");

            System.out.println("\nсценарий 5: сохранение и восстановление активных скидок");
            facade.processInput("activate discount percent 10");
            facade.processInput("save promo.sav");
            facade.processInput("load promo.sav");
            facade.processInput("create order \"Мария\" 1 pickup Москва");
            facade.processInput("show statistics");

            System.out.println("\nВвод пользователя (введите 'help' или 'exit'):");
            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    String line = scanner.nextLine().trim();
                    if (line.equalsIgnoreCase("exit")) {
                        break;
                    }
                    if (!line.isEmpty()) {
                        facade.processInput(line);
                    }
                }
            }
        }
    }
}