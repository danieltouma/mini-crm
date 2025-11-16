package com.example.minicrm.desktop;

import com.example.minicrm.desktop.ui.ActivitiesView;
import com.example.minicrm.desktop.ui.AnalyticsView;
import com.example.minicrm.desktop.ui.CustomersView;
import com.example.minicrm.desktop.ui.LeadsView;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class MainApp extends Application {

    private Stage primaryStage;
    private ApiClient apiClient;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        showLoginScreen();
    }

    private void showLoginScreen() {
        Label title = new Label("Mini CRM");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        TextField baseUrlField = new TextField("http://localhost:8080");
        baseUrlField.setPromptText("Base URL");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full name (for registration)");

        Label messageLabel = new Label();
        messageLabel.setWrapText(true);

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        Button registerButton = new Button("Register new account");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setStyle("-fx-background-color: #10b981; -fx-text-fill: white;");

        loginButton.setOnAction(e -> {
            String baseUrl = baseUrlField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (baseUrl.isEmpty() || username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Please fill in base URL, username and password to login.");
                messageLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            try {
                ApiClient client = new ApiClient(baseUrl, username, password);
                // test credentials with a simple call; if unauthorized, this will throw
                client.getLeads();

                this.apiClient = client;
                showMainUi();
            } catch (Exception ex) {
                messageLabel.setText("Login failed: " + ex.getMessage());
                messageLabel.setStyle("-fx-text-fill: red;");
            }
        });

        registerButton.setOnAction(e -> {
            String baseUrl = baseUrlField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String fullName = fullNameField.getText().trim();

            if (baseUrl.isEmpty() || username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("To register, fill in base URL, username, password (full name optional).");
                messageLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            try {
                registerUser(baseUrl, username, password, fullName);
                messageLabel.setText("Registration successful! You can now click Login.");
                messageLabel.setStyle("-fx-text-fill: #16a34a;");
            } catch (Exception ex) {
                messageLabel.setText("Registration failed: " + ex.getMessage());
                messageLabel.setStyle("-fx-text-fill: red;");
            }
        });

        VBox form = new VBox(10,
                title,
                baseUrlField,
                usernameField,
                passwordField,
                fullNameField,
                loginButton,
                registerButton,
                messageLabel
        );
        form.setPadding(new Insets(20));
        form.setAlignment(Pos.CENTER);
        form.setMaxWidth(400.0);
        form.setStyle("""
                -fx-background-color: white;
                -fx-border-color: #e5e7eb;
                -fx-border-radius: 10;
                -fx-background-radius: 10;
                -fx-effect: dropshadow(gaussian, rgba(15,23,42,0.12), 15, 0.2, 0, 4);
                """);

        StackPane root = new StackPane(form);
        root.setStyle("-fx-background-color: #f3f4f6;");
        StackPane.setMargin(form, new Insets(10));

        Scene scene = new Scene(root, 520, 380);
        primaryStage.setTitle("Mini CRM Desktop - Login / Register");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Calls POST /api/auth/register on the backend WITHOUT authentication.
     */
    private void registerUser(String baseUrl, String username, String password, String fullName) throws Exception {
        HttpResponse<String> response;
        try (HttpClient client = HttpClient.newHttpClient()) {
            ObjectMapper mapper = new ObjectMapper();

            Map<String, String> payload = new HashMap<>();
            payload.put("username", username);
            payload.put("password", password);
            payload.put("fullName", fullName.isEmpty() ? username : fullName);

            String json = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/api/auth/register"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                    .build();

            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        }
        int status = response.statusCode();

        if (status < 200 || status >= 300) {
            throw new RuntimeException("Status " + status + " - " + response.body());
        }
    }

    private void showMainUi() {
        TabPane tabPane = new TabPane();

        Tab leadsTab = new Tab("Leads");
        leadsTab.setClosable(false);
        leadsTab.setContent(new LeadsView(apiClient).getRoot());

        Tab customersTab = new Tab("Customers");
        customersTab.setClosable(false);
        customersTab.setContent(new CustomersView(apiClient).getRoot());

        Tab activitiesTab = new Tab("Activities");
        activitiesTab.setClosable(false);
        activitiesTab.setContent(new ActivitiesView(apiClient).getRoot());

        Tab analyticsTab = new Tab("Analytics");
        analyticsTab.setClosable(false);
        analyticsTab.setContent(new AnalyticsView(apiClient).getRoot());

        tabPane.getTabs().addAll(leadsTab, customersTab, activitiesTab, analyticsTab);

        // Logout button
        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> performLogout());

        HBox topBar = new HBox();
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.getChildren().add(logoutButton);

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        Scene scene = new Scene(root, 1100, 700);
        primaryStage.setTitle("Mini CRM Desktop");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void performLogout() {
        this.apiClient = null; // Forget credentials
        showLoginScreen();     // Return to login page
    }

    public static void main(String[] args) {
        launch(args);
    }
}