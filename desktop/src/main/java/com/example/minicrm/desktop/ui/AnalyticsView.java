package com.example.minicrm.desktop.ui;

import com.example.minicrm.desktop.ApiClient;
import com.example.minicrm.desktop.dto.LeadStatus;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.io.IOException;
import java.util.List;

public class AnalyticsView {

    private final ApiClient apiClient;
    private final BorderPane root;
    private final PieChart pieChart;

    public AnalyticsView(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.root = new BorderPane();
        this.pieChart = new PieChart();
        buildUI();
        loadData();
    }

    public BorderPane getRoot() {
        return root;
    }

    private void buildUI() {
        pieChart.setTitle("Leads by Status");

        Button refreshBtn = new Button("Refresh Analytics");
        refreshBtn.setOnAction(e -> loadData());

        HBox topBar = new HBox(10, refreshBtn);
        topBar.setPadding(new Insets(10));

        root.setTop(topBar);
        root.setCenter(pieChart);
        BorderPane.setMargin(pieChart, new Insets(10));
    }

    private void loadData() {
        try {
            List<ApiClient.LeadsByStatusItem> list = apiClient.getLeadsByStatus();

            pieChart.getData().clear();
            for (ApiClient.LeadsByStatusItem s : list) {
                LeadStatus status = s.status;   // ← NOW RESOLVES
                long count = s.count;

                String label = (status != null) ? status.name() : "UNKNOWN";

                pieChart.getData().add(new PieChart.Data(label, count));
            }
        } catch (IOException | InterruptedException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load analytics: " + e.getMessage());
            alert.showAndWait();
        } catch (RuntimeException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "API error: " + ex.getMessage());
            alert.showAndWait();
        }
    }
}