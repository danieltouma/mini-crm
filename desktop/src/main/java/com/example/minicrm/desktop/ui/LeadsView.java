package com.example.minicrm.desktop.ui;

import com.example.minicrm.desktop.ApiClient;
import com.example.minicrm.desktop.dto.LeadDto;
import com.example.minicrm.desktop.dto.LeadStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.io.IOException;

public class LeadsView {

    private final ApiClient apiClient;
    private final BorderPane root;
    private final TableView<LeadDto> table;
    private final ObservableList<LeadDto> leadItems;

    public LeadsView(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.root = new BorderPane();
        this.table = new TableView<>();
        this.leadItems = FXCollections.observableArrayList();
        buildUI();
        loadLeads();
    }

    public BorderPane getRoot() {
        return root;
    }

    private void buildUI() {
        // Table columns
        TableColumn<LeadDto, Long> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().id));

        TableColumn<LeadDto, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().firstName + " " + c.getValue().lastName));

        TableColumn<LeadDto, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().email));

        TableColumn<LeadDto, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().status != null ? c.getValue().status.name() : ""));

        TableColumn<LeadDto, String> companyCol = new TableColumn<>("Company");
        companyCol.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().company));

        table.getColumns().addAll(idCol, nameCol, emailCol, statusCol, companyCol);
        table.setItems(leadItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Top bar: filters + buttons
        Button refreshBtn = new Button("Refresh");
        refreshBtn.setOnAction(e -> loadLeads());

        Button openOnlyBtn = new Button("Show Open Leads");
        openOnlyBtn.setOnAction(e -> loadOpenLeads());

        Button allBtn = new Button("Show All Leads");
        allBtn.setOnAction(e -> loadLeads());

        HBox topBar = new HBox(10, refreshBtn, openOnlyBtn, allBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10));

        // Right side: create lead form + actions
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
        Label title = new Label("Create Lead");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField firstNameField = new TextField();
        firstNameField.setPromptText("First name");

        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Last name");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField companyField = new TextField();
        companyField.setPromptText("Company");

        TextField sourceField = new TextField();
        sourceField.setPromptText("Source (WEB, PHONE, etc)");

        Button createBtn = new Button("Create");
        createBtn.setMaxWidth(Double.MAX_VALUE);
        createBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        createBtn.setOnAction(e -> {
            try {
                if (firstNameField.getText().isBlank()
                        || lastNameField.getText().isBlank()
                        || emailField.getText().isBlank()) {
                    showError("First name, last name and email are required.");
                    return;
                }

                apiClient.createLead(
                        firstNameField.getText(),
                        lastNameField.getText(),
                        emailField.getText(),
                        phoneField.getText(),
                        companyField.getText(),
                        sourceField.getText()
                );
                clearFields(firstNameField, lastNameField, emailField, phoneField, companyField, sourceField);
                loadLeads();
            } catch (Exception ex) {
                showError("Error creating lead: " + ex.getMessage());
            }
        });

        // Status change + convert buttons
        Label actionsTitle = new Label("Selected Lead Actions");
        actionsTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        ComboBox<LeadStatus> statusCombo = new ComboBox<>();
        statusCombo.getItems().addAll(LeadStatus.values());
        statusCombo.setPromptText("Set status");

        Button updateStatusBtn = new Button("Update Status");
        updateStatusBtn.setMaxWidth(Double.MAX_VALUE);

        updateStatusBtn.setOnAction(e -> {
            LeadDto selected = table.getSelectionModel().getSelectedItem();
            LeadStatus status = statusCombo.getValue();
            if (selected == null) {
                showError("Select a lead first.");
                return;
            }
            if (status == null) {
                showError("Select a status.");
                return;
            }
            try {
                apiClient.updateLeadStatus(selected.id, status);
                loadLeads();
            } catch (Exception ex) {
                showError("Error updating status: " + ex.getMessage());
            }
        });

        Button convertBtn = new Button("Convert to Customer");
        convertBtn.setMaxWidth(Double.MAX_VALUE);
        convertBtn.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white;");

        convertBtn.setOnAction(e -> {
            LeadDto selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a lead first.");
                return;
            }
            try {
                Long customerId = apiClient.convertLeadToCustomer(selected.id);
                showInfo("Lead converted to customer with ID: " + customerId);
                loadLeads();
            } catch (Exception ex) {
                showError("Error converting lead: " + ex.getMessage());
            }
        });

        VBox box = new VBox(
                title,
                firstNameField,
                lastNameField,
                emailField,
                phoneField,
                companyField,
                sourceField,
                createBtn,
                new Separator(),
                actionsTitle,
                statusCombo,
                updateStatusBtn,
                convertBtn
        );
        return box;
    }

    private void loadLeads() {
        try {
            leadItems.setAll(apiClient.getLeads());
        } catch (IOException | InterruptedException e) {
            showError("Failed to load leads: " + e.getMessage());
        }
    }

    private void loadOpenLeads() {
        try {
            leadItems.setAll(apiClient.getOpenLeads());
        } catch (IOException | InterruptedException e) {
            showError("Failed to load open leads: " + e.getMessage());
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

    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}