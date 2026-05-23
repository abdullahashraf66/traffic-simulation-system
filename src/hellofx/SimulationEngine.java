package hellofx;

import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class SimulationEngine {

    private boolean running = false;
    private boolean nightMode = false;
    private String mode = "Basic";
    private double speedMultiplier = 1.0;
    private double spawnRate = 5;
    private double signalTime = 15;

    private Pane simulationPane;
    private Road road;
    private Intersection intersection1, intersection2;
    private List<Vehicle> vehicles;
    private StatisticsManager statsManager;
    private AnimationTimer timer;
    private Random random;

    private long lastNanoTime = 0;
    private double spawnTimer = 0;
    private double flashTimer = 0;
    private double pedestrianTimer = 0;

    public SimulationEngine(Pane simulationPane, StatisticsManager statsManager) {
        this.simulationPane = simulationPane;
        this.statsManager = statsManager;
        this.vehicles = new ArrayList<>();
        this.random = new Random();
        this.road = new Road();
        intersection1 = new Intersection(Road.I1_X, Road.H_CENTER_Y, signalTime, 0, 1);
        intersection2 = new Intersection(Road.I2_X, Road.H_CENTER_Y, signalTime, 4, 2);
        drawCity();
        timer = new AnimationTimer() {
            @Override public void handle(long now) {
                if (lastNanoTime == 0) { lastNanoTime = now; return; }
                double dt = (now - lastNanoTime) / 1_000_000_000.0;
                lastNanoTime = now;
                if (dt > 0.1) dt = 0.1;
                update(dt);
            }
        };
    }

    private void update(double dt) {
        double simDt = dt * speedMultiplier;
        updateTrafficLights(simDt);
        spawnVehicles(simDt);
        spawnPedestrians(simDt);
        handleEmergencyYielding(simDt);
        updateVehicles(simDt);
        handleIntersectionTurning();
        updateLaneOffsets(simDt);
        updateFlashingLights(dt);
        handleCollisions();
        removeOffScreenAndFinishedPedestrians();
        int hQ = countWaiting(intersection1, true) + countWaiting(intersection2, true);
        int vQ = countWaiting(intersection1, false) + countWaiting(intersection2, false);
        statsManager.update(dt, vehicles, signalTime, mode, nightMode, hQ, vQ,
                intersection1.getGreenTime(), intersection2.getGreenTime());
    }


    private void updateTrafficLights(double dt) {
        if (mode.equals("Adaptive")) {
            handleTrueAdaptiveIntersection(intersection1, dt);
            handleTrueAdaptiveIntersection(intersection2, dt);
        } else if (mode.equals("Basic vs Adaptive")) {
            intersection1.update(dt);
            handleTrueAdaptiveIntersection(intersection2, dt);
        } else {
            intersection1.update(dt);
            if (mode.equals("Coordinated")) intersection2.syncWith(intersection1);
            else intersection2.update(dt);
        }
    }

    private void handleTrueAdaptiveIntersection(Intersection inter, double dt) {
        if (inter.getPhase() % 2 != 0) {
            inter.update(dt); 
            return;
        }
        
        inter.addTimeInCurrentGreen(dt);
        
        int currentPhase = inter.getPhase();
        int currentDir = -1;
        if (currentPhase == 0) currentDir = Vehicle.RIGHT;
        if (currentPhase == 2) currentDir = Vehicle.DOWN;
        if (currentPhase == 4) currentDir = Vehicle.LEFT;
        if (currentPhase == 6) currentDir = Vehicle.UP;
        
        int currentDemand = getDemandCount(inter, currentDir);
        
        int[] allDirs = {Vehicle.RIGHT, Vehicle.DOWN, Vehicle.LEFT, Vehicle.UP};
        int otherDemand = 0;
        for (int d : allDirs) {
            if (d != currentDir) otherDemand += getDemandCount(inter, d);
        }
        
        double timeInGreen = inter.getTimeInCurrentGreen();
        boolean shouldSwitch = false;
        
        if (timeInGreen >= 3.0) { 
            if (currentDemand == 0 && otherDemand > 0) {
                shouldSwitch = true;
            } else if (otherDemand > currentDemand * 1.5 && timeInGreen >= 8.0) {
                shouldSwitch = true;
            } else if (timeInGreen >= 40.0 && otherDemand > 0) {
                shouldSwitch = true;
            }
        }
        
        if (shouldSwitch) {
            inter.triggerPhaseSwitch();
            inter.resetTimeInCurrentGreen();
        }
    }

    private int getDemandCount(Intersection inter, int direction) {
        int count = 0;
        for (Vehicle v : vehicles) {
            if (v.getType() == Vehicle.PEDESTRIAN) continue;
            if (v.getDirection() != direction) continue;
            
            if (direction == Vehicle.RIGHT) {
                if (v.getRoadId() == 0 && v.getX() < inter.getCenterX() && Math.abs(v.getX() - inter.getCenterX()) < 200) count++;
            } else if (direction == Vehicle.LEFT) {
                if (v.getRoadId() == 0 && v.getX() > inter.getCenterX() && Math.abs(v.getX() - inter.getCenterX()) < 200) count++;
            } else if (direction == Vehicle.DOWN) {
                int expRoad = (inter.getCenterX() == Road.I1_X) ? 1 : 2;
                if (v.getRoadId() == expRoad && v.getY() < inter.getCenterY() && Math.abs(v.getY() - inter.getCenterY()) < 200) count++;
            } else if (direction == Vehicle.UP) {
                int expRoad = (inter.getCenterX() == Road.I1_X) ? 1 : 2;
                if (v.getRoadId() == expRoad && v.getY() > inter.getCenterY() && Math.abs(v.getY() - inter.getCenterY()) < 200) count++;
            }
        }
        return count;
    }

    private int countWaiting(Intersection inter, boolean horizontal) {
        int count = 0;
        for (Vehicle v : vehicles) {
            if (!v.isStopped() || v.getType() == Vehicle.PEDESTRIAN) continue;
            if (horizontal && v.getRoadId() == 0 && Math.abs(v.getX() - inter.getCenterX()) < 160) count++;
            else if (!horizontal) {
                int expRoad = (inter.getCenterX() == Road.I1_X) ? 1 : 2;
                if (v.getRoadId() == expRoad && Math.abs(v.getY() - Road.H_CENTER_Y) < 160) count++;
            }
        }
        return count;
    }


    private void spawnVehicles(double dt) {
        spawnTimer += dt;
        double interval = 1.6 / (spawnRate / 5.0);
        if (nightMode) interval *= 1.5;
        if (spawnTimer >= interval) { spawnTimer = 0; spawnOneVehicle(); }
    }

    private void spawnPedestrians(double dt) {
        pedestrianTimer += dt;
        double interval = nightMode ? 6.0 : 3.5;
        if (pedestrianTimer >= interval) { pedestrianTimer = 0; spawnOnePedestrian(); }
    }

    private void spawnOneVehicle() {
        int roll = random.nextInt(100);
        int type;
        if (roll < 55) type = Vehicle.CAR;
        else if (roll < 75) type = Vehicle.BUS;
        else if (roll < 95) type = Vehicle.MOTORCYCLE;
        else if (roll < 97) type = Vehicle.AMBULANCE;
        else type = Vehicle.POLICE;

        int roadChoice = random.nextInt(6);
        int direction, roadId, lane = random.nextInt(3);
        double startX, startY;

        if (roadChoice <= 1) {
            roadId = 0; direction = (roadChoice == 0) ? Vehicle.RIGHT : Vehicle.LEFT;
            startY = Road.getHorizontalLaneY(direction, lane);
            startX = (direction == Vehicle.RIGHT) ? -65 : Road.PANE_WIDTH + 65;
        } else if (roadChoice <= 3) {
            roadId = 1; direction = (roadChoice == 2) ? Vehicle.DOWN : Vehicle.UP;
            startX = Road.getVerticalLaneX(direction, lane, 1);
            startY = (direction == Vehicle.DOWN) ? -65 : Road.PANE_HEIGHT + 65;
        } else {
            roadId = 2; direction = (roadChoice == 4) ? Vehicle.DOWN : Vehicle.UP;
            startX = Road.getVerticalLaneX(direction, lane, 2);
            startY = (direction == Vehicle.DOWN) ? -65 : Road.PANE_HEIGHT + 65;
        }
        if (!isSpawnClear(startX, startY, 75)) return;

        Vehicle v = new Vehicle(type, direction, lane, roadId, startX, startY);
        v.setHeadlightsOn(nightMode);
        int tr = random.nextInt(4);
        v.setTurnIntent(tr < 2 ? 0 : (tr == 2 ? 1 : -1));
        vehicles.add(v);
        simulationPane.getChildren().add(v.getVisual());
        statsManager.vehicleGenerated();
    }

    private void spawnOnePedestrian() {
        boolean isSidewalkWalker = random.nextBoolean();

        if (isSidewalkWalker) {
            spawnSidewalkPedestrian();
        } else {
            spawnCrossingPedestrian();
        }
    }

    private void spawnSidewalkPedestrian() {
        double fp = Road.FOOTPATH_WIDTH;
        double[][] hSegments = {
            {0, Road.V1_LEFT - fp},
            {Road.V1_RIGHT + fp, Road.V2_LEFT - fp},
            {Road.V2_RIGHT + fp, Road.PANE_WIDTH}
        };
        double[][] vSegments = {
            {0, Road.H_ROAD_TOP - fp},
            {Road.H_ROAD_BOTTOM + fp, Road.PANE_HEIGHT}
        };

        int choice = random.nextInt(6);
        double startX, startY;
        int walkDir;

        if (choice < 3) {
            double[] seg = hSegments[choice];
            if (seg[1] - seg[0] < 30) return;
            boolean topPath = random.nextBoolean();
            startY = topPath ? (Road.H_ROAD_TOP - fp / 2.0) : (Road.H_ROAD_BOTTOM + fp / 2.0);
            walkDir = random.nextBoolean() ? Vehicle.RIGHT : Vehicle.LEFT;
            startX = (walkDir == Vehicle.RIGHT) ? seg[0] + 5 : seg[1] - 5;
        } else {
            double[] seg = vSegments[(choice - 3) % 2];
            int roadPick = random.nextInt(4);
            switch (roadPick) {
                case 0: startX = Road.V1_LEFT - fp / 2.0; break;
                case 1: startX = Road.V1_RIGHT + fp / 2.0; break;
                case 2: startX = Road.V2_LEFT - fp / 2.0; break;
                default: startX = Road.V2_RIGHT + fp / 2.0; break;
            }
            walkDir = random.nextBoolean() ? Vehicle.DOWN : Vehicle.UP;
            startY = (walkDir == Vehicle.DOWN) ? seg[0] + 5 : seg[1] - 5;
        }

        if (!isSpawnClear(startX, startY, 20)) return;

        Vehicle ped = new Vehicle(Vehicle.PEDESTRIAN, walkDir, 0, -1, startX, startY);
        ped.setCrossingPedestrian(false);
        ped.setWaitingToCross(false);
        vehicles.add(ped);
        simulationPane.getChildren().add(ped.getVisual());
    }

    private void spawnCrossingPedestrian() {
        int intChoice = random.nextBoolean() ? 1 : 2;
        double roadLeft = (intChoice == 1) ? Road.V1_LEFT : Road.V2_LEFT;
        double roadRight = (intChoice == 1) ? Road.V1_RIGHT : Road.V2_RIGHT;
        double cw = Road.CROSSWALK_WIDTH;

        int side = random.nextInt(4);
        double startX, startY;
        int crossDir;

        switch (side) {
            case 0:
                boolean useLeftCW = random.nextBoolean();
                startX = useLeftCW ? (roadLeft - cw / 2.0) : (roadRight + cw / 2.0);
                startY = Road.H_ROAD_TOP - 3;
                crossDir = Vehicle.DOWN;
                break;
            case 1:
                boolean useLeftCW2 = random.nextBoolean();
                startX = useLeftCW2 ? (roadLeft - cw / 2.0) : (roadRight + cw / 2.0);
                startY = Road.H_ROAD_BOTTOM + 3;
                crossDir = Vehicle.UP;
                break;
            case 2:
                boolean useTopCW = random.nextBoolean();
                startY = useTopCW ? (Road.H_ROAD_TOP - cw / 2.0) : (Road.H_ROAD_BOTTOM + cw / 2.0);
                startX = roadLeft - 3;
                crossDir = Vehicle.RIGHT;
                break;
            default:
                boolean useTopCW2 = random.nextBoolean();
                startY = useTopCW2 ? (Road.H_ROAD_TOP - cw / 2.0) : (Road.H_ROAD_BOTTOM + cw / 2.0);
                startX = roadRight + 3;
                crossDir = Vehicle.LEFT;
                break;
        }

        if (!isSpawnClear(startX, startY, 20)) return;

        Vehicle ped = new Vehicle(Vehicle.PEDESTRIAN, crossDir, 0, -1, startX, startY);
        ped.setCrossingPedestrian(true);
        ped.setCrossingDirection(crossDir);
        ped.setWaitingToCross(true);
        vehicles.add(ped);
        simulationPane.getChildren().add(ped.getVisual());
    }

    private boolean isSpawnClear(double x, double y, double clearance) {
        for (Vehicle v : vehicles) {
            if (Math.abs(v.getX() - x) < clearance && Math.abs(v.getY() - y) < clearance) return false;
        }
        return true;
    }


    private void updateVehicles(double dt) {
        for (Vehicle v : vehicles) {
            if (v.getType() == Vehicle.PEDESTRIAN) {
                updatePedestrian(v, dt);
                continue;
            }

            double targetSpeed = v.getMaxSpeed();
            boolean shouldStop = false;

            boolean stoppedAtRedLight = false;
            if (!v.isEmergency()) {
                double distToLight = getDistanceToRedLight(v);
                if (distToLight >= 0 && distToLight < 130) {
                    if (distToLight < 4) { targetSpeed = 0; shouldStop = true; stoppedAtRedLight = true; }
                    else targetSpeed = Math.min(targetSpeed, v.getMaxSpeed() * distToLight / 130.0);
                }
            } else {
                double distToI = getDistanceToIntersectionCenter(v);
                if (distToI >= 0 && distToI < 60) targetSpeed = Math.max(1.5, v.getMaxSpeed() * 0.5);
            }


            double distAhead = getDistanceToEntityAhead(v);
            double safeGap = 20;
            if (distAhead >= 0) {
                if (distAhead < safeGap) { targetSpeed = 0; shouldStop = true; }
                else if (distAhead < safeGap + 40) targetSpeed = Math.min(targetSpeed, v.getMaxSpeed() * (distAhead - safeGap) / 40.0);
            }


            double distToCenter = getDistanceToIntersectionCenter(v);
            boolean insideIntersection = distToCenter >= 0 && distToCenter < 90;
            if (insideIntersection && targetSpeed > 0 && (distAhead < 0 || distAhead >= safeGap + 10)) {
                targetSpeed = Math.max(targetSpeed, v.getMaxSpeed() * 1.5);
            }

            if (shouldStop && !stoppedAtRedLight && v.getWaitTime() > 4.0) {
                targetSpeed = 0.5;
                shouldStop = false;
            }

            v.setSpeed(targetSpeed);
            v.setStopped(shouldStop);
            v.setBraking(targetSpeed < v.getMaxSpeed() * 0.3);
            if (!shouldStop) {
                v.updatePosition(speedMultiplier);
                if (v.getSpeed() > 0) v.addWaitTime(-v.getWaitTime());
            } else {
                v.addWaitTime(dt);
            }
            v.updateBrakeLights();
        }
    }

    private void updatePedestrian(Vehicle ped, double dt) {
        if (!ped.isCrossingPedestrian()) {
            ped.setSpeed(0.5);
            double px = ped.getX(), py = ped.getY();
            int dir = ped.getDirection();

            boolean blocked = false;
            if (dir == Vehicle.RIGHT || dir == Vehicle.LEFT) {
                double checkX = (dir == Vehicle.RIGHT) ? px + 6 : px - 6;

                if ((checkX >= Road.V1_LEFT - 3 && checkX <= Road.V1_RIGHT + 3) ||
                    (checkX >= Road.V2_LEFT - 3 && checkX <= Road.V2_RIGHT + 3)) {
                    blocked = true;
                }
            } else {
                double checkY = (dir == Vehicle.DOWN) ? py + 6 : py - 6;

                if (checkY >= Road.H_ROAD_TOP - 3 && checkY <= Road.H_ROAD_BOTTOM + 3) {
                    blocked = true;
                }
            }

            if (blocked) {
                ped.setStopped(true);
                ped.addWaitTime(dt);
            } else {
                ped.setStopped(false);
                ped.updatePosition(speedMultiplier);
            }
            return;
        }

        ped.setSpeed(0.23);

        int crossDir = ped.getCrossingDirection();
        boolean crossingHRoad = (crossDir == Vehicle.DOWN || crossDir == Vehicle.UP);
        Intersection nearInter = getNearestIntersection(ped);

        boolean canCross;
        if (crossingHRoad) {
            canCross = nearInter.isRedForHorizontal() && nearInter.getPhaseTimer() >= 15.0;
        } else {
            canCross = nearInter.isRedForVertical() && nearInter.getPhaseTimer() >= 15.0;
        }

        if (canCross || !ped.isWaitingToCross()) {
            ped.setWaitingToCross(false);
            ped.setStopped(false);
            ped.updatePosition(speedMultiplier);
        } else {
            ped.setStopped(true);
            ped.setWaitingToCross(true);
            ped.addWaitTime(dt);
        }
    }

    private Intersection getNearestIntersection(Vehicle v) {
        double d1 = Math.abs(v.getX() - Road.I1_X) + Math.abs(v.getY() - Road.H_CENTER_Y);
        double d2 = Math.abs(v.getX() - Road.I2_X) + Math.abs(v.getY() - Road.H_CENTER_Y);
        return d1 < d2 ? intersection1 : intersection2;
    }


    private void handleIntersectionTurning() {
        for (Vehicle v : vehicles) {
            if (v.getType() == Vehicle.PEDESTRIAN || v.isRemoved() || v.hasTurned()) continue;
            if (v.getTurnIntent() == 0) continue;
            if (v.isEmergency()) continue;

            double ix = -1;
            int interIdx = 0;
            if (v.getRoadId() == 0) {
                if (Math.abs(v.getX() - Road.I1_X) < 12) { ix = Road.I1_X; interIdx = 1; }
                else if (Math.abs(v.getX() - Road.I2_X) < 12) { ix = Road.I2_X; interIdx = 2; }
            } else if (v.getRoadId() == 1 && Math.abs(v.getY() - Road.H_CENTER_Y) < 12) {
                ix = Road.I1_X; interIdx = 1;
            } else if (v.getRoadId() == 2 && Math.abs(v.getY() - Road.H_CENTER_Y) < 12) {
                ix = Road.I2_X; interIdx = 2;
            }
            if (ix < 0) continue;

            int newDir = getNewDirection(v.getDirection(), v.getTurnIntent());
            int newRoadId = (newDir == Vehicle.RIGHT || newDir == Vehicle.LEFT) ? 0 : interIdx;
            int newLane = random.nextInt(3);
            double newX, newY;

            if (newDir == Vehicle.RIGHT || newDir == Vehicle.LEFT) {
                newX = ix;
                newY = Road.getHorizontalLaneY(newDir, newLane);
            } else {
                newX = Road.getVerticalLaneX(newDir, newLane, interIdx);
                newY = Road.H_CENTER_Y;
            }

            boolean clear = true;
            for (Vehicle other : vehicles) {
                if (other == v || other.isRemoved()) continue;
                if (Math.abs(other.getX() - newX) < 30 && Math.abs(other.getY() - newY) < 30) {
                    clear = false; break;
                }
            }
            if (!clear) { v.setTurnIntent(0); continue; }

            v.turn(newDir, newRoadId, newLane, newX, newY);
            v.setHasTurned(true);
            v.setHeadlightsOn(nightMode);
        }
    }

    private int getNewDirection(int cur, int turn) {
        if (turn == 1) {
            switch (cur) {
                case Vehicle.RIGHT: return Vehicle.DOWN;
                case Vehicle.DOWN: return Vehicle.LEFT;
                case Vehicle.LEFT: return Vehicle.UP;
                case Vehicle.UP: return Vehicle.RIGHT;
            }
        } else {
            switch (cur) {
                case Vehicle.RIGHT: return Vehicle.UP;
                case Vehicle.DOWN: return Vehicle.RIGHT;
                case Vehicle.LEFT: return Vehicle.DOWN;
                case Vehicle.UP: return Vehicle.LEFT;
            }
        }
        return cur;
    }

    private void handleEmergencyYielding(double dt) {
        List<Vehicle> evs = new ArrayList<>();
        for (Vehicle v : vehicles)
            if (v.isEmergency() && !v.isRemoved()) evs.add(v);

        for (Vehicle ev : evs) {
            double dist = getDistanceToEntityAhead(ev);
            if (dist >= 0 && dist < 50) {
                if (!ev.isYielding()) {

                    boolean[] laneFree = {true, true, true};
                    for (Vehicle other : vehicles) {
                        if (other == ev || other.isRemoved() || other.getRoadId() != ev.getRoadId() || other.getDirection() != ev.getDirection()) continue;
                        double d = getDirectionalDistance(ev, other);
                        if (d > -30 && d < 90) {
                            laneFree[other.getLane()] = false;
                        }
                    }

                    int currentLane = ev.getLane();
                    int newLane = -1;
                    
                    if (currentLane == 1) {
                        if (laneFree[0] && laneFree[2]) newLane = random.nextBoolean() ? 0 : 2;
                        else if (laneFree[0]) newLane = 0;
                        else if (laneFree[2]) newLane = 2;
                    } else if (currentLane == 0) {
                        if (laneFree[1]) newLane = 1;
                    } else if (currentLane == 2) {
                        if (laneFree[1]) newLane = 1;
                    }
                    
                    if (newLane != -1) {
                        ev.setLane(newLane);
                        boolean horiz = (ev.getDirection() == Vehicle.LEFT || ev.getDirection() == Vehicle.RIGHT);
                        double newPos;
                        if (horiz) {
                            newPos = Road.getHorizontalLaneY(ev.getDirection(), newLane);
                        } else {
                            newPos = Road.getVerticalLaneX(ev.getDirection(), newLane, ev.getRoadId());
                        }
                        ev.setOriginalLanePos(newPos);
                        ev.yieldToEmergency(0);
                    }
                }
            } else if (ev.isYielding() && dist > 80) {
                ev.stopYielding();
            }
        }
    }

    private void updateLaneOffsets(double dt) {
        for (Vehicle v : vehicles) {
            if (v.getType() == Vehicle.PEDESTRIAN) continue;
            v.updateLaneOffset(dt);
        }
    }



    private double getDistanceToRedLight(Vehicle v) {
        int dir = v.getDirection();
        double x = v.getX(), y = v.getY(), half = v.getLength() / 2;
        double cw = Road.CROSSWALK_WIDTH;
        if (v.getRoadId() == 0) {
            if (dir == Vehicle.RIGHT) {
                double f = x + half;
                double stop1 = Road.V1_LEFT - cw;
                double stop2 = Road.V2_LEFT - cw;
                if (f < stop1 && !intersection1.canGo(dir)) return stop1 - f;
                if (f > Road.V1_RIGHT + cw && f < stop2 && !intersection2.canGo(dir)) return stop2 - f;
            } else if (dir == Vehicle.LEFT) {
                double f = x - half;
                double stop2 = Road.V2_RIGHT + cw;
                double stop1 = Road.V1_RIGHT + cw;
                if (f > stop2 && !intersection2.canGo(dir)) return f - stop2;
                if (f < Road.V2_LEFT - cw && f > stop1 && !intersection1.canGo(dir)) return f - stop1;
            }
        } else if (v.getRoadId() == 1) {
            if (dir == Vehicle.DOWN) {
                double f = y + half;
                double stop = Road.H_ROAD_TOP - cw;
                if (f < stop && !intersection1.canGo(dir)) return stop - f;
            } else if (dir == Vehicle.UP) {
                double f = y - half;
                double stop = Road.H_ROAD_BOTTOM + cw;
                if (f > stop && !intersection1.canGo(dir)) return f - stop;
            }
        } else if (v.getRoadId() == 2) {
            if (dir == Vehicle.DOWN) {
                double f = y + half;
                double stop = Road.H_ROAD_TOP - cw;
                if (f < stop && !intersection2.canGo(dir)) return stop - f;
            } else if (dir == Vehicle.UP) {
                double f = y - half;
                double stop = Road.H_ROAD_BOTTOM + cw;
                if (f > stop && !intersection2.canGo(dir)) return f - stop;
            }
        }
        return -1;
    }

    private double getDistanceToIntersectionCenter(Vehicle v) {
        double m = Double.MAX_VALUE;
        if (v.getRoadId() == 0) m = Math.min(Math.abs(v.getX() - Road.I1_X), Math.abs(v.getX() - Road.I2_X));
        else m = Math.abs(v.getY() - Road.H_CENTER_Y);
        return m < 200 ? m : -1;
    }

    private double getDistanceToEntityAhead(Vehicle v) {
        double minDist = Double.MAX_VALUE;
        double[] vb = v.getBounds();

        for (Vehicle other : vehicles) {
            if (other == v || other.isRemoved()) continue;
            double[] ob = other.getBounds();
            double dist = -1;

            switch (v.getDirection()) {
                case Vehicle.RIGHT:
                    if (ob[3] > vb[1] + 2 && ob[1] < vb[3] - 2) {
                        if (ob[2] > vb[0] && ob[0] < vb[2]) return 0.0;
                        if (ob[0] >= vb[2] || Math.abs(ob[0] - vb[2]) < 0.1) {
                            dist = Math.max(0.0, ob[0] - vb[2]);
                        }
                    }
                    break;
                case Vehicle.LEFT:
                    if (ob[3] > vb[1] + 2 && ob[1] < vb[3] - 2) {
                        if (ob[2] > vb[0] && ob[0] < vb[2]) return 0.0;
                        if (ob[2] <= vb[0] || Math.abs(vb[0] - ob[2]) < 0.1) {
                            dist = Math.max(0.0, vb[0] - ob[2]);
                        }
                    }
                    break;
                case Vehicle.DOWN:
                    if (ob[2] > vb[0] + 2 && ob[0] < vb[2] - 2) {
                        if (ob[3] > vb[1] && ob[1] < vb[3]) return 0.0;
                        if (ob[1] >= vb[3] || Math.abs(ob[1] - vb[3]) < 0.1) {
                            dist = Math.max(0.0, ob[1] - vb[3]);
                        }
                    }
                    break;
                case Vehicle.UP:
                    if (ob[2] > vb[0] + 2 && ob[0] < vb[2] - 2) {
                        if (ob[3] > vb[1] && ob[1] < vb[3]) return 0.0;
                        if (ob[3] <= vb[1] || Math.abs(vb[1] - ob[3]) < 0.1) {
                            dist = Math.max(0.0, vb[1] - ob[3]);
                        }
                    }
                    break;
            }
            if (dist >= 0 && dist < minDist) minDist = dist;
        }
        return minDist == Double.MAX_VALUE ? -1 : minDist;
    }

    private double getDirectionalDistance(Vehicle from, Vehicle to) {
        switch (from.getDirection()) {
            case Vehicle.RIGHT: return to.getX() - from.getX();
            case Vehicle.LEFT:  return from.getX() - to.getX();
            case Vehicle.DOWN:  return to.getY() - from.getY();
            case Vehicle.UP:    return from.getY() - to.getY();
            default: return -1;
        }
    }


    private void updateFlashingLights(double dt) {
        flashTimer += dt;
        if (flashTimer >= 0.12) {
            flashTimer = 0;
            for (Vehicle v : vehicles) if (v.isEmergency()) v.updateFlashingLights();
        }
    }

    private void handleCollisions() {
        for (int i = 0; i < vehicles.size(); i++) {
            Vehicle v1 = vehicles.get(i);
            if (v1.isRemoved()) continue;
            for (int j = i + 1; j < vehicles.size(); j++) {
                Vehicle v2 = vehicles.get(j);
                if (v2.isRemoved()) continue;
                if (v1.overlaps(v2)) {
                    v1.setRemoved(true);
                    v2.setRemoved(true);
                }
            }
        }
    }

    private void removeOffScreenAndFinishedPedestrians() {
        Iterator<Vehicle> it = vehicles.iterator();
        while (it.hasNext()) {
            Vehicle v = it.next();
            boolean remove = false;

            if (v.isOutOfBounds(Road.PANE_WIDTH, Road.PANE_HEIGHT)) {
                remove = true;
            }


            if (v.getType() == Vehicle.PEDESTRIAN && v.isCrossingPedestrian() && !v.isWaitingToCross()) {
                int cd = v.getCrossingDirection();
                if (cd == Vehicle.DOWN && v.getY() > Road.H_ROAD_BOTTOM + Road.CROSSWALK_WIDTH + 5) remove = true;
                if (cd == Vehicle.UP && v.getY() < Road.H_ROAD_TOP - Road.CROSSWALK_WIDTH - 5) remove = true;
                if (cd == Vehicle.RIGHT) {
                    double rr = (Math.abs(v.getX() - Road.I1_X) < 200) ? Road.V1_RIGHT : Road.V2_RIGHT;
                    if (v.getX() > rr + Road.CROSSWALK_WIDTH + 5) remove = true;
                }
                if (cd == Vehicle.LEFT) {
                    double rl = (Math.abs(v.getX() - Road.I1_X) < 200) ? Road.V1_LEFT : Road.V2_LEFT;
                    if (v.getX() < rl - Road.CROSSWALK_WIDTH - 5) remove = true;
                }
            }


            if (v.getType() == Vehicle.PEDESTRIAN && !v.isCrossingPedestrian() && v.isStopped() && v.getWaitTime() > 3.0) {
                remove = true;
            }


            if (v.getType() == Vehicle.PEDESTRIAN && v.getWaitTime() > 120) {
                remove = true;
            }

            if (v.isRemoved()) {
                remove = true;
            }

            if (remove) {
                simulationPane.getChildren().remove(v.getVisual());
                it.remove();
                if (v.getType() != Vehicle.PEDESTRIAN && !v.isRemoved()) statsManager.vehiclePassed();
            }
        }
    }


    public void start() {
        for (Vehicle v : vehicles) simulationPane.getChildren().remove(v.getVisual());
        vehicles.clear();
        lastNanoTime = 0; spawnTimer = 0; flashTimer = 0; pedestrianTimer = 0;
        statsManager.reset();
        intersection1 = new Intersection(Road.I1_X, Road.H_CENTER_Y, signalTime, 0, 1);
        intersection2 = new Intersection(Road.I2_X, Road.H_CENTER_Y, signalTime, 4, 2);
        drawCity();
        running = true; timer.start();
    }

    public void stop() { running = false; timer.stop(); statsManager.displayFinal(); }
    public boolean isRunning() { return running; }

    public void setMode(String m) {
        this.mode = m;
        if (m.equals("Adaptive")) {
            intersection1.setTimerEnabled(false);
            intersection2.setTimerEnabled(false);
        } else if (m.equals("Basic vs Adaptive")) {
            intersection1.setTimerEnabled(true);
            intersection1.setGreenTime(signalTime);
            intersection2.setTimerEnabled(false);
        } else {
            intersection1.setTimerEnabled(true);
            intersection2.setTimerEnabled(true);
            if (m.equals("Basic")) { 
                intersection1.setGreenTime(signalTime); 
                intersection2.setGreenTime(signalTime); 
            }
        }
    }

    public void setSpeedMultiplier(double s) { this.speedMultiplier = s; }
    public void setSpawnRate(double r) { this.spawnRate = r; }

    public void setSignalTime(double t) {
        this.signalTime = t;
        if (mode.equals("Basic")) { intersection1.setGreenTime(t); intersection2.setGreenTime(t); }
    }

    public void setNightMode(boolean night) {
        this.nightMode = night; drawCity();
        for (Vehicle v : vehicles) v.setHeadlightsOn(nightMode);
    }

    public String getMode() { return mode; }
    public double getSignalTime() { return signalTime; }

    private void drawCity() {
        road.drawCity(simulationPane, nightMode);
        intersection1.addToPane(simulationPane);
        intersection2.addToPane(simulationPane);
        for (Vehicle v : vehicles) simulationPane.getChildren().add(v.getVisual());
    }
}
