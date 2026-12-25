package org.example.dungeonrunner;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.AmbientLight;
import javafx.scene.Group;
import javafx.scene.PerspectiveCamera;
import javafx.scene.PointLight;
import javafx.scene.Scene;
import javafx.scene.SubScene;
import javafx.scene.SceneAntialiasing;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.Box;
import javafx.scene.image.Image;
import javafx.scene.shape.CullFace;
import javafx.scene.transform.Rotate;
import javafx.scene.transform.Translate;
import javafx.stage.Stage;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DungeonRunner extends Application {

    private DungeonMap map;
    private Player player;
    private Group world;
    private PerspectiveCamera camera;
    private Group cameraMount;
    private PointLight torch;
    private AnimationTimer timer;


    private Key3D key;
    private final List<SawObstacle> saws = new ArrayList<>();
    private final List<SpikesObstacle> spikes = new ArrayList<>();

    private GameUI gameUI;
    private int playerLives = 3;
    private double elapsedTime = 0.0;
    private long lastTime = 0;
    private boolean hasKey = false;

    private final double startPlayerX = Constants.PLAYER_START_X;
    private final double startPlayerY = Constants.PLAYER_START_Y;

    private Box exitVisualWall;

    private void buildDungeon() {
        Image brickTexture = new Image(
                Objects.requireNonNull(getClass().getResource("/bricks.jpg")).toExternalForm()
        );
        PhongMaterial wallMaterial = new PhongMaterial();
        wallMaterial.setDiffuseMap(brickTexture);

        PhongMaterial floorMaterial = new PhongMaterial();
        floorMaterial.setDiffuseColor(Color.rgb(60, 40, 20));

        PhongMaterial ceilingMaterial = new PhongMaterial();
        ceilingMaterial.setDiffuseColor(Color.rgb(25, 25, 45));

        this.map = new DungeonMap(Constants.MAP);

        int rows = this.map.getRows();
        int columns = this.map.getCols();
        double totalWidth = columns * Constants.CELL_SIZE;
        double totalDepth = rows * Constants.CELL_SIZE;


        Box floor = new Box(totalWidth, Constants.SLAB_THICKNESS, totalDepth);
        Translate floorTranslate = new Translate(
                totalWidth / 2.0,
                Constants.WALL_HEIGHT / 2.0 + Constants.SLAB_THICKNESS / 2.0,
                totalDepth / 2.0
        );
        floor.getTransforms().add(floorTranslate);
        floor.setMaterial(floorMaterial);


        Box ceiling = new Box(totalWidth, Constants.SLAB_THICKNESS, totalDepth);
        Translate ceilingTranslate = new Translate(
                totalWidth / 2.0,
                -Constants.WALL_HEIGHT / 2.0 - Constants.SLAB_THICKNESS / 2.0,
                totalDepth / 2.0
        );
        ceiling.getTransforms().add(ceilingTranslate);
        ceiling.setMaterial(ceilingMaterial);

        this.world.getChildren().addAll(floor, ceiling);


        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns; c++) {
                int tileType = this.map.get(c, r);
                Translate tileTranslate = new Translate(
                        c * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0,
                        0,
                        r * Constants.CELL_SIZE + Constants.CELL_SIZE / 2.0
                );

                switch (tileType) {
                    case Constants.WALL:
                        Box wall = new Box(Constants.CELL_SIZE, Constants.WALL_HEIGHT, Constants.CELL_SIZE);
                        wall.getTransforms().add(tileTranslate);
                        wall.setMaterial(wallMaterial);
                        this.world.getChildren().add(wall);
                        break;

                    case Constants.EXIT:
                        Box exitWall = new Box(Constants.CELL_SIZE, Constants.WALL_HEIGHT, Constants.CELL_SIZE);
                        exitWall.getTransforms().add(tileTranslate);
                        exitWall.setMaterial(wallMaterial);
                        exitVisualWall = exitWall;
                        this.world.getChildren().add(exitWall);
                        break;

                    case Constants.KEY:
                        key = new Key3D(c, r);
                        this.world.getChildren().add(key);
                        break;

                    case Constants.SPIKE:
                        SpikesObstacle spike = new SpikesObstacle(c, r);
                        spikes.add(spike);
                        this.world.getChildren().add(spike);
                        break;

                    case Constants.SAW:

                        boolean isVertical = checkIfVertical(c, r);
                        SawObstacle saw = new SawObstacle(c, r, isVertical);
                        saws.add(saw);
                        this.world.getChildren().add(saw);
                        break;

                    case Constants.OCTA:

                        TriangleMesh mesh = new TriangleMesh();
                        float h = (float) (Constants.WALL_HEIGHT / 2);
                        mesh.getPoints().addAll(
                                0,  -h,  0,
                                0,   h,  0,
                                h,   0,  0,
                                0,   0,  h,
                                -h,   0,  0,
                                0,   0, -h
                        );
                        mesh.getTexCoords().addAll(0.5f, 0, 0, 1, 1, 1);
                        mesh.getFaces().addAll(
                                0, 0, 2, 1, 3, 2,
                                0, 0, 3, 1, 4, 2,
                                0, 0, 4, 1, 5, 2,
                                0, 0, 5, 1, 2, 2,
                                1, 0, 3, 1, 2, 2,
                                1, 0, 4, 1, 3, 2,
                                1, 0, 5, 1, 4, 2,
                                1, 0, 2, 1, 5, 2
                        );

                        MeshView octa = new MeshView(mesh);
                        octa.setCullFace(CullFace.NONE);
                        PhongMaterial octaMat = new PhongMaterial();
                        octaMat.setDiffuseMap(brickTexture);
                        octa.setMaterial(octaMat);
                        octa.getTransforms().add(tileTranslate);

                        this.world.getChildren().add(octa);
                        break;
                }
            }
        }
    }


    private boolean checkIfVertical(int col, int row) {
        if (col - 1 >= 0 && col + 1 < this.map.getCols()) {
            int leftTile = this.map.get(col - 1, row);
            int rightTile = this.map.get(col + 1, row);

            return !(leftTile == Constants.WALL && rightTile == Constants.WALL);
        }
        return true;
    }

    private void setupLighting() {
        AmbientLight ambient = new AmbientLight(Constants.AMBIENT_LIGHT_COLOR);

        this.torch = new PointLight(Constants.POINT_LIGHT_COLOR);
        this.torch.setMaxRange(Constants.CELL_SIZE * 6);

        this.world.getChildren().addAll(ambient, torch);
    }

    private void setupCamera() {
        this.camera = new PerspectiveCamera(true);

        this.camera.setNearClip(Constants.CAMERA_NEAR_CLIP);
        this.camera.setFarClip(Constants.CAMERA_FAR_CLIP);
        this.camera.setFieldOfView(Constants.CAMERA_FIELD_OF_VIEW);

        this.cameraMount = new Group(this.camera);

        this.world.getChildren().add(cameraMount);

        updateCameraMount();
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case UP: {
                    this.player.setMoveForward(true);
                    break;
                }
                case DOWN: {
                    this.player.setMoveBackward(true);
                    break;
                }
                case LEFT: {
                    this.player.setRotateLeft(true);
                    break;
                }
                case RIGHT: {
                    this.player.setRotateRight(true);
                    break;
                }
            }
        });

        scene.setOnKeyReleased(event -> {
            switch (event.getCode()) {
                case UP: {
                    this.player.setMoveForward(false);
                    break;
                }
                case DOWN: {
                    this.player.setMoveBackward(false);
                    break;
                }
                case LEFT: {
                    this.player.setRotateLeft(false);
                    break;
                }
                case RIGHT: {
                    this.player.setRotateRight(false);
                    break;
                }
            }
        });
    }

    private void updateCameraMount() {
        Translate camerMountTranslate = new Translate(
                this.player.getPositionX() * Constants.CELL_SIZE,
                0,
                this.player.getPositionY() * Constants.CELL_SIZE
        );

        Rotate camerMountRotate = new Rotate(
                Math.toDegrees(Math.atan2(this.player.getDirectionX(), this.player.getDirectionY())),
                Rotate.Y_AXIS
        );

        this.cameraMount.getTransforms().setAll(
                camerMountTranslate,
                camerMountRotate
        );
    }

    private void updateTorch() {
        Translate torchTranslate = new Translate(
                this.player.getPositionX() * Constants.CELL_SIZE,
                0,
                this.player.getPositionY() * Constants.CELL_SIZE
        );

        this.torch.getTransforms().setAll(torchTranslate);
    }

    private void updateTorchIntensity() {
        double intensity = 0.8 + Math.random() * 0.4;
        this.torch.setColor(Color.rgb(
                (int) (255 * intensity),
                (int) (200 * intensity),
                (int) (120 * intensity)
        ));
    }

    @Override
    public void start(Stage stage) {
        this.player = new Player(startPlayerX, startPlayerY);
        this.world = new Group();

        buildDungeon();
        setupLighting();
        setupCamera();

        SubScene subScene3D = new SubScene(
                this.world,
                Constants.SCREEN_WIDTH,
                Constants.SCREEN_HEIGHT,
                true,
                SceneAntialiasing.BALANCED
        );
        subScene3D.setCamera(this.camera);

        this.gameUI = new GameUI();

        StackPane root = new StackPane();
        root.getChildren().addAll(subScene3D, gameUI);

        Scene scene = new Scene(root, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        setupInput(scene);

        this.lastTime = System.nanoTime();

        this.timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                double deltaTime = (now - lastTime) / 1000000000.0;
                lastTime = now;

                player.update(map);

                updateCameraMount();
                updateTorch();
                updateTorchIntensity();


                if (key != null) {
                    key.update(deltaTime);
                    if (!hasKey && Math.abs(player.getPositionX() - key.getCellX()) < 0.8
                            && Math.abs(player.getPositionY() - key.getCellY()) < 0.8) {
                        hasKey = true;
                        key.collect();

                        PhongMaterial greenMat = new PhongMaterial();
                        greenMat.setDiffuseColor(Color.GREEN);
                        if (exitVisualWall != null) {
                            exitVisualWall.setMaterial(greenMat);
                        }
                    }
                }


                boolean hitObstacle = false;
                for (SawObstacle saw : saws) {
                    saw.update(deltaTime);
                    if (saw.checkCollision(player.getPositionX(), player.getPositionY())) {
                        hitObstacle = true;
                    }
                }
                for (SpikesObstacle spike : spikes) {
                    spike.update(deltaTime);
                    if (spike.checkCollision(player.getPositionX(), player.getPositionY())) {
                        hitObstacle = true;
                    }
                }

                if (hitObstacle) {
                    playerLives--;
                    gameUI.updateLives(playerLives);
                    if (playerLives <= 0) {
                        gameUI.showGameOver(false);
                        timer.stop();
                        return;
                    } else {
                        resetPlayer();
                    }
                }

                elapsedTime += deltaTime;
                gameUI.updateTime(elapsedTime);
                gameUI.drawMinimap(map, player, key, hasKey);

                if (player.isAtExit(map)) {
                    if (hasKey) {
                        gameUI.showGameOver(true);
                        timer.stop();
                    } else {
                        resetPlayer();
                    }
                }
            }
        };
        timer.start();

        stage.setTitle("Beg iz tamnice");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    private void resetPlayer() {
        this.player = new Player(startPlayerX, startPlayerY);
        updateCameraMount();
        updateTorch();
    }

    public static void main(String[] args) {
        launch(args);
    }
}