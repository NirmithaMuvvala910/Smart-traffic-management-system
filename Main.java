package com.traffic;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        showLogin(stage);
    }

    private void showLogin(Stage stage) {
        Label title = new Label("🚦 Smart Traffic Management System");
        title.setStyle("-fx-font-size:22px;-fx-font-weight:bold;");
        TextField user = new TextField(); user.setPromptText("Username");
        PasswordField pass = new PasswordField(); pass.setPromptText("Password");
        Button login = new Button("Login");
        login.setDefaultButton(true);
        Label msg = new Label(); msg.setStyle("-fx-text-fill:red;");

        // EVENT HANDLING: button click + Enter key
        Runnable doLogin = () -> {
            String role = Dao.login(user.getText().trim(), pass.getText());
            if (role == null) msg.setText("Invalid username or password");
            else showApp(stage, role, user.getText().trim());
        };
        login.setOnAction(e -> doLogin.run());
        pass.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) doLogin.run(); });

        VBox box = new VBox(12, title, user, pass, login, msg);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));
        box.setMaxWidth(320);
        StackPane root = new StackPane(box);
        stage.setScene(new Scene(root, 500, 380));
        stage.setTitle("Traffic Management - Login");
        stage.show();
    }

    private void showApp(Stage stage, String role, String username) {
        boolean admin = role.equals("ADMIN");

        DashboardPane dash = new DashboardPane();
        TabPane tp = new TabPane();
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tp.getTabs().addAll(
            new Tab("📊 Dashboard", dash),
            new Tab("🚗 Vehicles", new VehiclePane(admin)),
            new Tab("📄 Violations", new ViolationPane()),
            new Tab("🚦 Signals", new SignalPane()),
            new Tab("📈 Traffic Density", new TrafficPane()));

        // EVENT HANDLING: refresh dashboard whenever its tab is selected
        tp.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> {
            if (b.getText().contains("Dashboard")) dash.refresh();
        });

        Label who = new Label("Logged in as: " + username + " (" + role + ")");
        Button logout = new Button("Logout");
        logout.setOnAction(e -> showLogin(stage));
        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(10, who, spacer, logout);
        top.setPadding(new Insets(8));
        top.setStyle("-fx-background-color:#e8eef7;");

        BorderPane root = new BorderPane(tp);
        root.setTop(top);
        stage.setScene(new Scene(root, 1050, 650));
        stage.setTitle("Smart Traffic Management System");
    }

    public static void main(String[] args) { launch(args); }
}
