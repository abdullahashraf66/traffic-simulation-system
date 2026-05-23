package hellofx;

import javafx.scene.layout.Pane;

public class Intersection {
    private double centerX;
    private double centerY;
    private TrafficLight westLight;
    private TrafficLight eastLight;
    private TrafficLight northLight;
    private TrafficLight southLight;
    private int phase;
    private double phaseTimer;
    private double greenTime;
    private static final double YELLOW_TIME = 5.0;
    private int intersectionId;
    private boolean timerEnabled = true;
    private double timeInCurrentGreen = 0;

    public Intersection(double centerX, double centerY,
                         double greenTime, int startPhase, int id) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.greenTime = greenTime;
        this.phase = startPhase;
        this.intersectionId = id;
        if (phase % 2 == 0) {
            phaseTimer = greenTime;
        } else {
            phaseTimer = YELLOW_TIME;
        }
        double roadLeft = (id == 1) ? Road.V1_LEFT : Road.V2_LEFT;
        double roadRight = (id == 1) ? Road.V1_RIGHT : Road.V2_RIGHT;
        double fpW = Road.FOOTPATH_WIDTH;
        double wX = roadLeft - fpW - 8;
        double wY = Road.H_ROAD_BOTTOM + fpW - 10;
        westLight = new TrafficLight(wX, wY);
        double eX = roadRight + fpW - 5;
        double eY = Road.H_ROAD_TOP - fpW - 20;
        eastLight = new TrafficLight(eX, eY);
        double nX = roadLeft - fpW - 8;
        double nY = Road.H_ROAD_TOP - fpW - 20;
        northLight = new TrafficLight(nX, nY);
        double sX = roadRight + fpW - 5;
        double sY = Road.H_ROAD_BOTTOM + fpW - 10;
        southLight = new TrafficLight(sX, sY);
        updateLights();
    }

    public void update(double deltaTime) {
        if (!timerEnabled && phase % 2 == 0) {
            return;
        }

        phaseTimer -= deltaTime;

        if (phaseTimer <= 0) {
            phase = (phase + 1) % 8;

            if (phase % 2 == 0) {
                phaseTimer = greenTime;
                timeInCurrentGreen = 0;
            } else {
                phaseTimer = YELLOW_TIME;
            }
        }

        updateLights();
    }

    public void setTimerEnabled(boolean enabled) { this.timerEnabled = enabled; }
    public boolean isTimerEnabled() { return timerEnabled; }

    public void addTimeInCurrentGreen(double dt) { this.timeInCurrentGreen += dt; }
    public double getTimeInCurrentGreen() { return timeInCurrentGreen; }
    public void resetTimeInCurrentGreen() { this.timeInCurrentGreen = 0; }

    public void triggerPhaseSwitch() {
        if (phase % 2 == 0) {
            phase = (phase + 1) % 8;
            phaseTimer = YELLOW_TIME;
            updateLights();
        }
    }

    private void updateLights() {
        double totalCycleRemaining;

        switch (phase) {
            case 0:
                westLight.setState(TrafficLight.GREEN, phaseTimer);
                eastLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME + greenTime);
                northLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME);
                southLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                break;

            case 1:
                westLight.setState(TrafficLight.YELLOW, phaseTimer);
                eastLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME + greenTime);
                northLight.setState(TrafficLight.RED, phaseTimer);
                southLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                break;

            case 2:
                northLight.setState(TrafficLight.GREEN, phaseTimer);
                westLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                eastLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime);
                southLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME);
                break;

            case 3:
                northLight.setState(TrafficLight.YELLOW, phaseTimer);
                westLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                eastLight.setState(TrafficLight.RED, phaseTimer + greenTime);
                southLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME);
                break;

            case 4:
                eastLight.setState(TrafficLight.GREEN, phaseTimer);
                westLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME);
                northLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                southLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime);
                break;

            case 5:
                eastLight.setState(TrafficLight.YELLOW, phaseTimer);
                westLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME);
                northLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                southLight.setState(TrafficLight.RED, phaseTimer + greenTime);
                break;

            case 6:
                southLight.setState(TrafficLight.GREEN, phaseTimer);
                westLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME);
                northLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME);
                eastLight.setState(TrafficLight.RED, phaseTimer + YELLOW_TIME + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                break;

            case 7:
                southLight.setState(TrafficLight.YELLOW, phaseTimer);
                westLight.setState(TrafficLight.RED, phaseTimer);
                northLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME);
                eastLight.setState(TrafficLight.RED, phaseTimer + greenTime + YELLOW_TIME + greenTime + YELLOW_TIME);
                break;
        }
    }

    public void addToPane(Pane pane) {
        pane.getChildren().addAll(
            westLight.getVisual(), eastLight.getVisual(),
            northLight.getVisual(), southLight.getVisual()
        );
    }

    public boolean canGo(int direction) {
        switch (direction) {
            case Vehicle.RIGHT: return phase == 0;
            case Vehicle.DOWN:  return phase == 2;
            case Vehicle.LEFT:  return phase == 4;
            case Vehicle.UP:    return phase == 6;
            default: return false;
        }
    }

    public boolean canGoHorizontal() { return phase == 0 || phase == 4; }

    public boolean canGoVertical() { return phase == 2 || phase == 6; }

    public boolean isRedForHorizontal() { return !canGoHorizontal(); }
    public boolean isRedForVertical() { return !canGoVertical(); }

    public boolean isRedForDirection(int vehicleDirection) {
        return !canGo(vehicleDirection);
    }

    public double getCenterX() { return centerX; }
    public double getCenterY() { return centerY; }
    public double getGreenTime() { return greenTime; }
    public void setGreenTime(double t) { this.greenTime = Math.max(5, t); }
    public int getPhase() { return phase; }
    public double getPhaseTimer() { return phaseTimer; }
    public int getIntersectionId() { return intersectionId; }

    public void syncWith(Intersection other) {
        this.phase = other.phase;
        this.phaseTimer = other.phaseTimer;
        this.greenTime = other.greenTime;
        updateLights();
    }

    public TrafficLight getWestLight() { return westLight; }
    public TrafficLight getEastLight() { return eastLight; }
    public TrafficLight getNorthLight() { return northLight; }
    public TrafficLight getSouthLight() { return southLight; }
    public TrafficLight getHLight() { return westLight; }
    public TrafficLight getVLight() { return northLight; }
}
