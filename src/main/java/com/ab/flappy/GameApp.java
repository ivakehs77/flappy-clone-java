package com.ab.flappy;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

/**
 * Minimal Flappy Bird-like clone with JavaFX.
 * Controls: SPACE to flap, R to restart.
 */
public class GameApp extends Application {

    // Game config
    private static final int W = 480;
    private static final int H = 720;
    private static final double GRAVITY = 0.35;
    private static final double FLAP_VELOCITY = -7.5;
    private static final double PIPE_SPEED = 3.0;
    private static final int PIPE_GAP = 180;
    private static final int PIPE_WIDTH = 70;
    private static final int PIPE_INTERVAL_FRAMES = 110;

    // World
    private Pane root;
    private Circle bird;
    private double birdVy = 0;
    private boolean alive = true;
    private int frames = 0;
    private int score = 0;
    private Text scoreText;
    private Text gameOverText;

    private final ArrayList<Rectangle> pipes = new ArrayList<>();
    private final Random rng = new Random();

    @Override
    public void start(Stage stage) {
        root = new Pane();
        root.setPrefSize(W, H);

        // Background
        Rectangle bg = new Rectangle(W, H, Color.web("#87CEEB")); // sky blue
        root.getChildren().add(bg);

        // Bird
        bird = new Circle(70, H / 2.0, 14, Color.GOLD);
        bird.setStroke(Color.BLACK);
        root.getChildren().add(bird);

        // UI
        scoreText = new Text(20, 40, "Score: 0");
        scoreText.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        gameOverText = new Text(W / 2.0 - 110, H / 2.0, "");
        gameOverText.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        root.getChildren().addAll(scoreText, gameOverText);

        Scene scene = new Scene(root);
        setupInput(scene);

        stage.setTitle("Flappy Clone — JavaFX");
        stage.setScene(scene);
        stage.show();

        // Game loop
        new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
            }
        }.start();
    }

    private void setupInput(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.SPACE && alive) {
                birdVy = FLAP_VELOCITY;
            } else if (e.getCode() == KeyCode.R && !alive) {
                reset();
            }
        });
    }

    private void reset() {
        root.getChildren().removeIf(n -> n instanceof Rectangle && pipes.contains(n));
        pipes.clear();
        bird.setCenterX(70);
        bird.setCenterY(H / 2.0);
        birdVy = 0;
        alive = true;
        frames = 0;
        score = 0;
        scoreText.setText("Score: 0");
        gameOverText.setText("");
    }

    private void update() {
        if (!alive) return;

        frames++;

        // Gravity
        birdVy += GRAVITY;
        bird.setCenterY(bird.getCenterY() + birdVy);

        // Spawn pipes
        if (frames % PIPE_INTERVAL_FRAMES == 0) {
            spawnPipePair();
        }

        // Move pipes & check off-screen
        Iterator<Rectangle> it = pipes.iterator();
        while (it.hasNext()) {
            Rectangle r = it.next();
            r.setX(r.getX() - PIPE_SPEED);
            if (r.getX() + PIPE_WIDTH < 0) {
                root.getChildren().remove(r);
                it.remove();
                // Count score when upper pipe leaves
                if (r.getY() == 0) {
                    score++;
                    scoreText.setText("Score: " + score);
                }
            }
        }

        // Collisions with ground/ceiling
        if (bird.getCenterY() < 0 || bird.getCenterY() > H) {
            die();
            return;
        }

        // Collisions with pipes
        for (Rectangle r : pipes) {
            if (r.getBoundsInParent().intersects(bird.getBoundsInParent())) {
                die();
                return;
            }
        }
    }

    private void spawnPipePair() {
        // Random gap position
        int gapY = 140 + rng.nextInt(H - 280);

        Rectangle top = new Rectangle(W, 0, PIPE_WIDTH, gapY);
        top.setFill(Color.FORESTGREEN);
        top.setStroke(Color.DARKGREEN);

        Rectangle bottom = new Rectangle(W, gapY + PIPE_GAP, PIPE_WIDTH, H - (gapY + PIPE_GAP));
        bottom.setFill(Color.FORESTGREEN);
        bottom.setStroke(Color.DARKGREEN);

        pipes.add(top);
        pipes.add(bottom);
        root.getChildren().addAll(top, bottom);
    }

    private void die() {
        alive = false;
        gameOverText.setText("Game Over! Press R to restart");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
