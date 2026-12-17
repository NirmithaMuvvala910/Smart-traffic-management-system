package com.traffic;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

public class SignalCard extends VBox {
    private final Models.Junction j;
    private final Circle red = new Circle(18), yel = new Circle(18), grn = new Circle(18);
    private final Label timer = new Label();
    private int state = 0;          // 0 = green, 1 = yellow, 2 = red
    private int left;
    private boolean emergency = false;

    public SignalCard(Models.Junction j) {
        this.j = j;
        left = j.getGreenSec();

        Label name = new Label(j.getName());
        name.setStyle("-fx-font-size:16px;-fx-font-weight:bold;");
        timer.setStyle("-fx-font-size:20px;-fx-font-weight:bold;");

        VBox lights = new VBox(6, red, yel, grn);
        lights.setAlignment(Pos.CENTER); lights.setPadding(new Insets(10)); lights.setMaxWidth(64);
        lights.setStyle("-fx-background-color:#222;-fx-background-radius:12;");

        Spinner<Integer> g = new Spinner<>(3, 120, j.getGreenSec());
        Spinner<Integer> y = new Spinner<>(1, 10, j.getYellowSec());
        Spinner<Integer> r = new Spinner<>(3, 120, j.getRedSec());
        for (Spinner<Integer> s : java.util.List.of(g, y, r)) { s.setPrefWidth(80); s.setEditable(true); }
        GridPane gp = new GridPane(); gp.setHgap(6); gp.setVgap(4);
        gp.addRow(0, new Label("Green s"), g);
        gp.addRow(1, new Label("Yellow s"), y);
        gp.addRow(2, new Label("Red s"), r);

        Button save = new Button("Save timings");
        ToggleButton emg = new ToggleButton("🚑 Emergency override");

        // ---- EVENT HANDLING ----
        save.setOnAction(e -> {
            j.setGreenSec(g.getValue()); j.setYellowSec(y.getValue()); j.setRedSec(r.getValue());
            if (Dao.updateJunction(j)) Ui.info("Timings saved for " + j.getName());
        });
        emg.setOnAction(e -> {
            emergency = emg.isSelected();
            if (!emergency) { state = 0; left = j.getGreenSec(); }
        });

        // Animation timer: ticks every second
        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(1), e -> tick()));
        tl.setCycleCount(Animation.INDEFINITE);
        tl.play();

        setSpacing(8); setPadding(new Insets(14)); setAlignment(Pos.CENTER);
        setPrefWidth(220);
        setStyle("-fx-background-color:white;-fx-border-color:#ccc;-fx-background-radius:10;-fx-border-radius:10;");
        getChildren().addAll(name, lights, timer, gp, save, emg);
        show();
    }

    private int duration(int s) { return s == 0 ? j.getGreenSec() : s == 1 ? j.getYellowSec() : j.getRedSec(); }

    private void tick() {
        if (emergency) { state = 0; timer.setText("EMERGENCY"); show(); return; }
        left--;
        if (left <= 0) { state = (state + 1) % 3; left = duration(state); }
        timer.setText(left + " s");
        show();
    }

    private void show() {
        red.setFill(state == 2 ? Color.RED : Color.web("#5a1a1a"));
        yel.setFill(state == 1 ? Color.GOLD : Color.web("#5a4a1a"));
        grn.setFill(state == 0 ? Color.LIMEGREEN : Color.web("#1a4a1a"));
    }
}
