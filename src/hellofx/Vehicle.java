package hellofx;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.effect.Glow;

public class Vehicle {


    public static final int CAR = 0;
    public static final int BUS = 1;
    public static final int MOTORCYCLE = 2;
    public static final int AMBULANCE = 3;
    public static final int POLICE = 4;
    public static final int PEDESTRIAN = 5;


    public static final int LEFT = 0;
    public static final int RIGHT = 1;
    public static final int UP = 2;
    public static final int DOWN = 3;


    private static final Color[] CAR_COLORS = {
        Color.rgb(200, 40, 40),   Color.rgb(40, 100, 200),
        Color.rgb(190, 190, 200), Color.rgb(230, 230, 230),
        Color.rgb(35, 35, 40),    Color.rgb(0, 140, 75),
        Color.rgb(230, 150, 0),   Color.rgb(110, 0, 110),
        Color.rgb(0, 90, 140),    Color.rgb(165, 70, 70),
        Color.rgb(90, 90, 100),   Color.rgb(50, 80, 60)
    };


    private double x, y;
    private double speed;
    private double maxSpeed;
    private int direction;
    private int type;
    private int lane;
    private int roadId;


    private boolean stopped;
    private boolean braking;
    private double waitTime;
    private boolean removed;
    private boolean crossingPedestrian;
    private int crossingDirection;
    private boolean waitingToCross;

    private int turnIntent;
    private boolean hasTurned;

    private double laneOffset;
    private double targetLaneOffset;
    private double originalLanePos;
    private boolean yielding;


    private Group visual;
    private Circle headlight1, headlight2;
    private Rectangle brakeLight1, brakeLight2;
    private Circle flashLight1, flashLight2;
    private Rectangle lightBar;
    private boolean flashState;
    private Color vehicleColor;


    public Vehicle(int type, int direction, int lane, int roadId,
                   double startX, double startY) {
        this.type = type;
        this.direction = direction;
        this.lane = lane;
        this.roadId = roadId;
        this.x = startX;
        this.y = startY;
        this.stopped = false;
        this.braking = false;
        this.waitTime = 0;
        this.removed = false;
        this.crossingPedestrian = false;
        this.crossingDirection = -1;
        this.waitingToCross = false;
        this.flashState = false;
        this.laneOffset = 0;
        this.targetLaneOffset = 0;
        this.yielding = false;
        this.turnIntent = 0;
        this.hasTurned = false;


        boolean horiz = (direction == LEFT || direction == RIGHT);
        this.originalLanePos = horiz ? startY : startX;


        switch (type) {
            case CAR:        maxSpeed = 2.0 + Math.random() * 0.8; break;
            case BUS:        maxSpeed = 1.4 + Math.random() * 0.4; break;
            case MOTORCYCLE: maxSpeed = 2.5 + Math.random() * 1.0; break;
            case AMBULANCE:  maxSpeed = 3.0 + Math.random() * 0.5; break;
            case POLICE:     maxSpeed = 3.0 + Math.random() * 0.5; break;
            case PEDESTRIAN: maxSpeed = 0.4 + Math.random() * 0.25; break;
            default:         maxSpeed = 2.0; break;
        }
        speed = maxSpeed;

        vehicleColor = pickColor();
        createVisual();
    }

    private Color pickColor() {
        switch (type) {
            case CAR:        return CAR_COLORS[(int)(Math.random() * CAR_COLORS.length)];
            case BUS:        return Color.rgb(240, 185, 30);
            case MOTORCYCLE: return CAR_COLORS[(int)(Math.random() * CAR_COLORS.length)];
            case AMBULANCE:  return Color.rgb(245, 245, 245);
            case POLICE:     return Color.rgb(20, 30, 70);
            case PEDESTRIAN: return Color.rgb(200, 160, 120);
            default:         return Color.GRAY;
        }
    }


    private void createVisual() {
        visual = new Group();

        switch (type) {
            case CAR:        buildCar(); break;
            case BUS:        buildBus(); break;
            case MOTORCYCLE: buildMotorcycle(); break;
            case AMBULANCE:  buildAmbulance(); break;
            case POLICE:     buildPoliceCar(); break;
            case PEDESTRIAN: buildPedestrian(); break;
        }

        visual.setTranslateX(x);
        visual.setTranslateY(y);
    }

