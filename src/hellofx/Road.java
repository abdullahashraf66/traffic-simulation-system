package hellofx;

import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Polygon;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import java.util.ArrayList;
import java.util.List;

public class Road {

    public static final double PANE_WIDTH = 960;
    public static final double PANE_HEIGHT = 730;
    public static final double ROAD_WIDTH = 180;
    public static final double LANE_WIDTH = 30;
    public static final int LANES_PER_DIRECTION = 3;

    public static final double H_CENTER_Y = 365;
    public static final double H_ROAD_TOP = 275;
    public static final double H_ROAD_BOTTOM = 455;

    public static final double I1_X = 280;
    public static final double I2_X = 680;

    public static final double V1_LEFT = 190;
    public static final double V1_RIGHT = 370;
    public static final double V2_LEFT = 590;
    public static final double V2_RIGHT = 770;

    public static final double FOOTPATH_WIDTH = 22;
    public static final double CROSSWALK_WIDTH = 24;


    public static double getHorizontalLaneY(int direction, int lane) {
        if (direction == Vehicle.LEFT) {
            return H_ROAD_TOP + lane * LANE_WIDTH + LANE_WIDTH / 2;
        } else {
            return H_CENTER_Y + lane * LANE_WIDTH + LANE_WIDTH / 2;
        }
    }

    public static double getVerticalLaneX(int direction, int lane, int intId) {
        double roadLeft = (intId == 1) ? V1_LEFT : V2_LEFT;
        double center = (intId == 1) ? I1_X : I2_X;
        if (direction == Vehicle.DOWN) {
            return roadLeft + lane * LANE_WIDTH + LANE_WIDTH / 2;
        } else {
            return center + lane * LANE_WIDTH + LANE_WIDTH / 2;
        }
    }


    private static final Color[] DAY_BLDG = {
        Color.rgb(230, 215, 190), Color.rgb(215, 198, 178),
        Color.rgb(195, 210, 225), Color.rgb(225, 195, 168),
        Color.rgb(205, 218, 205), Color.rgb(190, 178, 165),
        Color.rgb(235, 222, 200), Color.rgb(185, 200, 215)
    };
    private static final Color[] NIGHT_BLDG = {
        Color.rgb(38, 34, 30), Color.rgb(34, 30, 28),
        Color.rgb(30, 32, 36), Color.rgb(36, 30, 26),
        Color.rgb(32, 34, 32), Color.rgb(30, 28, 26),
        Color.rgb(40, 36, 32), Color.rgb(28, 30, 34)
    };



    public void drawCity(Pane pane, boolean night) {
        pane.getChildren().clear();


        Color grass = night ? Color.rgb(10, 20, 10) : Color.rgb(58, 148, 42);
        pane.getChildren().add(rect(0, 0, PANE_WIDTH, PANE_HEIGHT, grass));


        drawFootpaths(pane, night);


        drawRoads(pane, night);


        drawRoadEdgeLines(pane);


        drawLaneMarkings(pane);


        drawDividers(pane);


        drawStopLines(pane);


        drawCrosswalks(pane);


        drawBuildings(pane, night);


        drawTrees(pane, night);


        drawStreetLights(pane, night);


        drawBushes(pane, night);
    }


    private void drawFootpaths(Pane pane, boolean night) {
        Color fpColor = night ? Color.rgb(50, 48, 44) : Color.rgb(210, 200, 185);
        Color curbColor = night ? Color.rgb(35, 33, 30) : Color.rgb(165, 155, 140);


        pane.getChildren().add(rect(0, H_ROAD_TOP - FOOTPATH_WIDTH, PANE_WIDTH, FOOTPATH_WIDTH, fpColor));
        pane.getChildren().add(rect(0, H_ROAD_TOP - 2, PANE_WIDTH, 2, curbColor));


        pane.getChildren().add(rect(0, H_ROAD_BOTTOM, PANE_WIDTH, FOOTPATH_WIDTH, fpColor));
        pane.getChildren().add(rect(0, H_ROAD_BOTTOM, PANE_WIDTH, 2, curbColor));


        double[][] vPaths = {{V1_LEFT, V1_RIGHT}, {V2_LEFT, V2_RIGHT}};
        for (double[] vp : vPaths) {
            pane.getChildren().add(rect(vp[0] - FOOTPATH_WIDTH, 0, FOOTPATH_WIDTH, PANE_HEIGHT, fpColor));
            pane.getChildren().add(rect(vp[0] - 2, 0, 2, PANE_HEIGHT, curbColor));
            pane.getChildren().add(rect(vp[1], 0, FOOTPATH_WIDTH, PANE_HEIGHT, fpColor));
            pane.getChildren().add(rect(vp[1], 0, 2, PANE_HEIGHT, curbColor));
        }
    }

