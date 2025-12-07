package view;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class WaterCanvas extends Canvas {

    private double progress = 1.0;     // 1.0 ~ 0.0 (물 높이)
    private double waveOffset = 0;     // 파도 시간 offset
    private Color waterColor = Color.web("#3fa9f5");

    private static class Bubble {
        double x, y, r, speed;
        Bubble(double x, double y, double r, double speed) {
            this.x = x; this.y = y; this.r = r; this.speed = speed;
        }
    }
    private java.util.List<Bubble> bubbles = new java.util.ArrayList<>();

    public WaterCanvas(double width, double height) {
        super(width, height);

        for (int i = 0; i < 20; i++) {
            bubbles.add(new Bubble(
                    Math.random() * width,
                    height + Math.random() * height,
                    3 + Math.random() * 4,
                    0.5 + Math.random() * 1.5
            ));
        }

        // 60FPS animation
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                waveOffset += 0.04;
                drawWater();
            }
        };
        timer.start();
    }

    public void setProgress(double p) {
        this.progress = Math.max(0, Math.min(1, p));
    }

    public void setWaterColor(Color color) {
        this.waterColor = color;
    }

    private void drawWater() {
        GraphicsContext g = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        double inset = 15; // tighter margins for compact water box
        double rw = w - inset * 2;
        double rh = h - inset * 2;
        double rx = inset;
        double ry = inset;
        double arc = 30;

        // Clear
        g.clearRect(0, 0, w, h);

        // === Rounded-rectangle clipping (corner radius 30) ===
        g.save();
        g.beginPath();
        g.moveTo(rx + arc, ry);
        g.lineTo(rx + rw - arc, ry);
        g.quadraticCurveTo(rx + rw, ry, rx + rw, ry + arc);
        g.lineTo(rx + rw, ry + rh - arc);
        g.quadraticCurveTo(rx + rw, ry + rh, rx + rw - arc, ry + rh);
        g.lineTo(rx + arc, ry + rh);
        g.quadraticCurveTo(rx, ry + rh, rx, ry + rh - arc);
        g.lineTo(rx, ry + arc);
        g.quadraticCurveTo(rx, ry, rx + arc, ry);
        g.closePath();
        g.clip();

        // Water level
        double waterLevel = h * (1.0 - progress);

        // Draw water background
        g.setFill(waterColor);
        g.fillRect(0, waterLevel, w, h);

        // === Wave ===
        double waveHeight = 10;
        double waveLength = 45;

        g.setFill(waterColor);
        g.beginPath();
        g.moveTo(0, waterLevel);

        for (int x = 0; x <= w; x++) {
            double y = waterLevel + Math.sin((x / waveLength) + waveOffset) * waveHeight;
            g.lineTo(x, y);
        }

        g.lineTo(w, h);
        g.lineTo(0, h);
        g.closePath();
        g.fill();

        // === Bubbles ===
        g.setFill(Color.rgb(255, 255, 255, 0.35));

        for (Bubble b : bubbles) {
            g.fillOval(b.x, b.y, b.r, b.r);
            b.y -= b.speed;

            if (b.y < waterLevel + 10) {
                b.x = Math.random() * w;
                b.y = h + Math.random() * h;
                b.r = 3 + Math.random() * 4;
                b.speed = 0.5 + Math.random() * 1.5;
            }
        }

        g.restore();

        // Rounded-rectangle outline
        g.setStroke(Color.rgb(255, 255, 255, 0.25));
        g.setLineWidth(3);

        g.beginPath();
        g.moveTo(rx + arc, ry);
        g.lineTo(rx + rw - arc, ry);
        g.quadraticCurveTo(rx + rw, ry, rx + rw, ry + arc);
        g.lineTo(rx + rw, ry + rh - arc);
        g.quadraticCurveTo(rx + rw, ry + rh, rx + rw - arc, ry + rh);
        g.lineTo(rx + arc, ry + rh);
        g.quadraticCurveTo(rx, ry + rh, rx, ry + rh - arc);
        g.lineTo(rx, ry + arc);
        g.quadraticCurveTo(rx, ry, rx + arc, ry);
        g.closePath();
        g.stroke();
    }
}