    private void buildCar() {
        double len = 40, wid = 18;
        boolean horiz = (direction == LEFT || direction == RIGHT);
        double bw = horiz ? len : wid;
        double bh = horiz ? wid : len;


        addWheels(bw, bh, 6, 3);


        Rectangle body = roundRect(-bw/2, -bh/2, bw, bh, vehicleColor, 6);
        visual.getChildren().add(body);


        double cabinScale = 0.55;
        Rectangle cabin = roundRect(-bw * cabinScale/2, -bh * 0.7/2,
                                     bw * cabinScale, bh * 0.7, vehicleColor.darker(), 4);
        visual.getChildren().add(cabin);


        addWindshield(bw, bh, 0.2);


        addHeadlights(bw, bh, 2.5);
        addBrakeLights(bw, bh);
    }

    private void buildBus() {
        double len = 60, wid = 20;
        boolean horiz = (direction == LEFT || direction == RIGHT);
        double bw = horiz ? len : wid;
        double bh = horiz ? wid : len;

        addWheels(bw, bh, 8, 3.5);
        Rectangle body = roundRect(-bw/2, -bh/2, bw, bh, vehicleColor, 5);
        visual.getChildren().add(body);


        int windowCount = 6;
        if (horiz) {
            double winSpacing = (bw - 12) / windowCount;
            for (int i = 0; i < windowCount; i++) {
                Rectangle w = new Rectangle(-bw/2 + 6 + i * winSpacing, -bh/2 + 3, winSpacing - 2, 5);
                w.setFill(Color.rgb(140, 190, 240, 0.6));
                visual.getChildren().add(w);
                Rectangle w2 = new Rectangle(-bw/2 + 6 + i * winSpacing, bh/2 - 8, winSpacing - 2, 5);
                w2.setFill(Color.rgb(140, 190, 240, 0.6));
                visual.getChildren().add(w2);
            }
        } else {
            double winSpacing = (bh - 12) / windowCount;
            for (int i = 0; i < windowCount; i++) {
                Rectangle w = new Rectangle(-bw/2 + 3, -bh/2 + 6 + i * winSpacing, 5, winSpacing - 2);
                w.setFill(Color.rgb(140, 190, 240, 0.6));
                visual.getChildren().add(w);
                Rectangle w2 = new Rectangle(bw/2 - 8, -bh/2 + 6 + i * winSpacing, 5, winSpacing - 2);
                w2.setFill(Color.rgb(140, 190, 240, 0.6));
                visual.getChildren().add(w2);
            }
        }


        addWindshield(bw, bh, 0.12);
        addHeadlights(bw, bh, 2.5);
        addBrakeLights(bw, bh);
    }

    private void buildMotorcycle() {
        double len = 26, wid = 9;
        boolean horiz = (direction == LEFT || direction == RIGHT);
        double bw = horiz ? len : wid;
        double bh = horiz ? wid : len;


        Rectangle body = roundRect(-bw/2, -bh/2, bw, bh, vehicleColor, 4);
        visual.getChildren().add(body);


        Circle rider = new Circle(0, 0, 4);
        rider.setFill(Color.rgb(40, 40, 45));
        rider.setStroke(Color.rgb(80, 80, 85));
        rider.setStrokeWidth(1);
        visual.getChildren().add(rider);


        Color wheelCol = Color.rgb(25, 25, 25);
        if (horiz) {
            visual.getChildren().add(new Circle(-bw/2 + 3, 0, 3, wheelCol));
            visual.getChildren().add(new Circle(bw/2 - 3, 0, 3, wheelCol));
        } else {
            visual.getChildren().add(new Circle(0, -bh/2 + 3, 3, wheelCol));
            visual.getChildren().add(new Circle(0, bh/2 - 3, 3, wheelCol));
        }


        addHeadlights(bw, bh, 2);
        addBrakeLights(bw, bh);
    }

