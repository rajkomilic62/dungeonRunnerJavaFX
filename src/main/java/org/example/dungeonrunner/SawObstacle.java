package org.example.dungeonrunner;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;

public class SawObstacle extends Group {
    private final double centerX;
    private final double centerZ;
    private final int gridX;
    private final int gridZ;
    private final boolean isVertical;

    private double time = 0;
    private boolean active = false;

    private final Group blade1Group = new Group();
    private final Translate translate1 = new Translate();
    private final Rotate spin1 = new Rotate();

    private final Group blade2Group = new Group();
    private final Translate translate2 = new Translate();
    private final Rotate spin2 = new Rotate();


    private final double diameter = Constants.CELL_SIZE * 0.65;
    private final double thickness = Constants.SLAB_THICKNESS;
    private final double maxExtension = Constants.CELL_SIZE * 0.65;

    public SawObstacle(int cellX, int cellY, boolean isVertical) {
        this.gridX = cellX;
        this.gridZ = cellY;
        this.isVertical = isVertical;


        this.centerX = cellX * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0;
        this.centerZ = cellY * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0;

        PhongMaterial ironMaterial = new PhongMaterial();
        ironMaterial.setDiffuseColor(Color.rgb(140, 130, 120));
        ironMaterial.setSpecularColor(Color.WHITE);

        for (int i = 0; i < 4; i++) {
            Box part1;
            Box part2;

            if (isVertical) {
                part1 = new Box(thickness, diameter, diameter);
                part2 = new Box(thickness, diameter, diameter);

                Rotate r = new Rotate(i * 45, Rotate.X_AXIS);
                part1.getTransforms().add(r);
                part2.getTransforms().add(r);
            } else {
                part1 = new Box(diameter, diameter, thickness);
                part2 = new Box(diameter, diameter, thickness);

                Rotate r = new Rotate(i * 45, Rotate.Z_AXIS);
                part1.getTransforms().add(r);
                part2.getTransforms().add(r);
            }

            part1.setMaterial(ironMaterial);
            part2.setMaterial(ironMaterial);

            blade1Group.getChildren().add(part1);
            blade2Group.getChildren().add(part2);
        }

        if (isVertical) {
            spin1.setAxis(Rotate.X_AXIS);
            spin2.setAxis(Rotate.X_AXIS);
        } else {
            spin1.setAxis(Rotate.Z_AXIS);
            spin2.setAxis(Rotate.Z_AXIS);
        }

        blade1Group.getTransforms().addAll(translate1, spin1);
        blade2Group.getTransforms().addAll(translate2, spin2);

        this.getChildren().addAll(blade1Group, blade2Group);
    }

    public void update(double deltaTime) {
        time += deltaTime;

        spin1.setAngle(time * 350.0);
        spin2.setAngle(-time * 350.0);

        double cycle = (Math.sin(time * 2.5) + 1.0) / 2.0;
        double currentExtension = cycle * maxExtension;

        active = (cycle > 0.4);

        double posY = 0.2;

        if (isVertical) {
            double topWallZ = centerZ - Constants.CELL_SIZE;
            double bottomWallZ = centerZ + Constants.CELL_SIZE;

            translate1.setX(centerX);
            translate1.setY(posY);
            translate1.setZ(topWallZ + currentExtension);

            translate2.setX(centerX);
            translate2.setY(posY);
            translate2.setZ(bottomWallZ - currentExtension);
        } else {
            double leftWallX = centerX - Constants.CELL_SIZE;
            double rightWallX = centerX + Constants.CELL_SIZE;

            translate1.setX(leftWallX + currentExtension);
            translate1.setY(posY);
            translate1.setZ(centerZ);

            translate2.setX(rightWallX - currentExtension);
            translate2.setY(posY);
            translate2.setZ(centerZ);
        }
    }

    public boolean checkCollision(double pX, double pY) {
        if (!active) return false;

        int playerGridX = (int) pX;
        int playerGridY = (int) pY;

        if (playerGridX != this.gridX || playerGridY != this.gridZ) {
            return false;
        }


        double playerWorldX = pX * Constants.CELL_SIZE;
        double playerWorldZ = pY * Constants.CELL_SIZE;

        double dx1 = playerWorldX - translate1.getX();
        double dz1 = playerWorldZ - translate1.getZ();
        double dist1 = Math.sqrt(dx1 * dx1 + dz1 * dz1);

        double dx2 = playerWorldX - translate2.getX();
        double dz2 = playerWorldZ - translate2.getZ();
        double dist2 = Math.sqrt(dx2 * dx2 + dz2 * dz2);

        double playerWorldRadius = Constants.PLAYER_RADIUS * Constants.CELL_SIZE;
        double bladeRadius = diameter / 2.0;
        double collisionRadius = playerWorldRadius + bladeRadius;

        return (dist1 < collisionRadius) || (dist2 < collisionRadius);
    }
}