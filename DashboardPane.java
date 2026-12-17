package com.traffic;

import java.util.Map;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

public class DashboardPane extends VBox {
    private final Label vehicles = new Label(), violations = new Label(), pending = new Label(), junctions = new Label();
    private final PieChart pie = new PieChart();
    private final BarChart<String, Number> bar = new BarChart<>(new CategoryAxis(), new NumberAxis());

    public DashboardPane() {
        setPadding(new Insets(14)); setSpacing(14);
        HBox cards = new HBox(14,
            Ui.card("Registered Vehicles", vehicles, "#2563eb"),
            Ui.card("Total Violations", violations, "#dc2626"),
            Ui.card("Pending Fines (₹)", pending, "#d97706"),
            Ui.card("Junctions", junctions, "#059669"));
        pie.setTitle("Violations by Type");
        bar.setTitle("Total Vehicles Logged per Junction");
        bar.setLegendVisible(false);
        HBox charts = new HBox(14, pie, bar);
        HBox.setHgrow(pie, Priority.ALWAYS); HBox.setHgrow(bar, Priority.ALWAYS);
        VBox.setVgrow(charts, Priority.ALWAYS);
        getChildren().addAll(cards, charts);
        refresh();
    }

    public void refresh() {
        vehicles.setText(String.valueOf((int) Dao.totalVehicles()));
        violations.setText(String.valueOf((int) Dao.totalViolations()));
        pending.setText(String.format("%.0f", Dao.pendingFines()));
        junctions.setText(String.valueOf((int) Dao.totalJunctions()));

        pie.getData().clear();
        for (Map.Entry<String, Double> e : Dao.violationsByType().entrySet())
            pie.getData().add(new PieChart.Data(e.getKey(), e.getValue()));

        XYChart.Series<String, Number> s = new XYChart.Series<>();
        for (Map.Entry<String, Double> e : Dao.trafficByJunction().entrySet())
            s.getData().add(new XYChart.Data<>(e.getKey(), e.getValue()));
        bar.setData(FXCollections.observableArrayList(s));
    }
}
