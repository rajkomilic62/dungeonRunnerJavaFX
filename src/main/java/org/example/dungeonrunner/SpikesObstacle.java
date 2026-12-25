package org.example.dungeonrunner;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;
import javafx.scene.transform.Translate;

public class SpikesObstacle extends Group {
    private final double worldX;
    private final double worldZ;
    private double time = 0;
    private Translate translate;
    private double currentY = 0;
    private boolean active = false;


    private final double floorY = Constants.WALL_HEIGHT*0.5;

    public SpikesObstacle(double cellX, double cellY) {
        this.worldX = cellX * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0;
        this.worldZ = cellY * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0;

        PhongMaterial spikeMaterial = new PhongMaterial();
        spikeMaterial.setDiffuseColor(Color.rgb(100, 105, 110));
        spikeMaterial.setSpecularColor(Color.WHITE);


        double d = Constants.CELL_SIZE * 0.22;
        double[] offsetsX = {-d, d, -d, d};
        double[] offsetsZ = {-d, -d, d, d};

        for (int i = 0; i < 4; i++) {
            TriangleMesh mesh = new TriangleMesh();

            float h = (float) (Constants.WALL_HEIGHT * 0.4); // Visina šiljka
            float r = (float) (Constants.CELL_SIZE * 0.08); // Širina baze (uske piramide)


            mesh.getPoints().addAll(
                    0,  -h,  0,    // Vrh šiljka (indeks 0)
                    -r,   0, -r,    // Baza napred-levo (indeks 1)
                    r,   0, -r,    // Baza napred-desno (indeks 2)
                    r,   0,  r,    // Baza nazad-desno (indeks 3)
                    -r,   0,  r     // Baza nazad-levo (indeks 4)
            );


            mesh.getTexCoords().addAll(
                    0.5f, 0.0f,
                    0.0f, 1.0f,
                    1.0f, 1.0f,
                    0.0f, 0.0f,
                    1.0f, 0.0f
            );


            mesh.getFaces().addAll(
                    0,0,  1,1,  2,2, // Prednja strana
                    0,0,  2,1,  3,2, // Desna strana
                    0,0,  3,1,  4,2, // Zadnja strana
                    0,0,  4,1,  1,2, // Leva strana
                    1,1,  3,2,  2,3, // Donja strana deo 1
                    1,1,  4,2,  3,3  // Donja strana deo 2
            );

            MeshView spike = new MeshView(mesh);
            spike.setMaterial(spikeMaterial);
            spike.setTranslateX(offsetsX[i]);
            spike.setTranslateZ(offsetsZ[i]);
            this.getChildren().add(spike);
        }


        this.translate = new Translate(worldX, floorY, worldZ);
        this.getTransforms().add(translate);
    }


    public void update(double deltaTime) {
        time += deltaTime;


        double cycleDuration = 6.0;
        double mod = time % cycleDuration;


        double maxHeight = -Constants.WALL_HEIGHT * 0.5;

        if (mod < 2.0) {

            currentY = 0;
            active = false;
        } else if (mod < 3.0) {

            double t = mod - 2.0;
            currentY = t * (-maxHeight);
            active = true;
        } else if (mod < 4.0) {

            currentY = -maxHeight;
            active = true;
        } else {

            double t = mod - 4.0;
            currentY = (1.0 - t) * (-maxHeight);


            active = currentY > (-maxHeight * 0.25);
        }


        translate.setY(floorY + currentY);
    }

    public boolean checkCollision(double pX, double pY) {

        if (!active) return false;

        double playerWorldX = pX * Constants.CELL_SIZE;
        double playerWorldZ = pY * Constants.CELL_SIZE;

        double dx = playerWorldX - worldX;
        double dz = playerWorldZ - worldZ;
        double dist = Math.sqrt(dx * dx + dz * dz);


        return dist < (Constants.PLAYER_RADIUS * Constants.CELL_SIZE + (Constants.CELL_SIZE * 0.15));
    }
}
