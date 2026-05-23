package hellofx;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;

public class UIManager {

    private HBox root;
    private Pane simulationPane;
    private SimulationEngine engine;
    private boolean isRunning = false;
    private Button startStopBtn;
    private ComboBox<String> modeCombo;
    private ToggleButton dayNightToggle;
    private Slider speedSlider;
    private Slider densitySlider;
    private Slider signalSlider;
    private Label modeLabel;
    private Label modeDescLabel;
    private Label signalValueLabel;
    private Label densityValueLabel;
    private Label speedValueLabel;
    private Label statsLabel1;
    private Label statsLabel2;
    private Label statsLabel3;
    private Label statsLabel4;
    private Label statsLabel5;
    private Label statsLabel6;
    private Label throughputLabel;
    private Label efficiencyLabel;
    private Label queueLabel;
    private Label simTimeLabel;

    public UIManager() {
        buildUI();
        setupSimulation();
    }

    public HBox getRoot() {
        return root;
    }

    private void buildUI() {
        root = new HBox();
        root.setStyle("-fx-background-color: #080c18;");

        simulationPane = new Pane();
        simulationPane.setPrefWidth(960);
        simulationPane.setPrefHeight(730);
        simulationPane.setMinHeight(730);
        simulationPane.setMaxHeight(730);
        simulationPane.setStyle("-fx-background-color: #4c8c32;");
        HBox.setHgrow(simulationPane, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPrefWidth(300);
        scrollPane.setMinWidth(300);
        scrollPane.setMaxWidth(300);
        scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117; -fx-border-color: transparent;");

        VBox sidebar = new VBox(6);
        sidebar.setPrefWidth(290);
        sidebar.setStyle("-fx-background-color: #0d1117; -fx-padding: 14 12 14 12;");

        Label headerTitle = new Label("URBANFLOW");
        headerTitle.setStyle(
                "-fx-text-fill: #00d4ff; -fx-font-size: 22px; -fx-font-weight: bold; -fx-effect: dropshadow(gaussian, #00d4ff55, 15, 0, 0, 0);");
        Label headerSub = new Label("Smart City Traffic Simulation ");
        headerSub.setStyle("-fx-text-fill: #6a7085; -fx-font-size: 10px; -fx-font-style: italic;");
        sidebar.getChildren().addAll(headerTitle, headerSub);

        VBox controlsCard = createCard("CONTROL PANEL");

        Label modeTitle = new Label("\uD83D\uDEA6 Traffic Mode");
        modeTitle.setStyle("-fx-text-fill: #e6edf3; -fx-font-size: 13px; -fx-font-weight: bold;");

        modeCombo = new ComboBox<>(FXCollections.observableArrayList("Basic", "Adaptive", "Coordinated", "Basic vs Adaptive"));
        modeCombo.setValue("Basic");
        modeCombo.setPrefWidth(270);
        modeCombo.setPrefHeight(32);
        modeCombo.setStyle(
                "-fx-background-color: #bdc4cbff; -fx-font-size: 12; -fx-border-color: #000000ff; -fx-border-radius: 6; -fx-background-radius: 6; -fx-border-width: 1.5;");
        modeCombo.setOnAction(e -> handleModeChange());

        HBox modeIndBox = new HBox(8);
        modeIndBox.setAlignment(Pos.CENTER_LEFT);
        modeIndBox.setPadding(new Insets(4, 8, 4, 8));
        modeIndBox.setStyle(
                "-fx-background-color: #1a1f2b; -fx-background-radius: 6; -fx-border-color: #30363d; -fx-border-radius: 6;");
        Label activeL = new Label("\u25B6 Active:");
        activeL.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 11px; -fx-font-weight: bold;");
        modeLabel = new Label("Basic");
        modeLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px; -fx-font-weight: bold;");
        modeDescLabel = new Label("Fixed cycle");
        modeDescLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-style: italic;");
        modeIndBox.getChildren().addAll(activeL, modeLabel, modeDescLabel);

        HBox btnRow = new HBox(6);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        btnRow.setPadding(new Insets(2, 0, 2, 0));
        startStopBtn = new Button("\u25B6  Start");
        startStopBtn.setPrefWidth(130);
        startStopBtn.setPrefHeight(34);
        startStopBtn.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #238636, #1a7f2f); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12; -fx-cursor: hand; -fx-background-radius: 8; -fx-border-color: #238636; -fx-border-radius: 8;");
        startStopBtn.setOnAction(e -> handleStartStop());

        dayNightToggle = new ToggleButton("\u2600  Day");
        dayNightToggle.setPrefWidth(130);
        dayNightToggle.setPrefHeight(34);
        dayNightToggle.setStyle(
                "-fx-background-color: linear-gradient(to bottom, #d29922, #bb8009); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11; -fx-cursor: hand; -fx-background-radius: 8; -fx-border-color: #d29922; -fx-border-radius: 8;");
        dayNightToggle.setOnAction(e -> handleDayNight());

        btnRow.getChildren().addAll(startStopBtn, dayNightToggle);
        controlsCard.getChildren().addAll(modeTitle, modeCombo, modeIndBox, btnRow);

        VBox paramCard = createCard("PARAMETERS");

        signalValueLabel = new Label("15.0 sec");
        signalValueLabel.setStyle("-fx-text-fill: #f0883e; -fx-font-size: 11px; -fx-font-weight: bold;");
        paramCard.getChildren().addAll(createParamRow("\uD83D\uDEA6 Signal Timing:", signalValueLabel));
        signalSlider = createSlider(5, 30, 15, 5, 4, 1);
        paramCard.getChildren().add(signalSlider);

        densityValueLabel = new Label("5 vehicles");
        densityValueLabel.setStyle("-fx-text-fill: #f0883e; -fx-font-size: 11px; -fx-font-weight: bold;");
        paramCard.getChildren().addAll(createParamRow("\uD83D\uDE97 Traffic Density:", densityValueLabel));
        densitySlider = createSlider(1, 10, 5, 2, 1, 1);
        paramCard.getChildren().add(densitySlider);

        speedValueLabel = new Label("1.0x");
        speedValueLabel.setStyle("-fx-text-fill: #f0883e; -fx-font-size: 11px; -fx-font-weight: bold;");
        paramCard.getChildren().addAll(createParamRow("\u26A1 Sim Speed:", speedValueLabel));
        speedSlider = createSlider(0.5, 3.0, 1.0, 0.5, 4, 0.1);
        paramCard.getChildren().add(speedSlider);

        VBox dashCard = new VBox(4);
        dashCard.setStyle(
                "-fx-background-color: #161b22; -fx-padding: 12; -fx-background-radius: 10; -fx-border-color: #1f6feb44; -fx-border-radius: 10; -fx-border-width: 1.5;");
        Label dashTitle = new Label("LIVE DASHBOARD");
        dashTitle.setStyle("-fx-text-fill: #1f6feb; -fx-font-size: 9px; -fx-font-weight: bold;");

        statsLabel1 = createStatLabel("\uD83D\uDE97 Vehicles: 0", "#58a6ff");
        statsLabel2 = createStatLabel("\u23F1 Avg Wait: 0.0s", "#7ee787");
        statsLabel3 = createStatLabel("\uD83D\uDFE2 Density: Low", "#d29922");
        statsLabel4 = createStatLabel("\uD83D\uDEA6 Signal: 15s", "#f778ba");
        statsLabel5 = createStatLabel("\u2699 Mode: Basic", "#79c0ff");
        statsLabel6 = createStatLabel("\u2600 Day", "#d2a8ff");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #21262d;");

        throughputLabel = createStatLabel("\u2191 0 vehicles/min", "#3fb950");
        throughputLabel.setStyle(throughputLabel.getStyle() + " -fx-font-weight: bold;");
        efficiencyLabel = createStatLabel("\u26A1 Efficiency: 100%", "#f0883e");
        efficiencyLabel.setStyle(efficiencyLabel.getStyle() + " -fx-font-weight: bold;");
        queueLabel = createStatLabel("\uD83D\uDCCA H:0 | V:0", "#58a6ff");
        simTimeLabel = createStatLabel("\u23F1 00:00", "#8b949e");

        dashCard.getChildren().addAll(dashTitle, statsLabel1, statsLabel2, statsLabel3, statsLabel4, statsLabel5,
                statsLabel6, sep, throughputLabel, efficiencyLabel, queueLabel, simTimeLabel);

        VBox legendCard = createCard("VEHICLE LEGEND");
        legendCard.getChildren().addAll(
                createStatLabel("\uD83D\uDE97 Car  \uD83D\uDE8C Bus  \uD83C\uDFCD Motorcycle", "#8b949e"),
                createStatLabel("\uD83D\uDE91 Ambulance  \uD83D\uDE94 Police", "#f85149"),
                createStatLabel("\uD83D\uDEB6 Pedestrian  \uD83D\uDFE2 Go  \uD83D\uDD34 Stop", "#8b949e"));

        sidebar.getChildren().addAll(controlsCard, paramCard, dashCard, legendCard);
        scrollPane.setContent(sidebar);
        root.getChildren().addAll(simulationPane, scrollPane);
    }

    private VBox createCard(String titleText) {
        VBox box = new VBox(8);
        box.setStyle(
                "-fx-background-color: #161b22; -fx-padding: 12; -fx-background-radius: 10; -fx-border-color: #30363d; -fx-border-radius: 10;");
        Label title = new Label(titleText);
        title.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 9px; -fx-font-weight: bold;");
        box.getChildren().add(title);
        return box;
    }

    private HBox createParamRow(String title, Label valueLabel) {
        HBox box = new HBox(4);
        box.setAlignment(Pos.CENTER_LEFT);
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-text-fill: #b0b8c8; -fx-font-size: 11px;");
        box.getChildren().addAll(titleLabel, valueLabel);
        return box;
    }

    private Slider createSlider(double min, double max, double val, double major, int minor, double block) {
        Slider s = new Slider(min, max, val);
        s.setPrefWidth(270);
        s.setShowTickLabels(true);
        s.setShowTickMarks(true);
        s.setMajorTickUnit(major);
        s.setMinorTickCount(minor);
        s.setBlockIncrement(block);
        return s;
    }

    private Label createStatLabel(String text, String color) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");
        return l;
    }

