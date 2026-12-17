package com.traffic;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

public class Ui {
    public static <S> void col(TableView<S> t, String title, String prop, double w) {
        TableColumn<S, Object> c = new TableColumn<>(title);
        c.setCellValueFactory(new PropertyValueFactory<>(prop));
        c.setPrefWidth(w);
        t.getColumns().add(c);
    }
    public static void info(String m) { new Alert(Alert.AlertType.INFORMATION, m).show(); }
    public static void warn(String m) { new Alert(Alert.AlertType.WARNING, m).show(); }
    public static boolean confirm(String m) {
        return new Alert(Alert.AlertType.CONFIRMATION, m).showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
    public static VBox card(String title, Label value, String color) {
        Label t = new Label(title);
        t.setStyle("-fx-text-fill:white;-fx-font-size:13px;");
        value.setStyle("-fx-text-fill:white;-fx-font-size:28px;-fx-font-weight:bold;");
        VBox b = new VBox(4, t, value);
        b.setPadding(new Insets(14));
        b.setPrefWidth(210);
        b.setStyle("-fx-background-color:" + color + ";-fx-background-radius:10;");
        return b;
    }
}
