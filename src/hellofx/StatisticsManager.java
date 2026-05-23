package hellofx;

import javafx.scene.control.Label;
import java.util.List;

public class StatisticsManager {
    private int totalVehiclesGenerated;
    private int totalVehiclesPassed;
    private double totalWaitTime;
    private int waitingEvents;
    private int currentVehicleCount;
    private double simulationTime;
    private int recentPassed;
    private double throughputTimer;
    private double currentThroughput;
    private Label vehicleLabel;
    private Label waitLabel;
    private Label densityLabel;
    private Label signalLabel;
    private Label modeLabel;
    private Label timeLabel;
    private Label throughputLabel;
    private Label efficiencyLabel;
    private Label queueLabel;
    private Label simTimeLabel;
    private Label modeDescLabel;

    public StatisticsManager(Label vehicleLabel, Label waitLabel, Label densityLabel,
                              Label signalLabel, Label modeLabel, Label timeLabel,
                              Label throughputLabel, Label efficiencyLabel,
                              Label queueLabel, Label simTimeLabel, Label modeDescLabel) {
        this.vehicleLabel = vehicleLabel;
        this.waitLabel = waitLabel;
        this.densityLabel = densityLabel;
        this.signalLabel = signalLabel;
        this.modeLabel = modeLabel;
        this.timeLabel = timeLabel;
        this.throughputLabel = throughputLabel;
        this.efficiencyLabel = efficiencyLabel;
        this.queueLabel = queueLabel;
        this.simTimeLabel = simTimeLabel;
        this.modeDescLabel = modeDescLabel;
        reset();
    }

    public void reset() {
        totalVehiclesGenerated = 0;
        totalVehiclesPassed = 0;
        totalWaitTime = 0;
        waitingEvents = 0;
        currentVehicleCount = 0;
        simulationTime = 0;
        recentPassed = 0;
        throughputTimer = 0;
        currentThroughput = 0;
    }

    public void update(double deltaTime, List<Vehicle> vehicles,
                        double signalTime, String mode, boolean nightMode,
                        int hQueue, int vQueue, double currentGreenH, double currentGreenV) {
        simulationTime += deltaTime;
        currentVehicleCount = vehicles.size();
        throughputTimer += deltaTime;
        if (throughputTimer >= 5.0) {
            currentThroughput = (recentPassed / throughputTimer) * 60.0;
            recentPassed = 0;
            throughputTimer = 0;
        }
        int stoppedCount = 0;
        int movingCount = 0;
        int emergencyCount = 0;
        for (Vehicle v : vehicles) {
            if (v.getType() == Vehicle.PEDESTRIAN) continue;
            if (v.isEmergency()) emergencyCount++;
            if (v.isStopped()) {
                totalWaitTime += deltaTime;
                waitingEvents++;
                stoppedCount++;
            } else {
                movingCount++;
            }
        }

        int totalNonPed = stoppedCount + movingCount;
        double efficiency = totalNonPed > 0 ? (movingCount * 100.0 / totalNonPed) : 100;

        updateDisplay(signalTime, mode, nightMode, efficiency,
                      hQueue, vQueue, emergencyCount, currentGreenH, currentGreenV);
    }

    public void vehicleGenerated() { totalVehiclesGenerated++; }

    public void vehiclePassed() {
        totalVehiclesPassed++;
        recentPassed++;
    }

    private void updateDisplay(double signalTime, String mode, boolean nightMode,
                                double efficiency, int hQueue, int vQueue,
                                int emergencyCount, double greenH, double greenV) {
        vehicleLabel.setText("\uD83D\uDE97 Vehicles: " + currentVehicleCount
                + "  (Total: " + totalVehiclesGenerated + ")");
        double avgWait = waitingEvents > 0 ? (totalWaitTime / waitingEvents) * 60 : 0;
        waitLabel.setText("\u23F1 Avg Wait: " + String.format("%.1f", avgWait) + "s");
        String density;
        String densityIcon;
        if (currentVehicleCount < 15) { density = "Low"; densityIcon = "\uD83D\uDFE2"; }
        else if (currentVehicleCount < 30) { density = "Medium"; densityIcon = "\uD83D\uDFE1"; }
        else { density = "High"; densityIcon = "\uD83D\uDD34"; }
        densityLabel.setText(densityIcon + " Density: " + density);
        signalLabel.setText("\uD83D\uDEA6 Signal: " + (int) signalTime + "s");
        modeLabel.setText("\u2699 Mode: " + mode);
        timeLabel.setText(nightMode ? "\uD83C\uDF19 Night" : "\u2600 Day");
        if (throughputLabel != null)
            throughputLabel.setText("\u2191 " + String.format("%.0f", currentThroughput) + " vehicles/min");
        if (efficiencyLabel != null) {
            String effIcon = efficiency > 70 ? "\u26A1" : "\u26A0";
            efficiencyLabel.setText(effIcon + " Efficiency: " + String.format("%.0f", efficiency) + "%");
        }
        if (queueLabel != null)
            queueLabel.setText("\uD83D\uDCCA H:" + hQueue + " | V:" + vQueue
                    + (emergencyCount > 0 ? " | \uD83D\uDE91" + emergencyCount : ""));
        if (simTimeLabel != null) {
            int mins = (int)(simulationTime / 60);
            int secs = (int)(simulationTime % 60);
            simTimeLabel.setText("\u23F1 " + String.format("%02d:%02d", mins, secs));
        }
        if (modeDescLabel != null) {
            switch (mode) {
                case "Basic":
                    modeDescLabel.setText("Fixed " + (int)signalTime + "s cycle");
                    break;
                case "Adaptive":
                    String adj = "";
                    if (Math.abs(greenH - greenV) > 2) {
                        adj = greenH > greenV ? " (H+" + (int)(greenH-greenV) + "s)" : " (V+" + (int)(greenV-greenH) + "s)";
                    }
                    modeDescLabel.setText("Auto-adjusting" + adj);
                    break;
                case "Coordinated":
                    modeDescLabel.setText("Green wave synced");
                    break;
                default:
                    modeDescLabel.setText("");
            }
        }
    }

    public void displayFinal() {
        double avgWait = waitingEvents > 0 ? (totalWaitTime / waitingEvents) * 60 : 0;
        vehicleLabel.setText("\uD83D\uDE97 Total: " + totalVehiclesGenerated
                + " | Passed: " + totalVehiclesPassed);
        waitLabel.setText("\u23F1 Avg Wait: " + String.format("%.1fs", avgWait));

        String density;
        if (currentVehicleCount < 15) density = "Low";
        else if (currentVehicleCount < 30) density = "Medium";
        else density = "High";
        densityLabel.setText("\uD83D\uDCCA Final Density: " + density);

        if (throughputLabel != null)
            throughputLabel.setText("\u2191 Final: " + String.format("%.0f", currentThroughput) + " veh/min");
    }

    public int getTotalVehiclesGenerated() { return totalVehiclesGenerated; }
    public int getCurrentVehicleCount() { return currentVehicleCount; }
    public double getSimulationTime() { return simulationTime; }
}
