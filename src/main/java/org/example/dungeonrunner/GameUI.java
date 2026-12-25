package org.example.dungeonrunner;

import javafx.scene.layout.Pane;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class GameUI extends Pane {
    private final Canvas minimapCanvas;
    private final Text timeText;
    private final Group heartsGroup;
    private final Text messageText;

    public GameUI() {
        this.setPickOnBounds(false);


        timeText = new Text("Vreme: 0s");
        timeText.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        timeText.setFill(Color.WHITE);
        timeText.setX(Constants.SCREEN_WIDTH - 150);
        timeText.setY(35);


        heartsGroup = new Group();
        updateLives(3);


        minimapCanvas = new Canvas(160, 160);
        minimapCanvas.setTranslateX(Constants.SCREEN_WIDTH - 180);
        minimapCanvas.setTranslateY(Constants.SCREEN_HEIGHT - 180);
        minimapCanvas.setOpacity(0.7);


        messageText = new Text("");
        messageText.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        messageText.setX(Constants.SCREEN_WIDTH / 2.0 - 120);
        messageText.setY(Constants.SCREEN_HEIGHT / 2.0);
        messageText.setVisible(false);

        this.getChildren().addAll(timeText, heartsGroup, minimapCanvas, messageText);
    }

    public void updateLives(int lives) {
        heartsGroup.getChildren().clear();
        StringBuilder hpText = new StringBuilder("Životi: ");
        for (int i = 0; i < 3; i++) {
            if (i < lives) {
                hpText.append("[♥] ");
            } else {
                hpText.append("[ ] ");
            }
        }
        Text hp = new Text(15, 35, hpText.toString());
        hp.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        hp.setFill(Color.RED);
        heartsGroup.getChildren().add(hp);
    }

    public void updateTime(double seconds) {
        timeText.setText(String.format("Vreme: %.1fs", seconds));
    }

    public void showGameOver(boolean won) {
        if (won) {
            messageText.setText("Pobegli ste!");
            messageText.setFill(Color.GREEN);
        } else {
            messageText.setText("Izgubili ste!");
            messageText.setFill(Color.RED);
        }
        messageText.setVisible(true);
    }

    public void drawMinimap(DungeonMap map, Player player, Key3D key, boolean hasKey) {
        GraphicsContext gc = minimapCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, 160, 160);

        int cols = map.getCols();
        int rows = map.getRows();
        double cellW = 160.0 / cols;
        double cellH = 160.0 / rows;

        gc.setFill(Color.rgb(35, 35, 35, 0.8));
        gc.fillRect(0, 0, 160, 160);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int tile = map.get(c, r);
                if (tile == Constants.WALL || tile == Constants.OCTA) {
                    gc.setFill(Color.GRAY);
                    gc.fillRect(c * cellW, r * cellH, cellW - 1, cellH - 1);
                } else if (tile == Constants.EXIT && hasKey) {
                    gc.setFill(Color.GREEN);
                    gc.fillRect(c * cellW, r * cellH, cellW - 1, cellH - 1);
                } else {
                    gc.setFill(Color.BLACK);
                    gc.fillRect(c * cellW, r * cellH, cellW - 1, cellH - 1);
                }
            }
        }

        if (!hasKey && key != null) {
            gc.setFill(Color.GOLD);
            gc.fillOval(key.getCellX() * cellW + cellW/4, key.getCellY() * cellH + cellH/4, cellW/2, cellH/2);
        }

        double px = player.getPositionX() * cellW;
        double py = player.getPositionY() * cellH;
        gc.setFill(Color.WHITE);
        gc.fillOval(px - cellW/4, py - cellH/4, cellW/2, cellH/2);

        double dx = player.getDirectionX() * (cellW * 0.8);
        double dy = player.getDirectionY() * (cellH * 0.8);
        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(2);
        gc.strokeLine(px, py, px + dx, py + dy);
    }
}