    private void drawRoads(Pane pane, boolean night) {
        Color road = night ? Color.rgb(40, 40, 44) : Color.rgb(62, 62, 68);
        Color intColor = night ? Color.rgb(44, 44, 48) : Color.rgb(70, 70, 75);
        pane.getChildren().add(rect(0, H_ROAD_TOP, PANE_WIDTH, ROAD_WIDTH, road));
        pane.getChildren().add(rect(V1_LEFT, 0, ROAD_WIDTH, PANE_HEIGHT, road));
        pane.getChildren().add(rect(V2_LEFT, 0, ROAD_WIDTH, PANE_HEIGHT, road));
        pane.getChildren().add(rect(V1_LEFT, H_ROAD_TOP, ROAD_WIDTH, ROAD_WIDTH, intColor));
        pane.getChildren().add(rect(V2_LEFT, H_ROAD_TOP, ROAD_WIDTH, ROAD_WIDTH, intColor));
    }

    private void drawRoadEdgeLines(Pane pane) {
        Color edge = Color.rgb(180, 180, 180);
        double w = 1.5;


        addLine(pane, 0, H_ROAD_TOP, PANE_WIDTH, H_ROAD_TOP, edge, w);
        addLine(pane, 0, H_ROAD_BOTTOM, PANE_WIDTH, H_ROAD_BOTTOM, edge, w);


        addLine(pane, V1_LEFT, 0, V1_LEFT, H_ROAD_TOP, edge, w);
        addLine(pane, V1_LEFT, H_ROAD_BOTTOM, V1_LEFT, PANE_HEIGHT, edge, w);
        addLine(pane, V1_RIGHT, 0, V1_RIGHT, H_ROAD_TOP, edge, w);
        addLine(pane, V1_RIGHT, H_ROAD_BOTTOM, V1_RIGHT, PANE_HEIGHT, edge, w);


        addLine(pane, V2_LEFT, 0, V2_LEFT, H_ROAD_TOP, edge, w);
        addLine(pane, V2_LEFT, H_ROAD_BOTTOM, V2_LEFT, PANE_HEIGHT, edge, w);
        addLine(pane, V2_RIGHT, 0, V2_RIGHT, H_ROAD_TOP, edge, w);
        addLine(pane, V2_RIGHT, H_ROAD_BOTTOM, V2_RIGHT, PANE_HEIGHT, edge, w);
    }

    private void drawLaneMarkings(Pane pane) {
        Color mark = Color.rgb(210, 210, 210);
        double dash = 22, gap = 16;


        double[] hY = {
            H_ROAD_TOP + LANE_WIDTH, H_ROAD_TOP + 2 * LANE_WIDTH,
            H_CENTER_Y + LANE_WIDTH, H_CENTER_Y + 2 * LANE_WIDTH
        };
        for (double y : hY) {
            dashedLine(pane, 0, y, V1_LEFT, y, mark, dash, gap);
            dashedLine(pane, V1_RIGHT, y, V2_LEFT, y, mark, dash, gap);
            dashedLine(pane, V2_RIGHT, y, PANE_WIDTH, y, mark, dash, gap);
        }


        double[] v1X = {
            V1_LEFT + LANE_WIDTH, V1_LEFT + 2 * LANE_WIDTH,
            I1_X + LANE_WIDTH, I1_X + 2 * LANE_WIDTH
        };
        for (double x : v1X) {
            dashedLine(pane, x, 0, x, H_ROAD_TOP, mark, dash, gap);
            dashedLine(pane, x, H_ROAD_BOTTOM, x, PANE_HEIGHT, mark, dash, gap);
        }


        double[] v2X = {
            V2_LEFT + LANE_WIDTH, V2_LEFT + 2 * LANE_WIDTH,
            I2_X + LANE_WIDTH, I2_X + 2 * LANE_WIDTH
        };
        for (double x : v2X) {
            dashedLine(pane, x, 0, x, H_ROAD_TOP, mark, dash, gap);
            dashedLine(pane, x, H_ROAD_BOTTOM, x, PANE_HEIGHT, mark, dash, gap);
        }
    }

