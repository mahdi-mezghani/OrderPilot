package com.orderpilot.client;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Consumer;

public class OrderPilotApplication extends Application {
    private final RestClient rest = new RestClient();
    private final BorderPane root = new BorderPane();
    private final VBox navigation = new VBox(8);
    private final Label connectionState = new Label("API: checking...");
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        root.setStyle("-fx-background-color:#f3f6fa;");
        navigation.setPadding(new Insets(22, 14, 18, 14));
        navigation.setPrefWidth(205);
        navigation.setStyle("-fx-background-color:#17324d;");
        Label brand = new Label("ORDERPILOT");
        brand.setStyle("-fx-text-fill:white;-fx-font-size:20px;-fx-font-weight:bold;");
        Label subtitle = new Label("Merchant workspace");
        subtitle.setStyle("-fx-text-fill:#b9c9d8;-fx-font-size:12px;");
        navigation.getChildren().addAll(brand, subtitle, new Separator());
        addNavigation("Dashboard", this::showDashboard);
        addNavigation("Products", this::showProducts);
        addNavigation("Customers", this::showCustomers);
        addNavigation("Orders", this::showOrders);
        addNavigation("Deliveries", this::showShipments);
        addNavigation("Usage", this::showUsage);
        VBox spacer = new VBox();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        connectionState.setStyle("-fx-text-fill:#b9c9d8;-fx-font-size:11px;");
        navigation.getChildren().addAll(spacer, connectionState);
        root.setLeft(navigation);
        stage.setTitle("OrderPilot - Merchant Workspace");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(new Scene(root, 1120, 740));
        stage.show();
        showDashboard();
    }

    private void addNavigation(String label, Runnable action) {
        Button button = new Button(label);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle("-fx-background-color:transparent;-fx-text-fill:white;-fx-font-size:14px;-fx-padding:10 12;");
        button.setOnAction(event -> action.run());
        navigation.getChildren().add(button);
    }

    private VBox page(String title, String subtitle) {
        VBox page = new VBox(14);
        page.setPadding(new Insets(24));
        Label heading = new Label(title);
        heading.setStyle("-fx-font-size:26px;-fx-font-weight:bold;-fx-text-fill:#17324d;");
        Label description = new Label(subtitle);
        description.setStyle("-fx-text-fill:#65758b;-fx-font-size:13px;");
        page.getChildren().addAll(heading, description);
        root.setCenter(page);
        return page;
    }

    private void showDashboard() {
        VBox content = page("Dashboard", "A live overview of orders, stock, and usage charges.");
        Button refresh = new Button("Refresh dashboard");
        GridPane cards = new GridPane();
        cards.setHgap(12);
        cards.setVgap(12);
        Label orders = metric("Orders", "—");
        Label value = metric("Order value", "—");
        Label usage = metric("Usage charges", "—");
        Label lowStock = metric("Low stock", "—");
        cards.add(card(orders), 0, 0);
        cards.add(card(value), 1, 0);
        cards.add(card(usage), 0, 1);
        cards.add(card(lowStock), 1, 1);
        ColumnConstraints column = new ColumnConstraints();
        column.setPercentWidth(50);
        cards.getColumnConstraints().addAll(column, new ColumnConstraints());
        HBox.setHgrow(cards, Priority.ALWAYS);
        VBox.setVgrow(cards, Priority.ALWAYS);
        refresh.setOnAction(event -> runUi(() -> {
            JsonNode orderList = rest.get("/orders");
            JsonNode products = rest.get("/products");
            JsonNode usageSummary = rest.get("/usage/summary");
            BigDecimal orderTotal = BigDecimal.ZERO;
            for (JsonNode order : orderList) {
                if (!"CANCELLED".equals(text(order, "status"))) {
                    orderTotal = orderTotal.add(decimal(order, "totalAmount"));
                }
            }
            int lowCount = 0;
            for (JsonNode product : products) {
                if (product.path("stockQuantity").asInt(Integer.MAX_VALUE) <= 4) lowCount++;
            }
            Map<String, Integer> statusCounts = new LinkedHashMap<>();
            for (JsonNode order : orderList) {
                statusCounts.merge(text(order, "status"), 1, Integer::sum);
            }
            orders.setText("Orders\n" + orderList.size() + "\n" + statusCounts);
            value.setText("Order value\n" + orderTotal.toPlainString() + " TND");
            usage.setText("Usage charges\n" + usageSummary.path("totalCharges").asText("0.000") + " TND");
            lowStock.setText("Low-stock products\n" + lowCount);
            connectionState.setText("API: connected");
        }));
        content.getChildren().addAll(refresh, cards);
        VBox.setVgrow(cards, Priority.ALWAYS);
        root.setCenter(content);
        refresh.fire();
    }

    private Label metric(String heading, String initial) {
        Label label = new Label(heading + "\n" + initial);
        label.setStyle("-fx-font-size:18px;-fx-text-fill:#17324d;-fx-font-weight:bold;");
        return label;
    }

    private Node card(Node content) {
        StackPane card = new StackPane(content);
        card.setPadding(new Insets(22));
        card.setStyle("-fx-background-color:white;-fx-background-radius:9;-fx-border-color:#e1e8f0;-fx-border-radius:9;");
        card.setMinHeight(130);
        return card;
    }

    private void showProducts() {
        String[] columns = {"id", "sku", "name", "price", "stockQuantity", "active"};
        Runnable refresh = () -> loadTable("/products", columns,
                "Products", "Manage products and available inventory.",
                List.of(action("Add product", () -> editProduct(null)),
                        action("Edit selected", () -> selectedAction(this::editProduct)),
                        action("Deactivate selected", () -> selectedAction(row -> deleteRow("/products", row))),
                        action("Refresh", () -> showProducts())));
        refresh.run();
    }

    private void editProduct(JsonNode selected) {
        Map<String, String> initial = selected == null ? Map.of() : values(selected,
                "sku", "name", "description", "price", "stockQuantity");
        Optional<Map<String, String>> result = form(selected == null ? "Add product" : "Edit product",
                List.of("sku", "name", "description", "price", "stockQuantity"), initial);
        result.ifPresent(fields -> runUi(() -> {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("sku", required(fields, "sku"));
            body.put("name", required(fields, "name"));
            body.put("description", fields.getOrDefault("description", ""));
            body.put("price", positiveDecimal(fields, "price"));
            body.put("stockQuantity", nonNegativeInt(fields, "stockQuantity"));
            if (selected == null) rest.post("/products", body);
            else rest.put("/products/" + selected.path("id").asLong(), body);
            showProducts();
        }));
    }

    private void showCustomers() {
        loadTable("/customers", new String[]{"id", "fullName", "phone", "email", "city", "active"},
                "Customers", "Manage merchant customer records.",
                List.of(action("Add customer", () -> editCustomer(null)),
                        action("Edit selected", () -> selectedAction(this::editCustomer)),
                        action("Deactivate selected", () -> selectedAction(row -> deleteRow("/customers", row))),
                        action("Refresh", this::showCustomers)));
    }

    private void editCustomer(JsonNode selected) {
        Map<String, String> initial = selected == null ? Map.of() : values(selected,
                "fullName", "phone", "email", "address", "city");
        form(selected == null ? "Add customer" : "Edit customer",
                List.of("fullName", "phone", "email", "address", "city"), initial)
                .ifPresent(fields -> runUi(() -> {
                    Map<String, Object> body = new LinkedHashMap<>();
                    for (String key : List.of("fullName", "phone", "email", "address", "city")) {
                        body.put(key, fields.getOrDefault(key, "").trim());
                    }
                    if (selected == null) rest.post("/customers", body);
                    else rest.put("/customers/" + selected.path("id").asLong(), body);
                    showCustomers();
                }));
    }

    private void showOrders() {
        loadTable("/orders", new String[]{"id", "orderReference", "customer.fullName", "status", "totalAmount", "createdAt"},
                "Orders", "Create orders, move them through their lifecycle, and inspect history.",
                List.of(action("Create order", this::createOrder),
                        action("Edit pending", () -> selectedAction(this::editOrder)),
                        action("Delete pending", () -> selectedAction(row -> deleteRow("/orders", row))),
                        action("Confirm", () -> transitionSelected("confirm")),
                        action("Prepare", () -> transitionSelected("prepare")),
                        action("Cancel", () -> transitionSelected("cancel")),
                        action("Ship", () -> selectedAction(row -> runUi(() -> {
                            rest.post("/orders/" + row.path("id").asLong() + "/ship", Map.of());
                            showOrders();
                        }))),
                        action("History", () -> selectedAction(this::showHistory)),
                        action("Refresh", this::showOrders)));
    }

    private void createOrder() {
        Optional<Map<String, String>> result = form("Create order",
                List.of("customerId", "items (productId:quantity, ...)", "notes"), Map.of());
        result.ifPresent(this::submitOrder);
    }

    private void editOrder(JsonNode selected) {
        StringBuilder items = new StringBuilder();
        JsonNode lines = selected.path("items");
        for (JsonNode line : lines) {
            if (!items.isEmpty()) items.append(", ");
            items.append(line.path("product").path("id").asLong()).append(':')
                    .append(line.path("quantity").asInt());
        }
        Map<String, String> initial = Map.of(
                "customerId", text(selected, "customer", "id"),
                "items (productId:quantity, ...)", items.toString(),
                "notes", text(selected, "notes"));
        form("Edit pending order", List.of("customerId", "items (productId:quantity, ...)", "notes"), initial)
                .ifPresent(fields -> submitOrder(fields, selected.path("id").asLong()));
    }

    private void submitOrder(Map<String, String> fields) {
        submitOrder(fields, null);
    }

    private void submitOrder(Map<String, String> fields, Long orderId) {
        runUi(() -> {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("customerId", Long.parseLong(required(fields, "customerId")));
            body.put("notes", fields.getOrDefault("notes", ""));
            List<Map<String, Object>> items = new ArrayList<>();
            for (String item : required(fields, "items (productId:quantity, ...)").split(",")) {
                String[] pair = item.trim().split(":");
                if (pair.length != 2) throw new IllegalArgumentException("Items must use productId:quantity, for example 3:2");
                items.add(Map.of("productId", Long.parseLong(pair[0].trim()),
                        "quantity", Integer.parseInt(pair[1].trim())));
            }
            body.put("items", items);
            if (orderId == null) rest.post("/orders", body);
            else rest.put("/orders/" + orderId, body);
            showOrders();
        });
    }

    private void transitionSelected(String action) {
        selectedAction(row -> runUi(() -> {
            rest.post("/orders/" + row.path("id").asLong() + "/" + action, Map.of());
            showOrders();
        }));
    }

    private void showHistory(JsonNode order) {
        runUi(() -> {
            JsonNode history = rest.get("/orders/" + order.path("id").asLong() + "/history");
            showJsonDialog("Order history - " + text(order, "orderReference"), history);
        });
    }

    private void showShipments() {
        loadTable("/shipments", new String[]{"id", "orderReference", "trackingReference", "status", "recipientName", "recipientPhone", "city", "codAmount", "lastStatusUpdate"},
                "Deliveries", "Track partner shipments. Refresh asks the SOAP partner for its latest status.",
                List.of(action("Refresh partner status", () -> selectedAction(row -> runUi(() -> {
                    rest.post("/shipments/" + row.path("id").asLong() + "/refresh-status", Map.of());
                    showShipments();
                }))),
                        action("Refresh list", this::showShipments)));
    }

    private void showUsage() {
        VBox content = page("Usage", "Each confirmed order records an immutable usage event.");
        Label summary = new Label("Usage totals loading...");
        summary.setStyle("-fx-font-size:17px;-fx-font-weight:bold;-fx-text-fill:#17324d;");
        Button refresh = new Button("Refresh");
        TableView<JsonNode> table = createTable(new String[]{"id", "orderId", "eventType", "appliedRate", "createdAt"});
        refresh.setOnAction(event -> runUi(() -> {
            JsonNode data = rest.get("/usage");
            table.getItems().setAll(toList(data));
            JsonNode totals = rest.get("/usage/summary");
            summary.setText("Confirmed orders: " + totals.path("eventCount").asText("0")
                    + "     Accumulated charges: " + totals.path("totalCharges").asText("0.000") + " TND"
                    + "     Rate: " + totals.path("illustrativeRate").asText("0.500 TND"));
            connectionState.setText("API: connected");
        }));
        content.getChildren().addAll(summary, refresh, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setCenter(content);
        refresh.fire();
    }

    private void loadTable(String endpoint, String[] columns, String title, String subtitle, List<Button> actions) {
        VBox content = page(title, subtitle);
        ToolBar bar = new ToolBar();
        bar.getItems().addAll(actions);
        TableView<JsonNode> table = createTable(columns);
        content.getChildren().addAll(bar, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        root.setCenter(content);
        for (Button button : actions) {
            if (button.getText().equals("Refresh")) {
                button.setOnAction(event -> runUi(() -> {
                    table.getItems().setAll(toList(rest.get(endpoint)));
                    connectionState.setText("API: connected");
                }));
                break;
            }
        }
        runUi(() -> table.getItems().setAll(toList(rest.get(endpoint))));
    }

    private TableView<JsonNode> createTable(String[] fields) {
        TableView<JsonNode> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No records to display."));
        for (String field : fields) {
            TableColumn<JsonNode, String> column = new TableColumn<>(fieldLabel(field));
            column.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                    textPath(cell.getValue(), field)));
            table.getColumns().add(column);
        }
        return table;
    }

    private String fieldLabel(String field) {
        String last = field.substring(field.lastIndexOf('.') + 1);
        String spaced = last.replaceAll("([a-z])([A-Z])", "$1 $2").replace('_', ' ');
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }

    private String textPath(JsonNode node, String path) {
        JsonNode current = node;
        for (String part : path.split("\\.")) current = current.path(part);
        return current.isMissingNode() || current.isNull() ? "" : current.asText();
    }

    private void selectedAction(Consumer<JsonNode> action) {
        Node center = root.getCenter();
        TableView<?> table = findTable(center);
        if (table == null || table.getSelectionModel().getSelectedItem() == null) {
            showError("Select a row first.");
            return;
        }
        @SuppressWarnings("unchecked")
        TableView<JsonNode> jsonTable = (TableView<JsonNode>) table;
        action.accept(jsonTable.getSelectionModel().getSelectedItem());
    }

    private TableView<?> findTable(Node node) {
        if (node instanceof TableView<?> table) return table;
        if (node instanceof Pane pane) {
            for (Node child : pane.getChildren()) {
                TableView<?> table = findTable(child);
                if (table != null) return table;
            }
        }
        return null;
    }

    private Button action(String title, Runnable callback) {
        Button button = new Button(title);
        button.setOnAction(event -> callback.run());
        return button;
    }

    private void deleteRow(String endpoint, JsonNode row) {
        runUi(() -> {
            rest.delete(endpoint + "/" + row.path("id").asLong());
            if (endpoint.equals("/products")) showProducts();
            else if (endpoint.equals("/customers")) showCustomers();
            else showOrders();
        });
    }

    private Optional<Map<String, String>> form(String title, List<String> fields, Map<String, String> initial) {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.initOwner(stage);
        ButtonType save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        Map<String, TextField> inputs = new LinkedHashMap<>();
        for (int i = 0; i < fields.size(); i++) {
            String field = fields.get(i);
            TextField input = new TextField(initial.getOrDefault(field, ""));
            input.setPrefColumnCount(30);
            inputs.put(field, input);
            grid.add(new Label(fieldLabel(field) + (field.equals("description") || field.equals("email") || field.equals("notes") ? "" : " *")), 0, i);
            grid.add(input, 1, i);
        }
        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(button -> {
            if (button != save) return null;
            Map<String, String> result = new LinkedHashMap<>();
            inputs.forEach((key, input) -> result.put(key, input.getText().trim()));
            return result;
        });
        return dialog.showAndWait();
    }

    private Map<String, String> values(JsonNode node, String... keys) {
        Map<String, String> result = new LinkedHashMap<>();
        for (String key : keys) result.put(key, text(node, key));
        return result;
    }

    private String text(JsonNode node, String... path) {
        JsonNode value = node;
        for (String part : path) value = value.path(part);
        return value.isMissingNode() || value.isNull() ? "" : value.asText();
    }

    private BigDecimal decimal(JsonNode node, String key) {
        try {
            return new BigDecimal(node.path(key).asText("0"));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private String required(Map<String, String> fields, String key) {
        String value = fields.getOrDefault(key, "").trim();
        if (value.isEmpty()) throw new IllegalArgumentException(fieldLabel(key) + " is required.");
        return value;
    }

    private BigDecimal positiveDecimal(Map<String, String> fields, String key) {
        BigDecimal value = new BigDecimal(required(fields, key));
        if (value.signum() <= 0) throw new IllegalArgumentException(fieldLabel(key) + " must be greater than zero.");
        return value;
    }

    private int nonNegativeInt(Map<String, String> fields, String key) {
        int value = Integer.parseInt(required(fields, key));
        if (value < 0) throw new IllegalArgumentException(fieldLabel(key) + " cannot be negative.");
        return value;
    }

    private List<JsonNode> toList(JsonNode array) {
        List<JsonNode> values = new ArrayList<>();
        if (array.isArray()) array.forEach(values::add);
        return values;
    }

    private void showJsonDialog(String title, JsonNode data) {
        TextArea text = new TextArea(data.toPrettyString());
        text.setEditable(false);
        text.setWrapText(true);
        text.setPrefSize(650, 400);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.getDialogPane().setContent(text);
        alert.showAndWait();
    }

    private void runUi(Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            connectionState.setText("API: request failed");
            showError(e.getMessage() == null ? e.toString() : e.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setTitle("OrderPilot");
        alert.setHeaderText("Unable to complete request");
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
