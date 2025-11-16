package com.example.minicrm.desktop.ui;

import com.example.minicrm.desktop.ApiClient;
import com.example.minicrm.desktop.dto.ActivityDto;
import com.example.minicrm.desktop.dto.ActivityType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;

public class ActivitiesView {

    private final ApiClient apiClient;
    private final BorderPane root;
    private final TableView<ActivityDto> table;
    private final ObservableList<ActivityDto> items;

    public ActivitiesView(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.root = new BorderPane();
        this.table = new TableView<>();
        this.items = FXCollections.observableArrayList();
        buildUI();
        loadActivities();
    }

    public BorderPane getRoot() {
        return root;
    }

    private void buildUI() {
        TableColumn<ActivityDto, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().id));

        TableColumn<ActivityDto, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().type != null ? c.getValue().type.name() : ""));

        TableColumn<ActivityDto, String> noteCol = new TableColumn<>("Note");
        noteCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().note));

        TableColumn<ActivityDto, Long> leadCol = new TableColumn<>("Lead ID");
        leadCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().leadId));

        TableColumn<ActivityDto, Long> customerCol = new TableColumn<>("Customer ID");
        customerCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().customerId));

        table.getColumns().addAll(idCol, typeCol, noteCol, leadCol, customerCol);
        table.setItems(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadActivities());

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
        Label title = new Label("Create Activity");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<ActivityType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(ActivityType.values());
        typeCombo.setPromptText("Type");

        TextField noteField = new TextField();
        noteField.setPromptText("Note");

        TextField leadIdField = new TextField();
        leadIdField.setPromptText("Lead ID (optional)");

        TextField customerIdField = new TextField();
        customerIdField.setPromptText("Customer ID (optional)");

        Button createBtn = new Button("Create");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        createBtn.setOnAction(e -> {
            ActivityType type = typeCombo.getValue();
            if (type == null) {
                showError("Select a type.");
                return;
            }
            String note = noteField.getText();

            try {
                if (!leadIdField.getText().isBlank()) {
                    Long leadId = Long.parseLong(leadIdField.getText());
                    apiClient.createActivityForLead(type, note, leadId);
                } else if (!customerIdField.getText().isBlank()) {
                    Long customerId = Long.parseLong(customerIdField.getText());
                    apiClient.createActivityForCustomer(type, note, customerId);
                } else {
                    showError("Provide either a lead ID or customer ID.");
                    return;
                }
                loadActivities();
            } catch (Exception ex) {
                showError("Error creating activity: " + ex.getMessage());
            }
        });

        return new VBox(title, typeCombo, noteField, leadIdField, customerIdField, createBtn);
    }

    private void loadActivities() {
        try {
            items.setAll(apiClient.getActivities());
        } catch (IOException | InterruptedException e) {
            showError("Failed to load activities: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }
}