    private void drawDividers(Pane pane) {
        Color medianTop = Color.rgb(160, 160, 155);
        Color medianSide = Color.rgb(100, 100, 95);
        Color medianShadow = Color.rgb(40, 40, 42);
        Color yellow = Color.rgb(245, 195, 0);
        double mw = 8;


        double[][] hSegs = {{0, V1_LEFT}, {V1_RIGHT, V2_LEFT}, {V2_RIGHT, PANE_WIDTH}};
        for (double[] s : hSegs) {
            double len = s[1] - s[0];

            pane.getChildren().add(rect(s[0], H_CENTER_Y + mw/2, len, 2, medianShadow));

            pane.getChildren().add(rect(s[0], H_CENTER_Y + mw/2 - 2, len, 2, medianSide));

            pane.getChildren().add(rect(s[0], H_CENTER_Y - mw/2, len, mw, medianTop));

            addLine(pane, s[0], H_CENTER_Y - mw/2 + 1, s[1], H_CENTER_Y - mw/2 + 1, yellow, 1.5);
            addLine(pane, s[0], H_CENTER_Y + mw/2 - 1, s[1], H_CENTER_Y + mw/2 - 1, yellow, 1.5);

            for (double rx = s[0] + 15; rx < s[1] - 5; rx += 30) {
                Circle ref = new Circle(rx, H_CENTER_Y, 1.5, Color.rgb(255, 220, 50, 0.8));
                pane.getChildren().add(ref);
            }
        }


        double[][] v1Segs = {{0, H_ROAD_TOP}, {H_ROAD_BOTTOM, PANE_HEIGHT}};
        for (double[] s : v1Segs) {
            double len = s[1] - s[0];
            pane.getChildren().add(rect(I1_X + mw/2, s[0], 2, len, medianShadow));
            pane.getChildren().add(rect(I1_X + mw/2 - 2, s[0], 2, len, medianSide));
            pane.getChildren().add(rect(I1_X - mw/2, s[0], mw, len, medianTop));
            addLine(pane, I1_X - mw/2 + 1, s[0], I1_X - mw/2 + 1, s[1], yellow, 1.5);
            addLine(pane, I1_X + mw/2 - 1, s[0], I1_X + mw/2 - 1, s[1], yellow, 1.5);
            for (double ry = s[0] + 15; ry < s[1] - 5; ry += 30) {
                pane.getChildren().add(new Circle(I1_X, ry, 1.5, Color.rgb(255, 220, 50, 0.8)));
            }
        }


        for (double[] s : v1Segs) {
            double len = s[1] - s[0];
            pane.getChildren().add(rect(I2_X + mw/2, s[0], 2, len, medianShadow));
            pane.getChildren().add(rect(I2_X + mw/2 - 2, s[0], 2, len, medianSide));
            pane.getChildren().add(rect(I2_X - mw/2, s[0], mw, len, medianTop));
            addLine(pane, I2_X - mw/2 + 1, s[0], I2_X - mw/2 + 1, s[1], yellow, 1.5);
            addLine(pane, I2_X + mw/2 - 1, s[0], I2_X + mw/2 - 1, s[1], yellow, 1.5);
            for (double ry = s[0] + 15; ry < s[1] - 5; ry += 30) {
                pane.getChildren().add(new Circle(I2_X, ry, 1.5, Color.rgb(255, 220, 50, 0.8)));
            }
        }
    }


    private void drawStopLines(Pane pane) {
        Color white = Color.rgb(230, 230, 230);
        double thickness = 3;
        double cw = CROSSWALK_WIDTH;

        pane.getChildren().add(rect(V1_LEFT - cw - thickness, H_CENTER_Y, thickness, ROAD_WIDTH / 2, white));
        pane.getChildren().add(rect(V1_RIGHT + cw, H_ROAD_TOP, thickness, ROAD_WIDTH / 2, white));
        pane.getChildren().add(rect(V1_LEFT, H_ROAD_TOP - cw - thickness, ROAD_WIDTH / 2, thickness, white));
        pane.getChildren().add(rect(I1_X, H_ROAD_BOTTOM + cw, ROAD_WIDTH / 2, thickness, white));


        pane.getChildren().add(rect(V2_LEFT - cw - thickness, H_CENTER_Y, thickness, ROAD_WIDTH / 2, white));
        pane.getChildren().add(rect(V2_RIGHT + cw, H_ROAD_TOP, thickness, ROAD_WIDTH / 2, white));
        pane.getChildren().add(rect(V2_LEFT, H_ROAD_TOP - cw - thickness, ROAD_WIDTH / 2, thickness, white));
        pane.getChildren().add(rect(I2_X, H_ROAD_BOTTOM + cw, ROAD_WIDTH / 2, thickness, white));
    }

