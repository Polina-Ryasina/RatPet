package models;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import java.time.LocalTime;
import java.time.temporal.ChronoField;

public class Clock extends Pane {

    private final Canvas canvas;
    private AnimationTimer timer;
    private final double centerX;
    private final double centerY;
    private final double radius;

    public Clock(double width, double height) {

        setPrefSize(width, height);
        setMaxSize(width, height);

        canvas = new Canvas(width, height);
        getChildren().add(canvas);

        StackPane.setAlignment(canvas, Pos.CENTER);

        centerX = width / 2;
        centerY = height / 2;
        radius = Math.min(width, height) / 2 * 0.4;

        startClock();
    }

    private void startClock() {
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                drawClock();
            }
        };
        timer.start();
    }

    private void drawClock() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double outerRadius = radius * 1.3;

        gc.setFill(Color.rgb(70, 70, 70));
        gc.fillOval(centerX - outerRadius, centerY - outerRadius, outerRadius * 2, outerRadius * 2);

        gc.setFill(Color.rgb(240, 240, 240));
        gc.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

        drawHourMarks(gc);
        drawHands(gc);
    }

    private void drawHourMarks(GraphicsContext gc) {
        gc.setFill(Color.BLACK);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        for (int i = 0; i < 12; i++) {
            double angle = Math.toRadians(i * 30 - 90);
            double innerX = centerX + Math.cos(angle) * (radius * 0.85);
            double innerY = centerY + Math.sin(angle) * (radius * 0.85);
            double outerX = centerX + Math.cos(angle) * (radius * 0.95);
            double outerY = centerY + Math.sin(angle) * (radius * 0.95);

            gc.strokeLine(innerX, innerY, outerX, outerY);
        }
    }

    private void drawHands(GraphicsContext gc) {
        LocalTime now = LocalTime.now();
        double hours = now.getHour() % 12 + now.getMinute() / 60.0;
        double minutes = now.getMinute() + now.getSecond() / 60.0;
        double seconds = now.getSecond();

        gc.setStroke(Color.RED);
        gc.setLineWidth(1);
        drawHand(gc, seconds / 60.0 * 360, radius * 0.85);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(3);
        drawHand(gc, minutes / 60.0 * 360, radius * 0.75);

        gc.setStroke(Color.DARKBLUE);
        gc.setLineWidth(4);
        drawHand(gc, hours / 12.0 * 360, radius * 0.5);

        gc.setFill(Color.GRAY);
        gc.fillOval(centerX - 6, centerY - 6, 12, 12);
    }

    private void drawHand(GraphicsContext gc, double angleDeg, double length) {
        angleDeg = angleDeg - 90;
        double angleRad = Math.toRadians(angleDeg);

        double handX = centerX + Math.cos(angleRad) * length;
        double handY = centerY + Math.sin(angleRad) * length;

        gc.strokeLine(centerX, centerY, handX, handY);
    }

}