    private void buildAmbulance() {
        double len = 50, wid = 20;
        boolean horiz = (direction == LEFT || direction == RIGHT);
        double bw = horiz ? len : wid;
        double bh = horiz ? wid : len;

        addWheels(bw, bh, 7, 3.5);


        Rectangle body = roundRect(-bw/2, -bh/2, bw, bh, vehicleColor, 5);
        body.setStroke(Color.rgb(200, 200, 200));
        body.setStrokeWidth(1);
        visual.getChildren().add(body);


        if (horiz) {
            Rectangle stripe = new Rectangle(-bw/2 + 3, bh/2 - 5, bw - 6, 3);
            stripe.setFill(Color.rgb(220, 30, 30));
            visual.getChildren().add(stripe);
            Rectangle stripe2 = new Rectangle(-bw/2 + 3, -bh/2 + 2, bw - 6, 3);
            stripe2.setFill(Color.rgb(220, 30, 30));
            visual.getChildren().add(stripe2);
        } else {
            Rectangle stripe = new Rectangle(bw/2 - 5, -bh/2 + 3, 3, bh - 6);
            stripe.setFill(Color.rgb(220, 30, 30));
            visual.getChildren().add(stripe);
            Rectangle stripe2 = new Rectangle(-bw/2 + 2, -bh/2 + 3, 3, bh - 6);
            stripe2.setFill(Color.rgb(220, 30, 30));
            visual.getChildren().add(stripe2);
        }


        Rectangle crossH = new Rectangle(-8, -2, 16, 4);
        crossH.setFill(Color.rgb(220, 30, 30));
        Rectangle crossV = new Rectangle(-2, -8, 4, 16);
        crossV.setFill(Color.rgb(220, 30, 30));
        visual.getChildren().addAll(crossV, crossH);


        addEmergencyLightBar(bw, bh);
        addHeadlights(bw, bh, 3);
        addBrakeLights(bw, bh);
    }

    private void buildPoliceCar() {
        double len = 44, wid = 19;
        boolean horiz = (direction == LEFT || direction == RIGHT);
        double bw = horiz ? len : wid;
        double bh = horiz ? wid : len;

        addWheels(bw, bh, 6, 3.5);


        Rectangle body = roundRect(-bw/2, -bh/2, bw, bh, vehicleColor, 5);
        visual.getChildren().add(body);


        if (horiz) {
            Rectangle stripe = new Rectangle(-bw/2 + 3, -2, bw - 6, 4);
            stripe.setFill(Color.WHITE);
            visual.getChildren().add(stripe);
        } else {
            Rectangle stripe = new Rectangle(-2, -bh/2 + 3, 4, bh - 6);
            stripe.setFill(Color.WHITE);
            visual.getChildren().add(stripe);
        }


        Rectangle badge = roundRect(-7, -3, 14, 6, Color.rgb(30, 80, 180), 2);
        visual.getChildren().add(badge);


        addWindshield(bw, bh, 0.2);
        addEmergencyLightBar(bw, bh);
        addHeadlights(bw, bh, 2.5);
        addBrakeLights(bw, bh);
    }

    private void buildPedestrian() {

        Color[] skins = {
            Color.rgb(255, 220, 185), Color.rgb(240, 195, 130),
            Color.rgb(195, 135, 70),  Color.rgb(140, 90, 40)
        };
        Color[] clothes = {
            Color.rgb(200, 50, 50), Color.rgb(50, 100, 200),
            Color.rgb(50, 150, 80), Color.rgb(200, 180, 50),
            Color.rgb(100, 50, 150), Color.rgb(60, 60, 60),
            Color.rgb(220, 140, 30), Color.rgb(30, 130, 130)
        };
        Color skin = skins[(int)(Math.random() * skins.length)];
        Color cloth = clothes[(int)(Math.random() * clothes.length)];


        Rectangle body = new Rectangle(-2.5, -1, 5, 5);
        body.setFill(cloth);
        body.setArcWidth(2);
        body.setArcHeight(2);
        visual.getChildren().add(body);


        Circle head = new Circle(0, -3.5, 3, skin);
        head.setStroke(skin.darker());
        head.setStrokeWidth(0.5);
        visual.getChildren().add(head);

        visual.setTranslateX(x);
        visual.setTranslateY(y);
    }