    private void drawCrosswalks(Pane pane) {
        Color cwColor = Color.rgb(235, 235, 235);
        double cw = CROSSWALK_WIDTH;


        zebraStripes(pane, V1_LEFT, H_ROAD_TOP - cw, V1_RIGHT, H_ROAD_TOP, cwColor, true);
        zebraStripes(pane, V1_LEFT, H_ROAD_BOTTOM, V1_RIGHT, H_ROAD_BOTTOM + cw, cwColor, true);
        zebraStripes(pane, V1_LEFT - cw, H_ROAD_TOP, V1_LEFT, H_ROAD_BOTTOM, cwColor, false);
        zebraStripes(pane, V1_RIGHT, H_ROAD_TOP, V1_RIGHT + cw, H_ROAD_BOTTOM, cwColor, false);


        zebraStripes(pane, V2_LEFT, H_ROAD_TOP - cw, V2_RIGHT, H_ROAD_TOP, cwColor, true);
        zebraStripes(pane, V2_LEFT, H_ROAD_BOTTOM, V2_RIGHT, H_ROAD_BOTTOM + cw, cwColor, true);
        zebraStripes(pane, V2_LEFT - cw, H_ROAD_TOP, V2_LEFT, H_ROAD_BOTTOM, cwColor, false);
        zebraStripes(pane, V2_RIGHT, H_ROAD_TOP, V2_RIGHT + cw, H_ROAD_BOTTOM, cwColor, false);
    }

    private void drawBuildings(Pane pane, boolean night) {
        double pad = FOOTPATH_WIDTH + 4;
        Color[] cols = night ? NIGHT_BLDG : DAY_BLDG;

        double[][] blocks = {
            {4, 4, V1_LEFT - pad, H_ROAD_TOP - pad},
            {V1_RIGHT + pad, 4, V2_LEFT - pad, H_ROAD_TOP - pad},
            {V2_RIGHT + pad, 4, PANE_WIDTH - 4, H_ROAD_TOP - pad},
            {4, H_ROAD_BOTTOM + pad, V1_LEFT - pad, PANE_HEIGHT - 4},
            {V1_RIGHT + pad, H_ROAD_BOTTOM + pad, V2_LEFT - pad, PANE_HEIGHT - 4},
            {V2_RIGHT + pad, H_ROAD_BOTTOM + pad, PANE_WIDTH - 4, PANE_HEIGHT - 4}
        };
        boolean[] isTop = {true, true, true, false, false, false};

        for (int b = 0; b < blocks.length; b++) {
            drawBuildingBlock(pane, blocks[b][0], blocks[b][1],
                              blocks[b][2], blocks[b][3], isTop[b], night, cols, b);
        }
    }

