package com.traffic;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class ViolationPane extends BorderPane {
    private static final Map<String, Double> FINES = new LinkedHashMap<>();
    static {
        FINES.put("Over-speeding", 1000.0); FINES.put("Red-light jumping", 1500.0);
        FINES.put("No helmet", 500.0);      FINES.put("No seat belt", 500.0);
        FINES.put("Wrong parking", 400.0);  FINES.put("Drunk driving", 5000.0);
        FINES.put("No licence", 2000.0);
    }

    private final TableView<Models.Violation> table = new TableView<>();
    private final TextField plate = new TextField(), location = new TextField(), fine = new TextField();
    private final ComboBox<String> type = new ComboBox<>(), filter = new ComboBox<>();
    private final Label total = new Label();

    public ViolationPane() {
        setPadding(new Insets(12));
        plate.setPromptText("Vehicle plate (must be registered)");
        location.setPromptText("Location");
        fine.setPromptText("Fine ₹"); fine.setPrefWidth(90);
        type.getItems().addAll(FINES.keySet());
        type.setValue("Over-speeding"); fine.setText("1000");
        filter.getItems().addAll("ALL", "PENDING", "PAID"); filter.setValue("ALL");

        Button issue = new Button("Issue Challan"), paid = new Button("Mark as Paid");
        HBox form = new HBox(8, plate, type, location, fine, issue);
        HBox bar = new HBox(8, new Label("Filter:"), filter, paid, total);
        VBox top = new VBox(8, form, bar);
        top.setPadding(new Insets(0, 0, 10, 0));
        setTop(top);

        Ui.col(table, "ID", "id", 50);
        Ui.col(table, "Plate", "plateNo", 130);
        Ui.col(table, "Violation", "violationType", 160);
        Ui.col(table, "Location", "location", 200);
        Ui.col(table, "Fine ₹", "fineAmount", 90);
        Ui.col(table, "Status", "status", 90);
        Ui.col(table, "Date", "violationDate", 170);
        setCenter(table);

        // ---- EVENT HANDLING ----
        type.setOnAction(e -> fine.setText(String.valueOf(FINES.get(type.getValue()).intValue())));  // auto fine
        issue.setOnAction(e -> {
            double f;
            try { f = Double.parseDouble(fine.getText().trim()); } catch (NumberFormatException ex) { Ui.warn("Enter a valid fine"); return; }
            if (plate.getText().isBlank()) { Ui.warn("Enter plate number"); return; }
            int rows = Dao.addViolation(plate.getText().trim().toUpperCase(), type.getValue(), location.getText().trim(), f);
            if (rows == 0) Ui.warn("Vehicle not registered. Add it in the Vehicles tab first.");
            else { Ui.info("Challan issued"); plate.clear(); location.clear(); refresh(); }
        });
        paid.setOnAction(e -> {
            Models.Violation v = table.getSelectionModel().getSelectedItem();
            if (v == null) { Ui.warn("Select a violation"); return; }
            if (v.getStatus().equals("PAID")) { Ui.info("Already paid"); return; }
            if (Dao.markPaid(v.getId())) refresh();
        });
        filter.setOnAction(e -> refresh());
        refresh();
    }

    private void refresh() {
        var list = Dao.violations(filter.getValue());
        table.setItems(FXCollections.observableArrayList(list));
        double sum = list.stream().mapToDouble(Models.Violation::getFineAmount).sum();
        total.setText("   Total shown: ₹" + String.format("%.0f", sum));
    }
}
