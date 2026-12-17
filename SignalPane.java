package com.traffic;

import javafx.geometry.Insets;
import javafx.scene.layout.FlowPane;

/** Shows one animated traffic-signal card per junction (timings come from MySQL). */
public class SignalPane extends FlowPane {
    public SignalPane() {
        setPadding(new Insets(16)); setHgap(16); setVgap(16);
        for (Models.Junction j : Dao.junctions()) getChildren().add(new SignalCard(j));
    }
}