    private void drawBuildingBlock(Pane pane, double x1, double y1, double x2, double y2,
                                    boolean isTop, boolean night, Color[] cols, int seed) {
        double blockW = x2 - x1;
        double blockH = y2 - y1;
        if (blockW < 20 || blockH < 20) return;

        double bWidth = 44;
        int count = Math.max(1, (int) (blockW / bWidth));
        double actualW = blockW / count;
        double[] heightMult = {0.82, 1.0, 0.68, 0.95, 0.75, 1.0, 0.6, 0.9};
        Color[] awningColors = {Color.rgb(180,50,50), Color.rgb(50,120,50), Color.rgb(50,50,160), Color.rgb(180,120,30)};

        for (int i = 0; i < count; i++) {
            double bx = x1 + i * actualW + 1;
            double bw = actualW - 3;
            double bh = blockH * heightMult[(i + seed) % heightMult.length];
            double by = isTop ? y1 : (y2 - bh);
            Color baseColor = cols[(i + seed * 3) % cols.length];


            Rectangle shadow = new Rectangle(bx + 2, by + 2, bw, bh);
            shadow.setFill(Color.rgb(0, 0, 0, 0.15));
            pane.getChildren().add(shadow);


            Rectangle body = new Rectangle(bx, by, bw, bh);
            body.setFill(baseColor);
            body.setStroke(night ? baseColor.brighter() : baseColor.darker().darker());
            body.setStrokeWidth(0.8);
            pane.getChildren().add(body);


            Rectangle sidePanel = new Rectangle(bx, by, 3, bh);
            sidePanel.setFill(night ? baseColor.brighter() : baseColor.brighter().brighter());
            pane.getChildren().add(sidePanel);


            double roofH = 5;
            double roofY = isTop ? by : (by + bh - roofH);
            Rectangle roof = new Rectangle(bx - 1, roofY, bw + 2, roofH);
            roof.setFill(night ? Color.rgb(50,45,40) : Color.rgb(140, 130, 120));
            pane.getChildren().add(roof);


            if (bh < blockH * 0.95) {
                double rtY = isTop ? by : by + bh;
                if ((i + seed) % 3 == 0) {

                    Rectangle ac = new Rectangle(bx + bw/2 - 4, isTop ? by - 4 : rtY, 8, 4);
                    ac.setFill(night ? Color.rgb(40,40,42) : Color.rgb(170,170,175));
                    pane.getChildren().add(ac);
                }
                if ((i + seed) % 4 == 1) {

                    Rectangle ant = new Rectangle(bx + bw - 6, isTop ? by - 8 : rtY, 1, 8);
                    ant.setFill(Color.rgb(100,100,100));
                    pane.getChildren().add(ant);
                }
            }


            double gfH = Math.min(14, bh * 0.15);
            double gfY = isTop ? by + bh - gfH : by;
            Rectangle gf = new Rectangle(bx, gfY, bw, gfH);
            gf.setFill(night ? baseColor.darker().darker() : baseColor.darker());
            pane.getChildren().add(gf);


            double swW = bw * 0.6, swH = gfH - 4;
            Rectangle shopWin = new Rectangle(bx + 3, gfY + 2, swW, swH);
            shopWin.setFill(night ? Color.rgb(255, 210, 80, 0.6) : Color.rgb(160, 200, 230, 0.6));
            shopWin.setArcWidth(2); shopWin.setArcHeight(2);
            pane.getChildren().add(shopWin);


            Color awCol = awningColors[(i + seed) % awningColors.length];
            Polygon awning = new Polygon();
            double awY = gfY;
            awning.getPoints().addAll(bx + 0.0, awY, bx + bw, awY, bx + bw - 2, awY + 5, bx + 2.0, awY + 5);
            awning.setFill(night ? awCol.darker().darker() : awCol);
            pane.getChildren().add(awning);


            double doorW = 5, doorH = Math.min(10, gfH);
            double doorX = bx + bw - doorW - 3;
            double doorY = isTop ? by + bh - doorH : by;
            Rectangle door = new Rectangle(doorX, doorY, doorW, doorH);
            door.setFill(night ? Color.rgb(55, 45, 30) : Color.rgb(110, 80, 50));
            door.setArcWidth(2); door.setArcHeight(2);
            pane.getChildren().add(door);


            double winW = 4.5, winH = 5.5;
            double winGapX = 9, winGapY = 11;
            double winStartY = isTop ? by + roofH + 6 : by + gfH + 6;
            double winEndY = isTop ? gfY - 3 : by + bh - roofH - 3;

            for (double wy = winStartY; wy + winH < winEndY; wy += winGapY) {
                for (double wx = bx + 5; wx + winW < bx + bw - 3; wx += winGapX) {

                    Rectangle frame = new Rectangle(wx - 0.5, wy - 0.5, winW + 1, winH + 1);
                    frame.setFill(night ? Color.rgb(30,30,35) : Color.rgb(90,85,80));
                    pane.getChildren().add(frame);

                    Rectangle win = new Rectangle(wx, wy, winW, winH);
                    if (night) {
                        boolean lit = ((int)(wx * 7 + wy * 13 + seed) % 3) != 0;
                        win.setFill(lit ? Color.rgb(255, 215, 80, 0.8) : Color.rgb(12, 15, 22));
                    } else {
                        win.setFill(Color.rgb(140, 185, 225, 0.55));
                    }
                    pane.getChildren().add(win);
                }
            }
        }
    }