    private void addEmergencyLightBar(double bw, double bh) {

        lightBar = new Rectangle(-bw * 0.25, -3, bw * 0.5, 6);
        lightBar.setFill(Color.rgb(40, 40, 45));
        lightBar.setArcWidth(3);
        lightBar.setArcHeight(3);
        visual.getChildren().add(lightBar);


        flashLight1 = new Circle(-bw * 0.15, 0, 3.5, Color.RED);
        flashLight2 = new Circle(bw * 0.15, 0, 3.5, Color.BLUE);
        flashLight1.setEffect(new Glow(0.6));
        flashLight2.setEffect(new Glow(0.6));
        visual.getChildren().addAll(flashLight1, flashLight2);
    }

    private void addWheels(double bw, double bh, double wLen, double wWid) {
        Color wheelColor = Color.rgb(25, 25, 28);
        boolean horiz = (direction == LEFT || direction == RIGHT);

        if (horiz) {
            visual.getChildren().add(new Rectangle(bw/2 - wLen - 1, -bh/2 - 1, wLen, wWid));
            visual.getChildren().add(new Rectangle(bw/2 - wLen - 1, bh/2 - wWid + 1, wLen, wWid));
            visual.getChildren().add(new Rectangle(-bw/2 + 1, -bh/2 - 1, wLen, wWid));
            visual.getChildren().add(new Rectangle(-bw/2 + 1, bh/2 - wWid + 1, wLen, wWid));
        } else {
            visual.getChildren().add(new Rectangle(-bw/2 - 1, bh/2 - wLen - 1, wWid, wLen));
            visual.getChildren().add(new Rectangle(bw/2 - wWid + 1, bh/2 - wLen - 1, wWid, wLen));
            visual.getChildren().add(new Rectangle(-bw/2 - 1, -bh/2 + 1, wWid, wLen));
            visual.getChildren().add(new Rectangle(bw/2 - wWid + 1, -bh/2 + 1, wWid, wLen));
        }


        for (int i = visual.getChildren().size() - 4; i < visual.getChildren().size(); i++) {
            ((Rectangle) visual.getChildren().get(i)).setFill(wheelColor);
            ((Rectangle) visual.getChildren().get(i)).setArcWidth(2);
            ((Rectangle) visual.getChildren().get(i)).setArcHeight(2);
        }
    }

    private void addWindshield(double bw, double bh, double ratio) {
        Color glass = Color.rgb(120, 180, 230, 0.55);
        double ww, wh;

        switch (direction) {
            case RIGHT:
                ww = bw * ratio; wh = bh * 0.7;
                visual.getChildren().add(roundRect(bw/2 - ww - 2, -wh/2, ww, wh, glass, 3));
                break;
            case LEFT:
                ww = bw * ratio; wh = bh * 0.7;
                visual.getChildren().add(roundRect(-bw/2 + 2, -wh/2, ww, wh, glass, 3));
                break;
            case DOWN:
                ww = bw * 0.7; wh = bh * ratio;
                visual.getChildren().add(roundRect(-ww/2, bh/2 - wh - 2, ww, wh, glass, 3));
                break;
            case UP:
                ww = bw * 0.7; wh = bh * ratio;
                visual.getChildren().add(roundRect(-ww/2, -bh/2 + 2, ww, wh, glass, 3));
                break;
        }
    }

    private void addHeadlights(double bw, double bh, double r) {
        Color hlColor = Color.rgb(255, 255, 180, 0.9);
        switch (direction) {
            case RIGHT:
                headlight1 = new Circle(bw/2 + 1, -bh/2 + 3, r, hlColor);
                headlight2 = new Circle(bw/2 + 1, bh/2 - 3, r, hlColor);
                break;
            case LEFT:
                headlight1 = new Circle(-bw/2 - 1, -bh/2 + 3, r, hlColor);
                headlight2 = new Circle(-bw/2 - 1, bh/2 - 3, r, hlColor);
                break;
            case DOWN:
                headlight1 = new Circle(-bw/2 + 3, bh/2 + 1, r, hlColor);
                headlight2 = new Circle(bw/2 - 3, bh/2 + 1, r, hlColor);
                break;
            case UP:
                headlight1 = new Circle(-bw/2 + 3, -bh/2 - 1, r, hlColor);
                headlight2 = new Circle(bw/2 - 3, -bh/2 - 1, r, hlColor);
                break;
        }
        headlight1.setVisible(false);
        headlight2.setVisible(false);
        visual.getChildren().addAll(headlight1, headlight2);
    }

