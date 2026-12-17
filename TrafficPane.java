package com.traffic;

import java.util.List;
import java.util.Random;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class TrafficPane extends VBox {
    private final ComboBox<Models.Junction> junction = new ComboBox<>();
    private final TextField count = new TextField();
    private final Label level = new Label("Congestion: -");
    private final LineChart<String, Number> chart = new LineChart<>(new CategoryAxis(), new NumberAxis());
    private final Random rnd = new Random();

    public TrafficPane() {
        setPadding(new Insets(14)); setSpacing(10);
        junction.getItems().addAll(Dao.junctions());
        if (!junction.getItems().isEmpty()) junction.setValue(junction.getItems().get(0));
        count.setPromptText("Vehicles counted"); count.setPrefWidth(140);
        Button log = new Button("Log reading");
        ToggleButton live = new ToggleButton("▶ Live simulation");
        level.setStyle("-fx-font-size:16px;-fx-font-weight:bold;");
        chart.setTitle("Last 15 readings"); chart.setAnimated(false); chart.setLegendVisible(false);
        VBox.setVgrow(chart, Priority.ALWAYS);

        HBox bar = new HBox(8, new Label("Junction:"), junction, count, log, live, level);
        getChildren().addAll(bar, chart);

        // Auto simulation: new random reading every 3 seconds, stored in MySQL
        Timeline sim = new Timeline(new KeyFrame(Duration.seconds(3), e -> {
            int n = 5 + rnd.nextInt(90);
            Dao.addLog(junction.getValue().getId(), n);
            refresh(n);
        }));
        sim.setCycleCount(Animation.INDEFINITE);

        // ---- EVENT HANDLING ----
        log.setOnAction(e -> {
            int n;
            try { n = Integer.parseInt(count.getText().trim()); } catch (NumberFormatException ex) { Ui.warn("Enter a number"); return; }
            if (Dao.addLog(junction.getValue().getId(), n)) { refresh(n); count.clear(); }
        });
        live.setOnAction(e -> { if (live.isSelected()) sim.play(); else sim.stop(); });
        junction.setOnAction(e -> refresh(-1));
        refresh(-1);
    }

    private void refresh(int latest) {
        if (junction.getValue() == null) return;
        List<Integer> data = Dao.log(junction.getValue().getId());
        XYChart.Series<String, Number> s = new XYChart.Series<>();
        for (int i = 0; i < data.size(); i++) s.getData().add(new XYChart.Data<>(String.valueOf(i + 1), data.get(i)));
        chart.setData(FXCollections.observableArrayList(s));
        int n = latest >= 0 ? latest : (data.isEmpty() ? 0 : data.get(data.size() - 1));
        if (n < 30)      { level.setText("Congestion: LOW ("      + n + ")"); level.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:green;"); }
        else if (n < 60) { level.setText("Congestion: MODERATE (" + n + ")"); level.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:#d97706;"); }
        else             { level.setText("Congestion: HIGH ("     + n + ")"); level.setStyle("-fx-font-size:16px;-fx-font-weight:bold;-fx-text-fill:red;"); }
    }
}