    private void drawTrees(Pane pane, boolean night) {
        Color trunk = night ? Color.rgb(40, 28, 15) : Color.rgb(85, 55, 25);
        Color trunkStroke = night ? Color.rgb(25, 18, 8) : Color.rgb(60, 38, 15);
        Color leaf1 = night ? Color.rgb(15, 45, 15) : Color.rgb(30, 110, 30);
        Color leaf2 = night ? Color.rgb(12, 38, 12) : Color.rgb(22, 90, 18);
        Color leaf3 = night ? Color.rgb(18, 52, 18) : Color.rgb(50, 140, 40);
        Color shadowCol = Color.rgb(0, 0, 0, 0.12);

        double[][] trees = {
            {50, 30}, {120, 26}, {80, 42},
            {430, 28}, {500, 24}, {550, 30},
            {810, 28}, {880, 32}, {930, 26},
            {50, 690}, {120, 685}, {80, 675},
            {430, 688}, {500, 692}, {550, 685},
            {810, 688}, {880, 692}, {930, 686},
            {80, 130}, {430, 130},
            {530, 130}, {870, 130},
            {80, 580}, {430, 580},
            {530, 580}, {870, 580}
        };

        for (double[] t : trees) {
            if (isOnRoadOrFootpath(t[0], t[1])) continue;


            Ellipse sh = new Ellipse(t[0] + 2, t[1] + 4, 10, 4);
            sh.setFill(shadowCol);
            pane.getChildren().add(sh);


            Rectangle tr = new Rectangle(t[0] - 2, t[1] - 4, 4, 10);
            tr.setFill(trunk);
            tr.setStroke(trunkStroke);
            tr.setStrokeWidth(0.8);
            tr.setArcWidth(2); tr.setArcHeight(2);
            pane.getChildren().add(tr);


            Circle base = new Circle(t[0], t[1] - 7, 10, leaf2);
            Circle left = new Circle(t[0] - 5, t[1] - 4, 7, leaf1);
            Circle right = new Circle(t[0] + 5, t[1] - 4, 7, leaf1);
            Circle top = new Circle(t[0], t[1] - 11, 7, leaf3);
            Circle highlight = new Circle(t[0] - 2, t[1] - 12, 4, night ? leaf3 : Color.rgb(70, 160, 55));

            base.setStroke(leaf2.darker()); base.setStrokeWidth(0.6);
            pane.getChildren().addAll(left, right, base, top, highlight);
        }
    }

    private void drawStreetLights(Pane pane, boolean night) {

        double[] hPos = {70, 150, 440, 520, 820, 900};
        for (double x : hPos) {
            if (isInsideIntersection(x, H_CENTER_Y)) continue;
            drawLamp(pane, x, H_CENTER_Y, night);
        }


        double[] vPos = {80, 180, 530, 630};
        for (double y : vPos) {
            if (!isInsideIntersection(I1_X, y))
                drawLamp(pane, I1_X, y, night);
            if (!isInsideIntersection(I2_X, y))
                drawLamp(pane, I2_X, y, night);
        }
    }

    private void drawLamp(Pane pane, double x, double y, boolean night) {

        pane.getChildren().add(rect(x - 1.5, y - 24, 3, 24, Color.rgb(90, 90, 90)));

        pane.getChildren().add(rect(x, y - 26, 10, 2, Color.rgb(90, 90, 90)));


        Circle bulb = new Circle(x + 10, y - 27, 4);
        if (night) {
            bulb.setFill(Color.rgb(255, 235, 130));
            bulb.setEffect(new Glow(0.9));
            Circle glow = new Circle(x + 10, y - 10, 30);
            glow.setFill(Color.rgb(255, 235, 130, 0.05));
            pane.getChildren().add(glow);
        } else {
            bulb.setFill(Color.rgb(195, 195, 180));
        }
        pane.getChildren().add(bulb);
    }

