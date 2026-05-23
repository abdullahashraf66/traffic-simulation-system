package hellofx;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;

public class TrafficLight {
    public static final int RED = 0;
    public static final int YELLOW = 1;
    public static final int GREEN = 2;
    private int state;
    private double timeRemaining;
    private Group visual;
    private Circle redCircle, yellowCircle, greenCircle;
    private Text timerText;

    public TrafficLight(double x, double y) {
        this.state = RED;
        this.timeRemaining = 0;
        createVisual(x, y);
    }

    private void createVisual(double x, double y) {
        visual = new Group();
        visual.setTranslateX(x);
        visual.setTranslateY(y);
        Rectangle pole = new Rectangle(-1.5, 20, 3, 22);
        pole.setFill(Color.rgb(70, 70, 75));
        pole.setArcWidth(1);
        pole.setArcHeight(1);
        visual.getChildren().add(pole);
        Rectangle poleBase = new Rectangle(-4, 40, 8, 3);
        poleBase.setFill(Color.rgb(60, 60, 65));
        poleBase.setArcWidth(2);
        poleBase.setArcHeight(2);
        visual.getChildren().add(poleBase);
        Rectangle bg = new Rectangle(-10, -28, 20, 52);
        bg.setFill(Color.rgb(25, 25, 30));
        bg.setArcWidth(6);
        bg.setArcHeight(6);
        bg.setStroke(Color.rgb(55, 55, 60));
        bg.setStrokeWidth(1.2);
        DropShadow shadow = new DropShadow();
        shadow.setRadius(4);
        shadow.setColor(Color.rgb(0, 0, 0, 0.5));
        bg.setEffect(shadow);
        visual.getChildren().add(bg);
        Rectangle visor = new Rectangle(-11, -30, 22, 5);
        visor.setFill(Color.rgb(35, 35, 40));
        visor.setArcWidth(3);
        visor.setArcHeight(3);
        visual.getChildren().add(visor);
        redCircle = new Circle(0, -16, 6);
        yellowCircle = new Circle(0, 0, 6);
        greenCircle = new Circle(0, 16, 6);
        Circle redRing = new Circle(0, -16, 7.5);
        redRing.setFill(Color.TRANSPARENT);
        redRing.setStroke(Color.rgb(50, 50, 55));
        redRing.setStrokeWidth(0.8);

        Circle yellowRing = new Circle(0, 0, 7.5);
        yellowRing.setFill(Color.TRANSPARENT);
        yellowRing.setStroke(Color.rgb(50, 50, 55));
        yellowRing.setStrokeWidth(0.8);

        Circle greenRing = new Circle(0, 16, 7.5);
        greenRing.setFill(Color.TRANSPARENT);
        greenRing.setStroke(Color.rgb(50, 50, 55));
        greenRing.setStrokeWidth(0.8);
        timerText = new Text("0");
        timerText.setFill(Color.WHITE);
        timerText.setFont(Font.font("Consolas", FontWeight.BOLD, 9));
        timerText.setX(-5);
        timerText.setY(33);

        visual.getChildren().addAll(redRing, yellowRing, greenRing,
                                     redCircle, yellowCircle, greenCircle, timerText);
        updateVisual();
    }

    public void setState(int state, double timeRemaining) {
        this.state = state;
        this.timeRemaining = timeRemaining;
        updateVisual();
    }

    public void setTimeRemaining(double time) {
        this.timeRemaining = time;
        timerText.setText(String.valueOf((int) Math.ceil(Math.max(0, time))));
    }

    private void updateVisual() {
        redCircle.setFill(Color.rgb(50, 0, 0));
        yellowCircle.setFill(Color.rgb(50, 50, 0));
        greenCircle.setFill(Color.rgb(0, 50, 0));
        redCircle.setEffect(null);
        yellowCircle.setEffect(null);
        greenCircle.setEffect(null);
        switch (state) {
            case RED:
                redCircle.setFill(Color.rgb(255, 20, 20));
                redCircle.setEffect(new Glow(0.6));
                break;
            case YELLOW:
                yellowCircle.setFill(Color.rgb(255, 220, 20));
                yellowCircle.setEffect(new Glow(0.6));
                break;
            case GREEN:
                greenCircle.setFill(Color.rgb(20, 255, 20));
                greenCircle.setEffect(new Glow(0.6));
                break;
        }
        timerText.setText(String.valueOf((int) Math.ceil(Math.max(0, timeRemaining))));
    }
    public int getState() { return state; }
    public double getTimeRemaining() { return timeRemaining; }
    public Group getVisual() { return visual; }
}
