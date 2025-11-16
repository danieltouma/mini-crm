package com.example.minicrm.desktop.ui;

import com.example.minicrm.desktop.ApiClient;
import com.example.minicrm.desktop.dto.CustomerDto;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;

public class CustomersView {

    private final ApiClient apiClient;
    private final BorderPane root;
    private final TableView<CustomerDto> table;
    private final ObservableList<CustomerDto> items;

    public CustomersView(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.root = new BorderPane();
        this.table = new TableView<>();
        this.items = FXCollections.observableArrayList();
        buildUI();
        loadCustomers();
    }

    public BorderPane getRoot() {
        return root;
    }

    private void buildUI() {
        TableColumn<CustomerDto, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().id));

        TableColumn<CustomerDto, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().name));

        TableColumn<CustomerDto, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().email));

        TableColumn<CustomerDto, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().company));

        table.getColumns().addAll(idCol, nameCol, emailCol, companyCol);
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadCustomers());

        HBox topBar = new HBox(10, refreshBtn);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox form = buildCreateForm();
        form.setPadding(new Insets(10));
        form.setSpacing(8);
        form.setPrefWidth(300);
        form.setStyle("-fx-background-color: #f7f7f7; -fx-border-color: #dddddd;");

        root.setTop(topBar);
        root.setCenter(table);
        root.setRight(form);
    }

    private VBox buildCreateForm() {
        Label title = new Label("Create Customer");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField nameField = new TextField();
        nameField.setPromptText("Name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField companyField = new TextField();
        companyField.setPromptText("Company");

        Button createBtn = new Button("Create");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        createBtn.setOnAction(e -> {
            if (nameField.getText().isBlank() || emailField.getText().isBlank()) {
                showError("Name and email are required.");
                return;
            }
            try {
                apiClient.createCustomer(
                        nameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        companyField.getText()
                );
                clearFields(nameField, emailField, phoneField, companyField);
                loadCustomers();
            } catch (Exception ex) {
                showError("Error creating customer: " + ex.getMessage());
            }
        });

        return new VBox(title, nameField, emailField, phoneField, companyField, createBtn);
    }

    private void loadCustomers() {
        try {
            items.setAll(apiClient.getCustomers());
        } catch (IOException | InterruptedException e) {
            showError("Failed to load customers: " + e.getMessage());
        }
    }

    private void clearFields(TextField... fields) {
        for (TextField f : fields) {
            f.clear();
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }
}