    private void drawBushes(Pane pane, boolean night) {
        Color c1 = night ? Color.rgb(14, 42, 14) : Color.rgb(35, 120, 25);
        Color c2 = night ? Color.rgb(10, 34, 10) : Color.rgb(25, 100, 18);
        Color c3 = night ? Color.rgb(18, 48, 18) : Color.rgb(50, 135, 35);
        Color[] flowerCols = {Color.rgb(230,100,120), Color.rgb(255,220,60), Color.rgb(220,180,240), Color.rgb(255,160,80)};

        double[] hBush = {40, 120, 460, 540, 840, 920};
        for (int bi = 0; bi < hBush.length; bi++) {
            double x = hBush[bi];
            if (isInsideIntersection(x, H_CENTER_Y)) continue;

            pane.getChildren().add(new Circle(x - 3, H_CENTER_Y, 5, c2));
            pane.getChildren().add(new Circle(x + 3, H_CENTER_Y, 5, c1));
            pane.getChildren().add(new Circle(x, H_CENTER_Y - 2, 4, c3));

            Color fc = flowerCols[bi % flowerCols.length];
            pane.getChildren().add(new Circle(x - 2, H_CENTER_Y - 3, 1.2, fc));
            pane.getChildren().add(new Circle(x + 3, H_CENTER_Y - 2, 1.2, fc));
        }

        double[] vBush = {120, 200, 560, 640};
        for (int bi = 0; bi < vBush.length; bi++) {
            double y = vBush[bi];
            Color fc = flowerCols[bi % flowerCols.length];
            if (!isInsideIntersection(I1_X, y)) {
                pane.getChildren().add(new Circle(I1_X - 3, y, 5, c2));
                pane.getChildren().add(new Circle(I1_X + 3, y, 5, c1));
                pane.getChildren().add(new Circle(I1_X, y - 2, 4, c3));
                pane.getChildren().add(new Circle(I1_X - 1, y - 3, 1.2, fc));
            }
            if (!isInsideIntersection(I2_X, y)) {
                pane.getChildren().add(new Circle(I2_X - 3, y, 5, c2));
                pane.getChildren().add(new Circle(I2_X + 3, y, 5, c1));
                pane.getChildren().add(new Circle(I2_X, y - 2, 4, c3));
                pane.getChildren().add(new Circle(I2_X + 2, y - 3, 1.2, fc));
            }
        }
    }


    private Rectangle rect(double x, double y, double w, double h, Color c) {
        Rectangle r = new Rectangle(x, y, w, h);
        r.setFill(c);
        return r;
    }

    private void addLine(Pane p, double x1, double y1, double x2, double y2,
                          Color c, double w) {
        Line l = new Line(x1, y1, x2, y2);
        l.setStroke(c);
        l.setStrokeWidth(w);
        p.getChildren().add(l);
    }

    private void dashedLine(Pane p, double x1, double y1, double x2, double y2,
                             Color c, double dash, double gap) {
        boolean horiz = (y1 == y2);
        double total = horiz ? Math.abs(x2 - x1) : Math.abs(y2 - y1);
        double pos = 0;
        while (pos < total) {
            double end = Math.min(pos + dash, total);
            Line l;
            if (horiz) {
                l = new Line(Math.min(x1, x2) + pos, y1, Math.min(x1, x2) + end, y2);
            } else {
                l = new Line(x1, Math.min(y1, y2) + pos, x2, Math.min(y1, y2) + end);
            }
            l.setStroke(c);
            l.setStrokeWidth(1.8);
            p.getChildren().add(l);
            pos += dash + gap;
        }
    }

    private void zebraStripes(Pane p, double x1, double y1, double x2, double y2,
                               Color c, boolean horiz) {
        double sw = 4, gap = 5;
        if (horiz) {
            for (double x = x1; x + sw < x2; x += sw + gap)
                p.getChildren().add(rect(x, y1, sw, y2 - y1, c));
        } else {
            for (double y = y1; y + sw < y2; y += sw + gap)
                p.getChildren().add(rect(x1, y, x2 - x1, sw, c));
        }
    }

    private boolean isInsideIntersection(double x, double y) {
        boolean inH = y >= H_ROAD_TOP && y <= H_ROAD_BOTTOM;
        boolean inV = (x >= V1_LEFT && x <= V1_RIGHT) || (x >= V2_LEFT && x <= V2_RIGHT);
        return inH && inV;
    }

    private boolean isOnRoadOrFootpath(double x, double y) {
        if (y >= H_ROAD_TOP - FOOTPATH_WIDTH && y <= H_ROAD_BOTTOM + FOOTPATH_WIDTH) return true;
        if (x >= V1_LEFT - FOOTPATH_WIDTH && x <= V1_RIGHT + FOOTPATH_WIDTH) return true;
        if (x >= V2_LEFT - FOOTPATH_WIDTH && x <= V2_RIGHT + FOOTPATH_WIDTH) return true;
        return false;
    }
}
