package com.traffic;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;

public class VehiclePane extends BorderPane {
    private final TableView<Models.Vehicle> table = new TableView<>();
    private final TextField plate = new TextField(), owner = new TextField(), phone = new TextField(), search = new TextField();
    private final ComboBox<String> type = new ComboBox<>();

    public VehiclePane(boolean admin) {
        setPadding(new Insets(12));
        plate.setPromptText("Plate No (AP16AB1234)");
        owner.setPromptText("Owner name");
        phone.setPromptText("Phone");
        type.getItems().addAll("Car", "Bike", "Auto", "Bus", "Truck");
        type.setValue("Car");
        search.setPromptText("🔍 Search by plate or owner...");

        Button add = new Button("Add"), upd = new Button("Update"), del = new Button("Delete"), clr = new Button("Clear");
        del.setDisable(!admin);   // only ADMIN can delete
        HBox form = new HBox(8, plate, owner, type, phone, add, upd, del, clr);
        VBox top = new VBox(8, form, search);
        top.setPadding(new Insets(0, 0, 10, 0));
        setTop(top);

        Ui.col(table, "ID", "id", 60);
        Ui.col(table, "Plate No", "plateNo", 150);
        Ui.col(table, "Owner", "ownerName", 220);
        Ui.col(table, "Type", "vehicleType", 100);
        Ui.col(table, "Phone", "phone", 150);
        setCenter(table);

        // ---- EVENT HANDLING ----
        add.setOnAction(e -> {
            if (plate.getText().isBlank() || owner.getText().isBlank()) { Ui.warn("Plate and owner are required"); return; }
            if (Dao.addVehicle(plate.getText().trim().toUpperCase(), owner.getText().trim(), type.getValue(), phone.getText().trim())) {
                refresh(); clear();
            }
        });
        upd.setOnAction(e -> {
            Models.Vehicle v = table.getSelectionModel().getSelectedItem();
            if (v == null) { Ui.warn("Select a row first"); return; }
            if (Dao.updateVehicle(v.getId(), plate.getText().trim().toUpperCase(), owner.getText().trim(), type.getValue(), phone.getText().trim())) refresh();
        });
        del.setOnAction(e -> {
            Models.Vehicle v = table.getSelectionModel().getSelectedItem();
            if (v == null) { Ui.warn("Select a row first"); return; }
            if (Ui.confirm("Delete " + v.getPlateNo() + " and all its violations?") && Dao.deleteVehicle(v.getId())) { refresh(); clear(); }
        });
        clr.setOnAction(e -> clear());
        search.textProperty().addListener((o, a, b) -> refresh());   // live search
        table.getSelectionModel().selectedItemProperty().addListener((o, a, v) -> {
            if (v != null) { plate.setText(v.getPlateNo()); owner.setText(v.getOwnerName()); type.setValue(v.getVehicleType()); phone.setText(v.getPhone()); }
        });
        refresh();
    }

    private void clear() { plate.clear(); owner.clear(); phone.clear(); type.setValue("Car"); table.getSelectionModel().clearSelection(); }
    private void refresh() { table.setItems(FXCollections.observableArrayList(Dao.vehicles(search.getText().trim()))); }
}