    private void setupSimulation() {
        Rectangle clip = new Rectangle(Road.PANE_WIDTH, Road.PANE_HEIGHT);
        simulationPane.setClip(clip);

        StatisticsManager statsManager = new StatisticsManager(
                statsLabel1, statsLabel2, statsLabel3,
                statsLabel4, statsLabel5, statsLabel6,
                throughputLabel, efficiencyLabel, queueLabel, simTimeLabel, modeDescLabel);

        engine = new SimulationEngine(simulationPane, statsManager);

        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            engine.setSpeedMultiplier(newVal.doubleValue());
            speedValueLabel.setText(String.format("%.1fx", newVal.doubleValue()));
        });

        densitySlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            engine.setSpawnRate(newVal.doubleValue());
            densityValueLabel.setText(String.format("%.0f vehicles", newVal.doubleValue()));
        });

        signalSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            engine.setSignalTime(newVal.doubleValue());
            signalValueLabel.setText(String.format("%.1f sec", newVal.doubleValue()));
        });

        updateModeDescription("Basic");
    }

    private void handleStartStop() {
        if (isRunning) {
            engine.stop();
            isRunning = false;
            startStopBtn.setText("\u25B6  START");
            startStopBtn.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #238636, #1a7f2f); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12; -fx-cursor: hand; -fx-background-radius: 8; -fx-border-color: #238636; -fx-border-radius: 8;");
        } else {
            engine.start();
            isRunning = true;
            startStopBtn.setText("\u23F8  STOP");
            startStopBtn.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #da3633, #b62324); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 12; -fx-cursor: hand; -fx-background-radius: 8; -fx-border-color: #da3633; -fx-border-radius: 8;");
        }
    }

    private void handleModeChange() {
        String selectedMode = modeCombo.getValue();
        if (selectedMode != null) {
            engine.setMode(selectedMode);
            modeLabel.setText(selectedMode);
            updateModeDescription(selectedMode);

            switch (selectedMode) {
                case "Basic":
                    modeLabel.setStyle("-fx-text-fill: #d6e3d8ff; -fx-font-size: 14px; -fx-font-weight: bold;");
                    break;
                case "Adaptive":
                    modeLabel.setStyle("-fx-text-fill: #f0883e; -fx-font-size: 14px; -fx-font-weight: bold;");
                    break;
                case "Coordinated":
                    modeLabel.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 14px; -fx-font-weight: bold;");
                    break;
                case "Basic vs Adaptive":
                    modeLabel.setStyle("-fx-text-fill: #d29922; -fx-font-size: 14px; -fx-font-weight: bold;");
                    break;
            }
        }
    }

    private void updateModeDescription(String mode) {
        if (modeDescLabel == null)
            return;
        switch (mode) {
            case "Basic":
                modeDescLabel.setText("Fixed Cycle Timing");
                modeDescLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 10px; -fx-font-style: italic;");
                break;
            case "Adaptive":
                modeDescLabel.setText("Auto-Adjusting Signals");
                modeDescLabel.setStyle("-fx-text-fill: #f0883e; -fx-font-size: 10px; -fx-font-style: italic;");
                break;
            case "Coordinated":
                modeDescLabel.setText("Green Wave Sync");
                modeDescLabel.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 10px; -fx-font-style: italic;");
                break;
            case "Basic vs Adaptive":
                modeDescLabel.setText("Left: Fixed | Right: Auto");
                modeDescLabel.setStyle("-fx-text-fill: #d29922; -fx-font-size: 10px; -fx-font-style: italic;");
                break;
        }
    }

    private void handleDayNight() {
        boolean isNight = dayNightToggle.isSelected();
        engine.setNightMode(isNight);

        if (isNight) {
            dayNightToggle.setText("\uD83C\uDF19  Night");
            dayNightToggle.setStyle(
                    "-fx-background-color: #2c3e50; -fx-text-fill: #f39c12; -fx-font-weight: bold; -fx-font-size: 11; -fx-cursor: hand; -fx-padding: 5 12; -fx-background-radius: 8;");
        } else {
            dayNightToggle.setText("\u2600  Day");
            dayNightToggle.setStyle(
                    "-fx-background-color: linear-gradient(to bottom, #d29922, #bb8009); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11; -fx-cursor: hand; -fx-background-radius: 8; -fx-border-color: #d29922; -fx-border-radius: 8;");
        }
    }
}