    private void addBrakeLights(double bw, double bh) {
        Color br = Color.rgb(255, 0, 0, 0.85);
        double brl = 4, brw = 2.5;
        switch (direction) {
            case RIGHT:
                brakeLight1 = new Rectangle(-bw/2 - 1, -bh/2 + 1, brl, brw);
                brakeLight2 = new Rectangle(-bw/2 - 1, bh/2 - brw - 1, brl, brw);
                break;
            case LEFT:
                brakeLight1 = new Rectangle(bw/2 - brl + 1, -bh/2 + 1, brl, brw);
                brakeLight2 = new Rectangle(bw/2 - brl + 1, bh/2 - brw - 1, brl, brw);
                break;
            case DOWN:
                brakeLight1 = new Rectangle(-bw/2 + 1, -bh/2 - 1, brw, brl);
                brakeLight2 = new Rectangle(bw/2 - brw - 1, -bh/2 - 1, brw, brl);
                break;
            case UP:
                brakeLight1 = new Rectangle(-bw/2 + 1, bh/2 - brl + 1, brw, brl);
                brakeLight2 = new Rectangle(bw/2 - brw - 1, bh/2 - brl + 1, brw, brl);
                break;
        }
        brakeLight1.setFill(br);
        brakeLight2.setFill(br);
        brakeLight1.setVisible(false);
        brakeLight2.setVisible(false);
        visual.getChildren().addAll(brakeLight1, brakeLight2);
    }

