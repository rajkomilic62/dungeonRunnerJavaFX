package org.example.dungeonrunner;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

public class Key3D extends Group {
    private final double cellX;
    private final double cellY;
    private double time = 0;
    private boolean collected = false;

    private Translate translate;
    private Rotate rotateY;

    public Key3D(double cellX, double cellY) {
        this.cellX = cellX;
        this.cellY = cellY;

        PhongMaterial goldMaterial = new PhongMaterial();
        goldMaterial.setDiffuseColor(Color.GOLD);
        goldMaterial.setSpecularColor(Color.WHITE);


        double unit = Constants.CELL_SIZE / 10.0;

        Box top = new Box(unit * 3.0, unit * 0.6, unit * 0.6);
        top.setTranslateY(-unit * 1.5);
        Box leftSide = new Box(unit * 0.6, unit * 3.0, unit * 0.6);
        leftSide.setTranslateX(-unit * 1.2);
        Box rightSide = new Box(unit * 0.6, unit * 3.0, unit * 0.6);
        rightSide.setTranslateX(unit * 1.2);

        Box shaft = new Box(unit * 0.6, unit * 4.0, unit * 0.6);
        shaft.setTranslateY(unit * 1.5);
        Box tooth1 = new Box(unit * 1.2, unit * 0.6, unit * 0.6);
        tooth1.setTranslateX(unit * 0.6);
        tooth1.setTranslateY(unit * 2.5);
        Box tooth2 = new Box(unit * 1.2, unit * 0.6, unit * 0.6);
        tooth2.setTranslateX(unit * 0.6);
        tooth2.setTranslateY(unit * 1.3);

        top.setMaterial(goldMaterial);
        leftSide.setMaterial(goldMaterial);
        rightSide.setMaterial(goldMaterial);
        shaft.setMaterial(goldMaterial);
        tooth1.setMaterial(goldMaterial);
        tooth2.setMaterial(goldMaterial);

        this.getChildren().addAll(top, leftSide, rightSide, shaft, tooth1, tooth2);

        this.translate = new Translate(
                cellX * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0,
                0,
                cellY * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0
        );
        this.rotateY = new Rotate(0, Rotate.Y_AXIS);
        this.getTransforms().addAll(translate, rotateY);
    }

    public void update(double deltaTime) {
        if (collected) return;
        time += deltaTime;

        rotateY.setAngle(time * 90.0);

        double offsetY = Math.sin(time * 3.0) * (Constants.CELL_SIZE * 0.1);
        translate.setY(offsetY);
    }

    public double getCellX() { return cellX; }
    public double getCellY() { return cellY; }
    public boolean isCollected() { return collected; }
    public void collect() {
        this.collected = true;
        this.setVisible(false);
    }
}