    private Rectangle roundRect(double x, double y, double w, double h, Color c, double arc) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(c);
        r.setArcWidth(arc);
        r.setArcHeight(arc);
        return r;
    }


    public void updatePosition(double speedMultiplier) {
        if (stopped) return;
        double ms = speed * speedMultiplier;
        switch (direction) {
            case RIGHT: x += ms; break;
            case LEFT:  x -= ms; break;
            case DOWN:  y += ms; break;
            case UP:    y -= ms; break;
        }
        visual.setTranslateX(x);
        visual.setTranslateY(y);
    }

    public void updateLaneOffset(double dt) {
        if (type == PEDESTRIAN) return;

        double lerpSpeed = 3.0;
        double diff = targetLaneOffset - laneOffset;

        if (Math.abs(diff) < 0.5) {
            laneOffset = targetLaneOffset;
        } else {
            laneOffset += diff * lerpSpeed * dt;
        }

        boolean horiz = (direction == LEFT || direction == RIGHT);
        if (horiz) {
            y = originalLanePos + laneOffset;
        } else {
            x = originalLanePos + laneOffset;
        }
        visual.setTranslateX(x);
        visual.setTranslateY(y);
    }

    public void yieldToEmergency(double offset) {
        this.targetLaneOffset = offset;
        this.yielding = true;
    }

    public void stopYielding() {
        this.targetLaneOffset = 0;
        this.yielding = false;
    }

    public void turn(int newDirection, int newRoadId, int newLane, double newX, double newY) {
        visual.getChildren().clear();
        this.direction = newDirection;
        this.roadId = newRoadId;
        this.lane = newLane;
        this.x = newX;
        this.y = newY;
        headlight1 = headlight2 = null;
        brakeLight1 = brakeLight2 = null;
        flashLight1 = flashLight2 = null;
        lightBar = null;
        boolean horiz = (direction == LEFT || direction == RIGHT);
        this.originalLanePos = horiz ? y : x;
        this.laneOffset = 0;
        this.targetLaneOffset = 0;
        this.yielding = false;
        switch (type) {
            case CAR:        buildCar(); break;
            case BUS:        buildBus(); break;
            case MOTORCYCLE: buildMotorcycle(); break;
            case AMBULANCE:  buildAmbulance(); break;
            case POLICE:     buildPoliceCar(); break;
        }
        visual.setTranslateX(x);
        visual.setTranslateY(y);
    }

    public void updateBrakeLights() {
        if (type == PEDESTRIAN) return;
        boolean show = stopped || braking;
        if (brakeLight1 != null) brakeLight1.setVisible(show);
        if (brakeLight2 != null) brakeLight2.setVisible(show);
    }

    public void setHeadlightsOn(boolean on) {
        if (type == PEDESTRIAN || type == MOTORCYCLE) return;
        if (headlight1 != null) headlight1.setVisible(on);
        if (headlight2 != null) headlight2.setVisible(on);
    }

    public void updateFlashingLights() {
        if (type != AMBULANCE && type != POLICE) return;
        flashState = !flashState;
        if (flashLight1 != null) {
            flashLight1.setFill(flashState ? Color.RED : Color.rgb(255, 0, 0, 0.15));
            flashLight2.setFill(flashState ? Color.rgb(0, 0, 255, 0.15) : Color.BLUE);
            flashLight1.setEffect(flashState ? new Glow(0.9) : null);
            flashLight2.setEffect(flashState ? null : new Glow(0.9));
        }
    }

    public boolean isOutOfBounds(double pw, double ph) {
        return x < -80 || x > pw + 80 || y < -80 || y > ph + 80;
    }


    public void setX(double newX) {
        this.x = newX;
        visual.setTranslateX(x);
    }


    public void setY(double newY) {
        this.y = newY;
        visual.setTranslateY(y);
    }



    public double getLength() {
        switch (type) {
            case CAR:        return 40;
            case BUS:        return 60;
            case MOTORCYCLE: return 26;
            case AMBULANCE:  return 50;
            case POLICE:     return 44;
            case PEDESTRIAN: return 8;
            default:         return 40;
        }
    }

    public double getBodyWidth() {
        switch (type) {
            case CAR:        return 18;
            case BUS:        return 20;
            case MOTORCYCLE: return 9;
            case AMBULANCE:  return 20;
            case POLICE:     return 19;
            case PEDESTRIAN: return 6;
            default:         return 18;
        }
    }

    public boolean isEmergency() {
        return type == AMBULANCE || type == POLICE;
    }

    public double[] getBounds() {
        double len = getLength();
        double wid = getBodyWidth();
        boolean horiz = (direction == LEFT || direction == RIGHT);
        double halfW = horiz ? len / 2.0 : wid / 2.0;
        double halfH = horiz ? wid / 2.0 : len / 2.0;
        return new double[] { x - halfW, y - halfH, x + halfW, y + halfH };
    }

    public boolean overlaps(Vehicle other) {
        double[] a = this.getBounds();
        double[] b = other.getBounds();
        return a[0] < b[2] && a[2] > b[0] && a[1] < b[3] && a[3] > b[1];
    }



    public double getX() { return x; }
    public double getY() { return y; }
    public double getSpeed() { return speed; }
    public void setSpeed(double s) { this.speed = s; }
    public double getMaxSpeed() { return maxSpeed; }
    public int getDirection() { return direction; }
    public int getType() { return type; }
    public int getLane() { return lane; }
    public void setLane(int l) { this.lane = l; }
    public int getRoadId() { return roadId; }
    public void setRoadId(int id) { this.roadId = id; }
    public void setDirection(int d) { this.direction = d; }
    public boolean isStopped() { return stopped; }
    public void setStopped(boolean s) { this.stopped = s; }
    public boolean isBraking() { return braking; }
    public void setBraking(boolean b) { this.braking = b; }
    public double getWaitTime() { return waitTime; }
    public void addWaitTime(double dt) { this.waitTime += dt; }
    public boolean isRemoved() { return removed; }
    public void setRemoved(boolean r) { this.removed = r; }
    public Group getVisual() { return visual; }
    public boolean isYielding() { return yielding; }
    public double getLaneOffset() { return laneOffset; }
    public double getOriginalLanePos() { return originalLanePos; }
    public void setOriginalLanePos(double p) { 
        this.laneOffset = this.originalLanePos - p;
        this.originalLanePos = p; 
    }
    public boolean isCrossingPedestrian() { return crossingPedestrian; }
    public void setCrossingPedestrian(boolean c) { this.crossingPedestrian = c; }
    public int getCrossingDirection() { return crossingDirection; }
    public void setCrossingDirection(int d) { this.crossingDirection = d; }
    public boolean isWaitingToCross() { return waitingToCross; }
    public void setWaitingToCross(boolean w) { this.waitingToCross = w; }
    public int getTurnIntent() { return turnIntent; }
    public void setTurnIntent(int t) { this.turnIntent = t; }
    public boolean hasTurned() { return hasTurned; }
    public void setHasTurned(boolean h) { this.hasTurned = h; }
}
